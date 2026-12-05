package com.platform.attendance.attendance.controller;

import com.platform.api.ApiResponse;
import com.platform.api.PagedResponse;
import com.platform.attendance.attendance.dto.AttendanceLogDto;
import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.service.AttendanceService;
import com.platform.api.PlatformException;
import com.platform.security.CurrentEmployee;
import com.platform.security.EmployeeIdentityService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Self-service endpoints act on the employee linked to the caller's token (@CurrentEmployee);
 * no endpoint accepts the caller's own employee id from the client.
 */
@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService service;
    private final EmployeeIdentityService identity;

    @PostMapping("/clock-in")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> clockIn(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success("Clocked in", service.clockIn(employeeId)));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> clockOut(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success("Clocked out", service.clockOut(employeeId)));
    }

    /** data is null when there is no attendance record for today yet. */
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> getToday(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getToday(employeeId)));
    }

    @GetMapping("/monthly")
    public ResponseEntity<ApiResponse<List<AttendanceLogDto>>> getMonthly(
            @CurrentEmployee UUID employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.success(service.getMonthly(employeeId, year, month)));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PagedResponse<AttendanceLogDto>>> getHistory(
            @CurrentEmployee UUID employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) AttendanceLog.AttendanceStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getHistory(employeeId, from, to, status, page, size)));
    }

    /**
     * HR only. Marks attendance for the employee given in the body. Self-service users correct their
     * own attendance through /attendance/corrections instead.
     */
    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @PostMapping("/manual")
    public ResponseEntity<ApiResponse<AttendanceLogDto>> markManual(@RequestBody AttendanceLogDto dto) {
        if (dto.getEmployeeId() == null) throw PlatformException.badRequest("employeeId is required");
        identity.requireEmployeeInTenant(dto.getEmployeeId());
        return ResponseEntity.ok(ApiResponse.success("Marked", service.markManual(dto.getEmployeeId(), dto)));
    }

    /** The employee themself, their direct manager, or HR. */
    @GetMapping("/employee/{employeeId}/monthly")
    public ResponseEntity<ApiResponse<List<AttendanceLogDto>>> getEmployeeMonthly(
            @PathVariable UUID employeeId,
            @CurrentEmployee UUID me,
            @RequestParam int year,
            @RequestParam int month) {
        if (!me.equals(employeeId)) identity.requireApproverFor(employeeId);
        return ResponseEntity.ok(ApiResponse.success(service.getMonthly(employeeId, year, month)));
    }
}
