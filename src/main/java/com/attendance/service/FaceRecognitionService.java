package com.attendance.service;

import com.attendance.entity.Student;
import com.attendance.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FaceRecognitionService {

    private static final Logger logger = LoggerFactory.getLogger(FaceRecognitionService.class);
    private static final double RECOGNITION_THRESHOLD = 0.6; // Adjust as needed

    private final StudentRepository studentRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.haar-cascade.path}")
    private String haarCascadePath;

    /**
     * Detect faces in the provided image and return bounding box data.
     * Returns list of detected face rectangles as [x, y, width, height] arrays.
     */
    public List<int[]> detectFaces(byte[] imageBytes) {
        List<int[]> faces = new ArrayList<>();

        try {
            // Write bytes to temp file for OpenCV to read
            Path tempFile = Files.createTempFile("face_detect_", ".jpg");
            Files.write(tempFile, imageBytes);

            Mat image = Imgcodecs.imread(tempFile.toString());
            Files.delete(tempFile);

            if (image.empty()) {
                logger.warn("Could not read image data");
                return faces;
            }

            Mat grayImage = new Mat();
            Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);
            Imgproc.equalizeHist(grayImage, grayImage);

            CascadeClassifier faceDetector = loadFaceDetector();
            if (faceDetector == null || faceDetector.empty()) {
                logger.error("Face detector (Haar Cascade) not loaded");
                return faces;
            }

            MatOfRect faceDetections = new MatOfRect();
            faceDetector.detectMultiScale(
                    grayImage,
                    faceDetections,
                    1.1,   // scaleFactor
                    5,     // minNeighbors
                    0,
                    new Size(80, 80),
                    new Size()
            );

            for (Rect rect : faceDetections.toArray()) {
                faces.add(new int[]{rect.x, rect.y, rect.width, rect.height});
            }

            logger.info("Detected {} face(s) in image", faces.size());

        } catch (Exception e) {
            logger.error("Error during face detection: {}", e.getMessage(), e);
        }

        return faces;
    }

    /**
     * Save face image for a student during registration.
     */
    public String saveFaceImage(Long studentId, byte[] imageBytes) throws IOException {
        // Ensure upload directory exists
        Path uploadPath = Paths.get(uploadDir, "student_" + studentId);
        Files.createDirectories(uploadPath);

        String filename = "face_" + System.currentTimeMillis() + ".jpg";
        Path filePath = uploadPath.resolve(filename);
        Files.write(filePath, imageBytes);

        String relativePath = Paths.get(uploadDir, "student_" + studentId, filename).toString();
        logger.info("Saved face image for student {}: {}", studentId, relativePath);
        return relativePath;
    }

    /**
     * Save face image from MultipartFile upload.
     */
    public String saveFaceImageFromFile(Long studentId, MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir, "student_" + studentId);
        Files.createDirectories(uploadPath);

        String originalFilename = file.getOriginalFilename();
        String ext = (originalFilename != null && originalFilename.contains("."))
                ? originalFilename.substring(originalFilename.lastIndexOf('.'))
                : ".jpg";

        String filename = "face_" + System.currentTimeMillis() + ext;
        Path filePath = uploadPath.resolve(filename);
        Files.write(filePath, file.getBytes());

        return Paths.get(uploadDir, "student_" + studentId, filename).toString();
    }

    /**
     * Recognize a face from webcam image by comparing against stored student face images.
     * Returns the best matching student ID and confidence score, or null if not recognized.
     */
    public RecognitionResult recognizeFace(byte[] imageBytes) {
        List<Student> students = studentRepository.findAllWithFaceData();

        if (students.isEmpty()) {
            logger.info("No students with face data registered");
            return null;
        }

        try {
            // Detect faces in the input image
            List<int[]> detectedFaces = detectFaces(imageBytes);
            if (detectedFaces.isEmpty()) {
                logger.info("No face detected in the input image");
                return null;
            }

            // Write input image to temp file
            Path tempInput = Files.createTempFile("recognize_input_", ".jpg");
            Files.write(tempInput, imageBytes);
            Mat inputImage = Imgcodecs.imread(tempInput.toString());
            Files.delete(tempInput);

            if (inputImage.empty()) {
                return null;
            }

            // Convert to grayscale
            Mat grayInput = new Mat();
            Imgproc.cvtColor(inputImage, grayInput, Imgproc.COLOR_BGR2GRAY);

            // Crop to the first detected face region
            int[] faceRect = detectedFaces.get(0);
            Rect cropRect = new Rect(faceRect[0], faceRect[1], faceRect[2], faceRect[3]);
            Mat faceROI = new Mat(grayInput, cropRect);

            // Resize to standard size for comparison
            Mat resizedInput = new Mat();
            Imgproc.resize(faceROI, resizedInput, new Size(100, 100));

            // Compare with stored face images
            Student bestMatch = null;
            double bestScore = Double.MAX_VALUE;

            for (Student student : students) {
                String facePath = student.getFaceDataPath();
                if (facePath == null || !new File(facePath).exists()) {
                    continue;
                }

                try {
                    Mat storedImage = Imgcodecs.imread(facePath, Imgcodecs.IMREAD_GRAYSCALE);
                    if (storedImage.empty()) continue;

                    Mat resizedStored = new Mat();
                    Imgproc.resize(storedImage, resizedStored, new Size(100, 100));

                    // Calculate similarity using normalized correlation
                    double score = compareImages(resizedInput, resizedStored);

                    logger.debug("Comparing with student {} ({}): score = {}",
                            student.getName(), student.getRollNumber(), score);

                    if (score < bestScore) {
                        bestScore = score;
                        bestMatch = student;
                    }

                } catch (Exception e) {
                    logger.warn("Error comparing face for student {}: {}", student.getId(), e.getMessage());
                }
            }

            if (bestMatch != null && bestScore < RECOGNITION_THRESHOLD) {
                double confidence = Math.max(0, 1.0 - bestScore);
                logger.info("Recognized student: {} with confidence: {}", bestMatch.getName(), confidence);
                return new RecognitionResult(bestMatch, confidence);
            }

        } catch (Exception e) {
            logger.error("Error during face recognition: {}", e.getMessage(), e);
        }

        return null;
    }

    /**
     * Compare two grayscale face images using template matching.
     * Lower score = better match.
     */
    private double compareImages(Mat img1, Mat img2) {
        if (img1.size().equals(img2.size())) {
            Mat result = new Mat();
            Imgproc.matchTemplate(img1, img2, result, Imgproc.TM_SQDIFF_NORMED);
            Core.MinMaxLocResult mmr = Core.minMaxLoc(result);
            return mmr.minVal;
        }
        return Double.MAX_VALUE;
    }

    private CascadeClassifier loadFaceDetector() {
        // Try to load from classpath resources
        try {
            String cascadePath = getClass().getClassLoader()
                    .getResource("haarcascade_frontalface_default.xml")
                    .getPath();
            CascadeClassifier classifier = new CascadeClassifier(cascadePath);
            if (!classifier.empty()) return classifier;
        } catch (Exception e) {
            logger.debug("Could not load from classpath: {}", e.getMessage());
        }

        // Try to load from configured path
        File cascadeFile = new File(haarCascadePath);
        if (cascadeFile.exists()) {
            return new CascadeClassifier(cascadeFile.getAbsolutePath());
        }

        logger.error("Haar Cascade XML not found at: {}", haarCascadePath);
        return null;
    }

    /**
     * Result holder for face recognition
     */
    public static class RecognitionResult {
        public final Student student;
        public final double confidence;

        public RecognitionResult(Student student, double confidence) {
            this.student = student;
            this.confidence = confidence;
        }
    }
}
