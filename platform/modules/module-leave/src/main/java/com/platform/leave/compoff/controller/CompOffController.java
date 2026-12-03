package com.platform.leave.compoff.controller;

import com.platform.api.response.ApiResponse;
import com.platform.leave.compoff.dto.CompOffDto;
import com.platform.leave.compoff.service.CompOffService;
import com.platform.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave/comp-off")
@RequiredArgsConstructor
public class CompOffController {

    private final CompOffService service;

    @PostMapping
    public ResponseEntity<ApiResponse<CompOffDto>> request(
            @CurrentUser UUID employeeId,
            @RequestBody CompOffDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Comp-off requested", service.request(employeeId, dto)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CompOffDto>>> getMyRequests(@CurrentUser UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getMyRequests(employeeId)));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyAuthority('LEAVE_APPROVE','ADMIN')")
    public ResponseEntity<ApiResponse<List<CompOffDto>>> getPending() {
        return ResponseEntity.ok(ApiResponse.success(service.getPending()));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('LEAVE_APPROVE','ADMIN')")
    public ResponseEntity<ApiResponse<CompOffDto>> approve(
            @PathVariable UUID id,
            @CurrentUser UUID approverId) {
        return ResponseEntity.ok(ApiResponse.success("Comp-off approved", service.approve(id, approverId)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyAuthority('LEAVE_APPROVE','ADMIN')")
    public ResponseEntity<ApiResponse<CompOffDto>> reject(
            @PathVariable UUID id,
            @RequestBody CompOffDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Comp-off rejected", service.reject(id, dto.getReason())));
    }
}
