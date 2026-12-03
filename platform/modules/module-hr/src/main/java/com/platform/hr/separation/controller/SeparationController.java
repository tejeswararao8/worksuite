package com.platform.hr.separation.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.hr.separation.dto.SeparationDto;
import com.platform.hr.separation.service.SeparationService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hr/separation")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "HR - Separation & Exit")
public class SeparationController {

    private final SeparationService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('SEPARATION_WRITE')")
    @Operation(summary = "Submit separation request")
    public ResponseEntity<ApiResponse<SeparationDto.Response>> create(@Valid @RequestBody SeparationDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Separation request submitted", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('SEPARATION_READ')")
    @Operation(summary = "List all separation requests")
    public ResponseEntity<ApiResponse<PagedResponse<SeparationDto.Response>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('SEPARATION_APPROVE')")
    @Operation(summary = "Approve or reject separation request")
    public ResponseEntity<ApiResponse<SeparationDto.Response>> approve(
        @PathVariable UUID id, @Valid @RequestBody SeparationDto.ApprovalRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Separation request updated", service.approve(id, req, UserPrincipal.currentUserId())));
    }

    @PutMapping("/{id}/exit-interview")
    @PreAuthorize("hasAnyAuthority('SEPARATION_WRITE')")
    @Operation(summary = "Submit exit interview")
    public ResponseEntity<ApiResponse<SeparationDto.Response>> exitInterview(
        @PathVariable UUID id, @Valid @RequestBody SeparationDto.ExitInterviewRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Exit interview submitted", service.submitExitInterview(id, req)));
    }

    @PutMapping("/{id}/fnf")
    @PreAuthorize("hasAnyAuthority('SEPARATION_APPROVE')")
    @Operation(summary = "Process Full & Final settlement")
    public ResponseEntity<ApiResponse<SeparationDto.Response>> processFnF(
        @PathVariable UUID id, @Valid @RequestBody SeparationDto.FnFRequest req) {
        return ResponseEntity.ok(ApiResponse.success("FnF processed", service.processFnF(id, req)));
    }

    @PutMapping("/{id}/notice-buyout")
    @PreAuthorize("hasAnyAuthority('SEPARATION_WRITE')")
    @Operation(summary = "Request notice period buyout")
    public ResponseEntity<ApiResponse<SeparationDto.Response>> requestBuyout(
        @PathVariable UUID id, @Valid @RequestBody SeparationDto.NoticeBuyoutRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Notice buyout requested", service.requestNoticeBuyout(id, req)));
    }

    @PutMapping("/{id}/notice-buyout/approve")
    @PreAuthorize("hasAnyAuthority('SEPARATION_APPROVE')")
    @Operation(summary = "Approve or reject notice period buyout")
    public ResponseEntity<ApiResponse<SeparationDto.Response>> approveBuyout(
        @PathVariable UUID id, @Valid @RequestBody SeparationDto.NoticeBuyoutApprovalRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Notice buyout updated", service.approveNoticeBuyout(id, req, UserPrincipal.currentUserId())));
    }
}
