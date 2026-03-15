package com.attendance.service;

import com.attendance.dto.AttendanceDTOs.*;
import com.attendance.entity.Attendance;
import com.attendance.entity.Student;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private static final Logger logger = LoggerFactory.getLogger(AttendanceService.class);

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final FaceRecognitionService faceRecognitionService;

    /**
     * Process a webcam frame (base64) for face recognition and mark attendance.
     */
    @Transactional
    public RecognitionResponse processFrame(FaceRecognitionRequest request) {
        try {
            // Decode base64 image
            String imageData = request.getImageData();
            if (imageData.contains(",")) {
                imageData = imageData.split(",")[1];
            }
            byte[] imageBytes = Base64.getDecoder().decode(imageData);

            // Run face recognition
            FaceRecognitionService.RecognitionResult result =
                    faceRecognitionService.recognizeFace(imageBytes);

            if (result == null) {
                return RecognitionResponse.builder()
                        .recognized(false)
                        .message("No face recognized. Please try again.")
                        .build();
            }

            Student student = result.student;
            LocalDate today = LocalDate.now();

            // Check if already marked
            boolean alreadyMarked = attendanceRepository.existsByStudentAndDate(student, today);

            if (!alreadyMarked) {
                Attendance attendance = Attendance.builder()
                        .student(student)
                        .date(today)
                        .status(Attendance.AttendanceStatus.PRESENT)
                        .recognitionConfidence(result.confidence)
                        .build();
                attendanceRepository.save(attendance);
                logger.info("Marked attendance for student: {} on {}", student.getName(), today);
            }

            return RecognitionResponse.builder()
                    .recognized(true)
                    .studentId(student.getId())
                    .studentName(student.getName())
                    .rollNumber(student.getRollNumber())
                    .confidence(result.confidence)
                    .alreadyMarked(alreadyMarked)
                    .message(alreadyMarked
                            ? "Attendance already marked for today."
                            : "Attendance marked successfully!")
                    .build();

        } catch (Exception e) {
            logger.error("Error processing frame: {}", e.getMessage(), e);
            return RecognitionResponse.builder()
                    .recognized(false)
                    .message("Error processing image: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Mark attendance manually for a student.
     */
    @Transactional
    public AttendanceResponse markManualAttendance(ManualAttendanceRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student not found: " + request.getStudentId()));

        LocalDate date = request.getDate() != null ? request.getDate() : LocalDate.now();

        // Check for existing
        attendanceRepository.findByStudentAndDate(student, date).ifPresent(a -> {
            throw new IllegalStateException("Attendance already marked for this student on " + date);
        });

        Attendance attendance = Attendance.builder()
                .student(student)
                .date(date)
                .status(request.getStatus() != null ? request.getStatus() : Attendance.AttendanceStatus.PRESENT)
                .recognitionConfidence(1.0)
                .build();

        Attendance saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    /**
     * Get all attendance records for a specific date.
     */
    public List<AttendanceResponse> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByDateWithStudent(date)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get attendance records for a date range.
     */
    public List<AttendanceResponse> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByDateRange(startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get attendance records for a specific student.
     */
    public List<AttendanceResponse> getAttendanceByStudent(Long studentId) {
        return attendanceRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get dashboard statistics.
     */
    public DashboardStats getDashboardStats() {
        LocalDate today = LocalDate.now();
        long totalStudents = studentRepository.findByIsActiveTrue().size();
        long presentToday = attendanceRepository.countPresentOnDate(today);
        long absentToday = totalStudents - presentToday;
        double percentage = totalStudents > 0 ? (presentToday * 100.0 / totalStudents) : 0;

        return DashboardStats.builder()
                .totalStudents(totalStudents)
                .totalAttendanceToday(presentToday + absentToday)
                .presentToday(presentToday)
                .absentToday(absentToday)
                .attendancePercentageToday(Math.round(percentage * 10.0) / 10.0)
                .build();
    }

    /**
     * Delete attendance record.
     */
    @Transactional
    public void deleteAttendance(Long id) {
        if (!attendanceRepository.existsById(id)) {
            throw new IllegalArgumentException("Attendance record not found: " + id);
        }
        attendanceRepository.deleteById(id);
    }

    private AttendanceResponse mapToResponse(Attendance attendance) {
        Student student = attendance.getStudent();
        return AttendanceResponse.builder()
                .id(attendance.getId())
                .studentId(student.getId())
                .studentName(student.getName())
                .rollNumber(student.getRollNumber())
                .department(student.getDepartment())
                .date(attendance.getDate())
                .status(attendance.getStatus().name())
                .markedAt(attendance.getMarkedAt())
                .confidence(attendance.getRecognitionConfidence())
                .build();
    }
}
