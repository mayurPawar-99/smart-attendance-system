package com.attendance.controller;

import com.attendance.dto.AttendanceDTOs.*;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    /**
     * Process webcam frame for face recognition and auto-mark attendance.
     */
    @PostMapping("/recognize")
    public ResponseEntity<ApiResponse<RecognitionResponse>> recognizeFace(
            @RequestBody FaceRecognitionRequest request) {
        try {
            RecognitionResponse response = attendanceService.processFrame(request);
            return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Recognition failed: " + e.getMessage()));
        }
    }

    /**
     * Mark attendance manually.
     */
    @PostMapping("/manual")
    public ResponseEntity<ApiResponse<AttendanceResponse>> markManualAttendance(
            @RequestBody ManualAttendanceRequest request) {
        try {
            AttendanceResponse response = attendanceService.markManualAttendance(request);
            return ResponseEntity.ok(ApiResponse.success("Attendance marked successfully", response));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to mark attendance: " + e.getMessage()));
        }
    }

    /**
     * Get attendance by specific date (defaults to today).
     */
    @GetMapping("/date")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDate queryDate = date != null ? date : LocalDate.now();
        List<AttendanceResponse> records = attendanceService.getAttendanceByDate(queryDate);
        return ResponseEntity.ok(ApiResponse.success(
                "Attendance for " + queryDate + " fetched", records));
    }

    /**
     * Get attendance by date range.
     */
    @GetMapping("/range")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<AttendanceResponse> records = attendanceService.getAttendanceByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance records fetched", records));
    }

    /**
     * Get all attendance for a specific student.
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceByStudent(
            @PathVariable Long studentId) {
        List<AttendanceResponse> records = attendanceService.getAttendanceByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student attendance fetched", records));
    }

    /**
     * Get dashboard statistics.
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboardStats() {
        DashboardStats stats = attendanceService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success("Stats fetched", stats));
    }

    /**
     * Delete an attendance record.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable Long id) {
        try {
            attendanceService.deleteAttendance(id);
            return ResponseEntity.ok(ApiResponse.success("Attendance record deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
