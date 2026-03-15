package com.attendance.service;

import com.attendance.dto.AttendanceDTOs.*;
import com.attendance.entity.Student;
import com.attendance.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final FaceRecognitionService faceRecognitionService;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Transactional
    public StudentResponse registerStudent(StudentRegistrationRequest request, MultipartFile faceImage)
            throws IOException {

        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new IllegalArgumentException(
                    "Student with roll number " + request.getRollNumber() + " already exists");
        }

        Student student = Student.builder()
                .name(request.getName())
                .rollNumber(request.getRollNumber())
                .email(request.getEmail())
                .department(request.getDepartment())
                .isActive(true)
                .build();

        Student savedStudent = studentRepository.save(student);

        // Save face image if provided
        if (faceImage != null && !faceImage.isEmpty()) {
            String facePath = faceRecognitionService.saveFaceImageFromFile(
                    savedStudent.getId(), faceImage);
            savedStudent.setFaceDataPath(facePath);
            savedStudent = studentRepository.save(savedStudent);
        }

        return mapToResponse(savedStudent);
    }

    @Transactional
    public StudentResponse updateStudentFace(Long studentId, MultipartFile faceImage)
            throws IOException {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));

        String facePath = faceRecognitionService.saveFaceImageFromFile(studentId, faceImage);
        student.setFaceDataPath(facePath);
        Student updated = studentRepository.save(student);

        return mapToResponse(updated);
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
        return mapToResponse(student);
    }

    public StudentResponse getStudentByRollNumber(String rollNumber) {
        Student student = studentRepository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student not found with roll number: " + rollNumber));
        return mapToResponse(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
        student.setActive(false);
        studentRepository.save(student);
    }

    public long getTotalStudentCount() {
        return studentRepository.findByIsActiveTrue().size();
    }

    private StudentResponse mapToResponse(Student student) {
        return StudentResponse.builder()
                .id(student.getId())
                .name(student.getName())
                .rollNumber(student.getRollNumber())
                .email(student.getEmail())
                .department(student.getDepartment())
                .hasFaceData(student.getFaceDataPath() != null)
                .isActive(student.isActive())
                .registeredAt(student.getRegisteredAt() != null
                        ? student.getRegisteredAt().format(FORMATTER) : null)
                .build();
    }
}
