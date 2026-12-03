package com.platform.leave.policy.controller;

import com.platform.api.ApiResponse;
import com.platform.leave.policy.dto.LeavePolicyDto;
import com.platform.leave.policy.service.LeavePolicyService;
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
@RequestMapping("/api/v1/leave/policies")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Leave - Policy Engine")
public class LeavePolicyController {

    private final LeavePolicyService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Create leave policy")
    public ResponseEntity<ApiResponse<LeavePolicyDto.Response>> create(@Valid @RequestBody LeavePolicyDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Leave policy created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all leave policies")
    public ResponseEntity<ApiResponse<List<LeavePolicyDto.Response>>> list() {
        return ResponseEntity.ok(ApiResponse.success(service.list()));
    }

    @GetMapping("/default")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get default leave policy")
    public ResponseEntity<ApiResponse<LeavePolicyDto.Response>> getDefault() {
        return ResponseEntity.ok(ApiResponse.success(service.getDefault()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Update leave policy")
    public ResponseEntity<ApiResponse<LeavePolicyDto.Response>> update(
        @PathVariable UUID id, @Valid @RequestBody LeavePolicyDto.CreateRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Leave policy updated", service.update(id, req)));
    }
}
