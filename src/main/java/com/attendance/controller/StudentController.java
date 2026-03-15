package com.attendance.controller;

import com.attendance.dto.AttendanceDTOs.*;
import com.attendance.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    /**
     * Register a new student with optional face image.
     */
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<StudentResponse>> registerStudent(
            @RequestParam("name") String name,
            @RequestParam("rollNumber") String rollNumber,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "faceImage", required = false) MultipartFile faceImage) {

        try {
            StudentRegistrationRequest request = StudentRegistrationRequest.builder()
                    .name(name)
                    .rollNumber(rollNumber)
                    .email(email)
                    .department(department)
                    .build();

            StudentResponse response = studentService.registerStudent(request, faceImage);
            return ResponseEntity.ok(ApiResponse.success("Student registered successfully", response));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Registration failed: " + e.getMessage()));
        }
    }

    /**
     * Update face image for a student.
     */
    @PostMapping(value = "/{id}/face", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<StudentResponse>> updateFace(
            @PathVariable Long id,
            @RequestParam("faceImage") MultipartFile faceImage) {

        try {
            StudentResponse response = studentService.updateStudentFace(id, faceImage);
            return ResponseEntity.ok(ApiResponse.success("Face data updated successfully", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Update failed: " + e.getMessage()));
        }
    }

    /**
     * Get all active students.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAllStudents() {
        List<StudentResponse> students = studentService.getAllStudents();
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully", students));
    }

    /**
     * Get student by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(@PathVariable Long id) {
        try {
            StudentResponse response = studentService.getStudentById(id);
            return ResponseEntity.ok(ApiResponse.success("Student found", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get student by roll number.
     */
    @GetMapping("/roll/{rollNumber}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByRollNumber(
            @PathVariable String rollNumber) {
        try {
            StudentResponse response = studentService.getStudentByRollNumber(rollNumber);
            return ResponseEntity.ok(ApiResponse.success("Student found", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Deactivate (soft delete) a student.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok(ApiResponse.success("Student deactivated", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
