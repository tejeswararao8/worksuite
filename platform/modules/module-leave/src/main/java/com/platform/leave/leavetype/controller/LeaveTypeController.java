package com.platform.leave.leavetype.controller;

import com.platform.api.ApiResponse;
import com.platform.leave.leavetype.dto.LeaveTypeDto;
import com.platform.leave.leavetype.service.LeaveTypeService;
import com.platform.security.EmployeeIdentityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave/types")
@RequiredArgsConstructor
public class LeaveTypeController {

    private final LeaveTypeService service;
    private final EmployeeIdentityService identity;

    /** Active types for everyone; includeInactive is honoured for HR admins only. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<LeaveTypeDto>>> getAll(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return ResponseEntity.ok(ApiResponse.success(service.getAll(includeInactive && identity.isHrAdmin())));
    }

    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<LeaveTypeDto>> create(@RequestBody LeaveTypeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Created", service.create(dto)));
    }

    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LeaveTypeDto>> update(@PathVariable UUID id, @RequestBody LeaveTypeDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Updated", service.update(id, dto)));
    }

    /** Deactivates the type. Existing balances and requests keep their reference. */
    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
