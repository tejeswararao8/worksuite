package com.platform.performance.feedback.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.performance.feedback.dto.FeedbackDto;
import com.platform.performance.feedback.service.FeedbackService;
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
@RequestMapping("/api/v1/performance/feedback")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Performance - 360° Feedback")
public class FeedbackController {

    private final FeedbackService service;

    @PostMapping("/cycles")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Create feedback cycle")
    public ResponseEntity<ApiResponse<FeedbackDto.CycleResponse>> createCycle(@Valid @RequestBody FeedbackDto.CreateCycleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Feedback cycle created", service.createCycle(req)));
    }

    @GetMapping("/cycles")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_READ')")
    @Operation(summary = "List feedback cycles")
    public ResponseEntity<ApiResponse<PagedResponse<FeedbackDto.CycleResponse>>> listCycles(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.listCycles(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Assign reviewers for 360° feedback")
    public ResponseEntity<ApiResponse<List<FeedbackDto.Response>>> assignReviewers(@Valid @RequestBody FeedbackDto.AssignReviewersRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Reviewers assigned", service.assignReviewers(req)));
    }

    @PutMapping("/{requestId}/submit")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Submit feedback")
    public ResponseEntity<ApiResponse<FeedbackDto.Response>> submitFeedback(
        @PathVariable UUID requestId, @Valid @RequestBody FeedbackDto.SubmitFeedbackRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted", service.submitFeedback(requestId, req)));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_READ')")
    @Operation(summary = "Get 360° feedback summary for an employee in a cycle")
    public ResponseEntity<ApiResponse<FeedbackDto.SummaryResponse>> getSummary(
        @RequestParam UUID cycleId, @RequestParam UUID subjectId) {
        return ResponseEntity.ok(ApiResponse.success(service.getSummary(cycleId, subjectId)));
    }

    @GetMapping("/my-pending")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my pending feedback requests")
    public ResponseEntity<ApiResponse<List<FeedbackDto.Response>>> myPending() {
        return ResponseEntity.ok(ApiResponse.success(service.myPendingFeedbacks(UserPrincipal.currentUserId())));
    }
}
