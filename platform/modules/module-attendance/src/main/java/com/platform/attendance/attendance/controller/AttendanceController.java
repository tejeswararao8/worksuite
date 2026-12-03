package com.platform.attendance.attendance.controller;

import com.platform.attendance.attendance.dto.AttendanceLogDto;
import com.platform.attendance.attendance.service.AttendanceService;
import com.platform.api.response.ApiResponse;
import com.platform.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService service;

    @PostMapping("/clock-in")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> clockIn(@CurrentUser UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success("Clocked in", service.clockIn(employeeId)));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> clockOut(@CurrentUser UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success("Clocked out", service.clockOut(employeeId)));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> getToday(@CurrentUser UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getToday(employeeId)));
    }

    @GetMapping("/monthly")
    public ResponseEntity<ApiResponse<List<AttendanceLogDto>>> getMonthly(
            @CurrentUser UUID employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.success(service.getMonthly(employeeId, year, month)));
    }

    @PostMapping("/manual")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> markManual(
            @CurrentUser UUID employeeId,
            @RequestBody AttendanceLogDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Marked", service.markManual(employeeId, dto)));
    }

    // HR Admin — view any employee's attendance
    @GetMapping("/employee/{employeeId}/monthly")
    public ResponseEntity<ApiResponse<List<AttendanceLogDto>>> getEmployeeMonthly(
            @PathVariable UUID employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.success(service.getMonthly(employeeId, year, month)));
    }
}
