package com.platform.attendance.policy.controller;

import com.platform.api.ApiResponse;
import com.platform.attendance.policy.dto.AttendancePolicyDto;
import com.platform.attendance.policy.service.AttendancePolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/policies")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Attendance - Policy Engine")
public class AttendancePolicyController {

    private final AttendancePolicyService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Create attendance policy")
    public ResponseEntity<ApiResponse<AttendancePolicyDto.Response>> create(@Valid @RequestBody AttendancePolicyDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Policy created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all attendance policies")
    public ResponseEntity<ApiResponse<List<AttendancePolicyDto.Response>>> list() {
        return ResponseEntity.ok(ApiResponse.success(service.list()));
    }

    @GetMapping("/default")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get default attendance policy")
    public ResponseEntity<ApiResponse<AttendancePolicyDto.Response>> getDefault() {
        return ResponseEntity.ok(ApiResponse.success(service.getDefault()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Update attendance policy")
    public ResponseEntity<ApiResponse<AttendancePolicyDto.Response>> update(
        @PathVariable UUID id, @Valid @RequestBody AttendancePolicyDto.CreateRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Policy updated", service.update(id, req)));
    }
}
