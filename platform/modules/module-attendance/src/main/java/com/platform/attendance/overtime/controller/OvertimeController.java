package com.platform.attendance.overtime.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.attendance.overtime.dto.OvertimeDto;
import com.platform.attendance.overtime.service.OvertimeService;
import com.platform.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/overtime")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Attendance - Overtime")
public class OvertimeController {

    private final OvertimeService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_WRITE')")
    @Operation(summary = "Submit overtime request")
    public ResponseEntity<ApiResponse<OvertimeDto.Response>> create(@Valid @RequestBody OvertimeDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Overtime request submitted", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_READ')")
    @Operation(summary = "List all overtime requests")
    public ResponseEntity<ApiResponse<PagedResponse<OvertimeDto.Response>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("date").descending()))));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_READ')")
    @Operation(summary = "Get overtime requests by employee")
    public ResponseEntity<ApiResponse<List<OvertimeDto.Response>>> listByEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.listByEmployee(employeeId)));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('ATTENDANCE_APPROVE')")
    @Operation(summary = "Approve or reject overtime request")
    public ResponseEntity<ApiResponse<OvertimeDto.Response>> approve(
        @PathVariable UUID id, @Valid @RequestBody OvertimeDto.ApprovalRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Overtime request updated", service.approve(id, req, UserPrincipal.currentUserId())));
    }
}
