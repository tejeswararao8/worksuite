package com.platform.attendance.regularization.controller;

import com.platform.api.ApiResponse;
import com.platform.api.PagedResponse;
import com.platform.attendance.regularization.dto.RegularizationDto;
import com.platform.attendance.regularization.entity.Regularization;
import com.platform.attendance.regularization.service.RegularizationService;
import com.platform.security.CurrentEmployee;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Attendance corrections. Served under both the new /attendance/corrections path and the
 * existing /attendance/regularizations path so existing clients keep working.
 */
@RestController
@RequestMapping({"/attendance/corrections", "/attendance/regularizations"})
@RequiredArgsConstructor
public class RegularizationController {

    private final RegularizationService service;

    @PostMapping
    public ResponseEntity<ApiResponse<RegularizationDto>> apply(
            @CurrentEmployee UUID employeeId,
            @RequestBody RegularizationDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Correction submitted", service.apply(employeeId, dto)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<RegularizationDto>>> getMine(
            @CurrentEmployee UUID employeeId,
            @RequestParam(required = false) Regularization.RegularizationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getMine(employeeId, status, page, size)));
    }

    /** HR: every pending correction in the tenant. Managers: their direct reports'. */
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PagedResponse<RegularizationDto>>> getPending(
            @CurrentEmployee UUID approverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getPending(approverId, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RegularizationDto>> getById(
            @PathVariable UUID id, @CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getById(id, employeeId)));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<RegularizationDto>> approve(
            @PathVariable UUID id,
            @CurrentEmployee UUID approverId,
            @RequestBody(required = false) RegularizationDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Approved",
                service.approve(id, approverId, dto != null ? dto.getRemarks() : null)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RegularizationDto>> reject(
            @PathVariable UUID id,
            @CurrentEmployee UUID approverId,
            @RequestBody RegularizationDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Rejected", service.reject(id, approverId, dto.getRemarks())));
    }
}
