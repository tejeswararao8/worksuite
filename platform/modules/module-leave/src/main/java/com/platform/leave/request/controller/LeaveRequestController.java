package com.platform.leave.request.controller;

import com.platform.api.ApiResponse;
import com.platform.api.PagedResponse;
import com.platform.leave.request.dto.LeaveRequestDto;
import com.platform.leave.request.entity.LeaveRequest;
import com.platform.leave.request.service.LeaveRequestService;
import com.platform.security.CurrentEmployee;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/leave/requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService service;

    @PostMapping
    public ResponseEntity<ApiResponse<LeaveRequestDto>> apply(
            @CurrentEmployee UUID employeeId,
            @RequestBody LeaveRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Leave applied", service.apply(employeeId, dto)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<LeaveRequestDto>>> getMyRequests(
            @CurrentEmployee UUID employeeId,
            @RequestParam(required = false) LeaveRequest.LeaveStatus status,
            @RequestParam(required = false) UUID leaveTypeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(ApiResponse.success(service.getMyRequests(
                employeeId, status, leaveTypeId, from, to, PageRequest.of(Math.max(page, 0), safeSize))));
    }

    /** HR admins: all pending requests in the tenant. Managers: their direct reports'. Others: 403. */
    @GetMapping("/pending-approvals")
    public ResponseEntity<ApiResponse<PagedResponse<LeaveRequestDto>>> getPendingApprovals(
            @CurrentEmployee UUID approverEmployeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(ApiResponse.success(
                service.getPendingApprovals(approverEmployeeId, PageRequest.of(Math.max(page, 0), safeSize))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> getById(
            @PathVariable UUID id, @CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getById(id, employeeId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> update(
            @PathVariable UUID id, @CurrentEmployee UUID employeeId, @RequestBody LeaveRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Leave request updated", service.update(id, employeeId, dto)));
    }

    /** Withdraws the caller's own request (same effect as cancel); the record is kept for audit. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> withdraw(@PathVariable UUID id, @CurrentEmployee UUID employeeId) {
        service.cancel(id, employeeId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> approve(
            @PathVariable UUID id,
            @CurrentEmployee UUID approverId) {
        return ResponseEntity.ok(ApiResponse.success("Approved", service.approve(id, approverId)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> reject(
            @PathVariable UUID id,
            @CurrentEmployee UUID approverId,
            @RequestBody LeaveRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Rejected", service.reject(id, approverId, dto.getRejectionRemarks())));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> cancel(
            @PathVariable UUID id,
            @CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success("Cancelled", service.cancel(id, employeeId)));
    }
}
