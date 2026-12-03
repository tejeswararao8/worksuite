package com.platform.performance.appraisal.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.performance.appraisal.dto.AppraisalDto;
import com.platform.performance.appraisal.service.AppraisalService;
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
@RequestMapping("/performance/appraisals")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Performance - Appraisals")
public class AppraisalController {

    private final AppraisalService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Create appraisal cycle")
    public ResponseEntity<ApiResponse<AppraisalDto.Response>> create(@Valid @RequestBody AppraisalDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Appraisal created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_READ')")
    @Operation(summary = "List all appraisals")
    public ResponseEntity<ApiResponse<PagedResponse<AppraisalDto.Response>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}/self-review")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Submit self review")
    public ResponseEntity<ApiResponse<AppraisalDto.Response>> selfReview(
        @PathVariable UUID id, @Valid @RequestBody AppraisalDto.SelfReviewRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Self review submitted", service.submitSelfReview(id, req)));
    }

    @PutMapping("/{id}/manager-review")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Submit manager review")
    public ResponseEntity<ApiResponse<AppraisalDto.Response>> managerReview(
        @PathVariable UUID id, @Valid @RequestBody AppraisalDto.ManagerReviewRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Manager review submitted", service.submitManagerReview(id, req)));
    }
}
