package com.platform.leave.encashment.controller;

import com.platform.api.response.ApiResponse;
import com.platform.leave.encashment.dto.LeaveEncashmentDto;
import com.platform.leave.encashment.service.LeaveEncashmentService;
import com.platform.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave/encashments")
@RequiredArgsConstructor
public class LeaveEncashmentController {

    private final LeaveEncashmentService service;

    @PostMapping
    public ResponseEntity<ApiResponse<LeaveEncashmentDto>> request(
            @CurrentUser UUID employeeId,
            @RequestBody LeaveEncashmentDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Encashment requested", service.request(employeeId, dto)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<LeaveEncashmentDto>>> getMyEncashments(@CurrentUser UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getMyEncashments(employeeId)));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyAuthority('LEAVE_APPROVE','ADMIN')")
    public ResponseEntity<ApiResponse<List<LeaveEncashmentDto>>> getPending() {
        return ResponseEntity.ok(ApiResponse.success(service.getPending()));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('LEAVE_APPROVE','ADMIN')")
    public ResponseEntity<ApiResponse<LeaveEncashmentDto>> approve(
            @PathVariable UUID id,
            @CurrentUser UUID approverId) {
        return ResponseEntity.ok(ApiResponse.success("Encashment approved", service.approve(id, approverId)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyAuthority('LEAVE_APPROVE','ADMIN')")
    public ResponseEntity<ApiResponse<LeaveEncashmentDto>> reject(
            @PathVariable UUID id,
            @RequestBody LeaveEncashmentDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Encashment rejected", service.reject(id, dto.getRemarks())));
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasAnyAuthority('PAYROLL_WRITE','ADMIN')")
    public ResponseEntity<ApiResponse<LeaveEncashmentDto>> process(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Encashment processed", service.markProcessed(id)));
    }
}
