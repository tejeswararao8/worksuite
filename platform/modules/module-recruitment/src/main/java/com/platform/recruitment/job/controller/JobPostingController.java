package com.platform.recruitment.job.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.recruitment.job.dto.JobPostingDto;
import com.platform.recruitment.job.service.JobPostingService;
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
@RequestMapping("/recruitment/jobs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Recruitment - Job Postings")
public class JobPostingController {

    private final JobPostingService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Create job posting")
    public ResponseEntity<ApiResponse<JobPostingDto.Response>> create(@Valid @RequestBody JobPostingDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Job posting created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_READ')")
    @Operation(summary = "List job postings")
    public ResponseEntity<ApiResponse<PagedResponse<JobPostingDto.Response>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_READ')")
    @Operation(summary = "Get job posting by ID")
    public ResponseEntity<ApiResponse<JobPostingDto.Response>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(id)));
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Publish job posting")
    public ResponseEntity<ApiResponse<JobPostingDto.Response>> publish(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Job posting published", service.publish(id)));
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Close job posting")
    public ResponseEntity<ApiResponse<JobPostingDto.Response>> close(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Job posting closed", service.close(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('RECRUITMENT_WRITE')")
    @Operation(summary = "Delete job posting")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Job posting deleted", null));
    }
}
