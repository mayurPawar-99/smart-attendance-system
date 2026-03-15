package com.attendance.dto;

import com.attendance.entity.Attendance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceDTOs {

    // ===== Request DTOs =====

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoginRequest {
        private String username;
        private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentRegistrationRequest {
        private String name;
        private String rollNumber;
        private String email;
        private String department;
        private String faceEncoding; // base64 encoded face descriptor
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FaceRecognitionRequest {
        private String imageData; // base64 encoded webcam frame
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ManualAttendanceRequest {
        private Long studentId;
        private LocalDate date;
        private Attendance.AttendanceStatus status;
    }

    // ===== Response DTOs =====

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoginResponse {
        private String token;
        private String username;
        private String message;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentResponse {
        private Long id;
        private String name;
        private String rollNumber;
        private String email;
        private String department;
        private boolean hasFaceData;
        private boolean isActive;
        private String registeredAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AttendanceResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private String rollNumber;
        private String department;
        private LocalDate date;
        private String status;
        private LocalDateTime markedAt;
        private Double confidence;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecognitionResponse {
        private boolean recognized;
        private Long studentId;
        private String studentName;
        private String rollNumber;
        private Double confidence;
        private boolean alreadyMarked;
        private String message;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DashboardStats {
        private long totalStudents;
        private long totalAttendanceToday;
        private long presentToday;
        private long absentToday;
        private double attendancePercentageToday;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> ApiResponse<T> success(String message, T data) {
            return ApiResponse.<T>builder()
                    .success(true)
                    .message(message)
                    .data(data)
                    .build();
        }

        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder()
                    .success(false)
                    .message(message)
                    .build();
        }
    }
}
