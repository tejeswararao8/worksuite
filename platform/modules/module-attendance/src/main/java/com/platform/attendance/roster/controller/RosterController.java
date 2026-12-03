package com.platform.attendance.roster.controller;

import com.platform.api.ApiResponse;
import com.platform.attendance.roster.dto.RosterDto;
import com.platform.attendance.roster.service.RosterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/roster")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Attendance - Shift Roster")
public class RosterController {

    private final RosterService service;

    @PostMapping("/assign")
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_WRITE')")
    @Operation(summary = "Assign shift to employee for a date")
    public ResponseEntity<ApiResponse<RosterDto.RosterResponse>> assign(@Valid @RequestBody RosterDto.AssignRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Shift assigned", service.assign(req)));
    }

    @PostMapping("/bulk-assign")
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_WRITE')")
    @Operation(summary = "Bulk assign shift to multiple employees for a week")
    public ResponseEntity<ApiResponse<List<RosterDto.RosterResponse>>> bulkAssign(@Valid @RequestBody RosterDto.BulkAssignRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Shifts assigned", service.bulkAssign(req)));
    }

    @GetMapping("/week")
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_READ')")
    @Operation(summary = "Get full week roster")
    public ResponseEntity<ApiResponse<List<RosterDto.RosterResponse>>> getWeekRoster(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStartDate) {
        return ResponseEntity.ok(ApiResponse.success(service.getWeekRoster(weekStartDate)));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get employee roster for date range")
    public ResponseEntity<ApiResponse<List<RosterDto.RosterResponse>>> getEmployeeRoster(
        @PathVariable UUID employeeId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(service.getEmployeeRoster(employeeId, from, to)));
    }

    @PostMapping("/swap")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Request shift swap")
    public ResponseEntity<ApiResponse<RosterDto.SwapResponse>> requestSwap(@Valid @RequestBody RosterDto.SwapRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Swap requested", service.requestSwap(req)));
    }

    @PutMapping("/swap/{swapId}/approve")
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_APPROVE')")
    @Operation(summary = "Approve or reject shift swap")
    public ResponseEntity<ApiResponse<RosterDto.SwapResponse>> approveSwap(
        @PathVariable UUID swapId, @Valid @RequestBody RosterDto.SwapApprovalRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Swap updated", service.approveSwap(swapId, req)));
    }
}
