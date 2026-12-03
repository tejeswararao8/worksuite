package com.platform.leave.request.controller;

import com.platform.api.response.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.leave.request.dto.LeaveRequestDto;
import com.platform.leave.request.service.LeaveRequestService;
import com.platform.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/leave/requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService service;

    @PostMapping
    public ResponseEntity<ApiResponse<LeaveRequestDto>> apply(
            @CurrentUser UUID employeeId,
            @RequestBody LeaveRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Leave applied", service.apply(employeeId, dto)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<LeaveRequestDto>>> getMyRequests(
            @CurrentUser UUID employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getMyRequests(employeeId, PageRequest.of(page, size))));
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<ApiResponse<PagedResponse<LeaveRequestDto>>> getPendingApprovals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getPendingApprovals(PageRequest.of(page, size))));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> approve(
            @PathVariable UUID id,
            @CurrentUser UUID approverId) {
        return ResponseEntity.ok(ApiResponse.success("Approved", service.approve(id, approverId)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> reject(
            @PathVariable UUID id,
            @RequestBody LeaveRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Rejected", service.reject(id, dto.getRejectionRemarks())));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> cancel(
            @PathVariable UUID id,
            @CurrentUser UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success("Cancelled", service.cancel(id, employeeId)));
    }
}
