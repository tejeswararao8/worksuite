package com.platform.recruitment.application.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.recruitment.application.dto.ApplicationDto;
import com.platform.recruitment.application.service.ApplicationService;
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
@RequestMapping("/recruitment/applications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Recruitment - Applications")
public class ApplicationController {

    private final ApplicationService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Submit application")
    public ResponseEntity<ApiResponse<ApplicationDto.Response>> apply(@Valid @RequestBody ApplicationDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Application submitted", service.apply(req)));
    }

    @GetMapping("/job/{jobPostingId}")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_READ')")
    @Operation(summary = "List applications by job")
    public ResponseEntity<ApiResponse<PagedResponse<ApplicationDto.Response>>> listByJob(
        @PathVariable UUID jobPostingId,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.listByJob(jobPostingId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_READ')")
    @Operation(summary = "Get application by ID")
    public ResponseEntity<ApiResponse<ApplicationDto.Response>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(id)));
    }

    @PutMapping("/{id}/stage")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Move application stage")
    public ResponseEntity<ApiResponse<ApplicationDto.Response>> moveStage(
        @PathVariable UUID id, @Valid @RequestBody ApplicationDto.StageUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Stage updated", service.moveStage(id, req)));
    }
}
