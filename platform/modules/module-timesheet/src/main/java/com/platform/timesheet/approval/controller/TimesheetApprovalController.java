package com.platform.timesheet.approval.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.security.user.UserPrincipal;
import com.platform.timesheet.approval.dto.TimesheetApprovalDto;
import com.platform.timesheet.approval.service.TimesheetApprovalService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/timesheet/approvals")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Timesheet - Approvals")
public class TimesheetApprovalController {

    private final TimesheetApprovalService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Submit weekly timesheet for approval")
    public ResponseEntity<ApiResponse<TimesheetApprovalDto.Response>> submit(@Valid @RequestBody TimesheetApprovalDto.SubmitRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Timesheet submitted", service.submit(req)));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyAuthority('TIMESHEET_APPROVE')")
    @Operation(summary = "List pending timesheet approvals")
    public ResponseEntity<ApiResponse<PagedResponse<TimesheetApprovalDto.Response>>> pendingApprovals(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.pendingApprovals(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyAuthority('TIMESHEET_APPROVE')")
    @Operation(summary = "Approve or reject timesheet")
    public ResponseEntity<ApiResponse<TimesheetApprovalDto.Response>> review(
        @PathVariable UUID id,
        @Valid @RequestBody TimesheetApprovalDto.ReviewRequest req,
        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Timesheet reviewed", service.review(id, req, principal.getId())));
    }
}
