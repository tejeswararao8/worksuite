package com.platform.recruitment.interview.controller;

import com.platform.api.ApiResponse;
import com.platform.recruitment.interview.dto.InterviewDto;
import com.platform.recruitment.interview.service.InterviewService;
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
@RequestMapping("/recruitment/interviews")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Recruitment - Interviews")
public class InterviewController {

    private final InterviewService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Schedule interview")
    public ResponseEntity<ApiResponse<InterviewDto.Response>> schedule(@Valid @RequestBody InterviewDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Interview scheduled", service.schedule(req)));
    }

    @GetMapping("/application/{applicationId}")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_READ')")
    @Operation(summary = "List interviews by application")
    public ResponseEntity<ApiResponse<List<InterviewDto.Response>>> listByApplication(@PathVariable UUID applicationId) {
        return ResponseEntity.ok(ApiResponse.success(service.listByApplication(applicationId)));
    }

    @PutMapping("/{id}/feedback")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Submit interview feedback")
    public ResponseEntity<ApiResponse<InterviewDto.Response>> submitFeedback(
        @PathVariable UUID id, @RequestBody InterviewDto.FeedbackRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted", service.submitFeedback(id, req)));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Cancel interview")
    public ResponseEntity<ApiResponse<InterviewDto.Response>> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Interview cancelled", service.cancel(id)));
    }
}
