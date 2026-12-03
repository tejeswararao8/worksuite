package com.platform.attendance.regularization.controller;

import com.platform.attendance.regularization.dto.RegularizationDto;
import com.platform.attendance.regularization.service.RegularizationService;
import com.platform.api.response.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/attendance/regularizations")
@RequiredArgsConstructor
public class RegularizationController {

    private final RegularizationService service;

    @PostMapping
    public ResponseEntity<ApiResponse<RegularizationDto>> apply(
            @CurrentUser UUID employeeId,
            @RequestBody RegularizationDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Regularization submitted", service.apply(employeeId, dto)));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PagedResponse<RegularizationDto>>> getPending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getPending(PageRequest.of(page, size))));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<RegularizationDto>> approve(
            @PathVariable UUID id,
            @CurrentUser UUID approverId) {
        return ResponseEntity.ok(ApiResponse.success("Approved", service.approve(id, approverId)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RegularizationDto>> reject(
            @PathVariable UUID id,
            @RequestBody RegularizationDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Rejected", service.reject(id, dto.getRemarks())));
    }
}
