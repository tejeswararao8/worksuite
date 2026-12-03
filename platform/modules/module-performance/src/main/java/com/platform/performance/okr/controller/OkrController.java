package com.platform.performance.okr.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.performance.okr.dto.OkrDto;
import com.platform.performance.okr.service.OkrService;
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
@RequestMapping("/api/v1/performance/okr")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Performance - OKR")
public class OkrController {

    private final OkrService service;

    @PostMapping("/objectives")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Create objective")
    public ResponseEntity<ApiResponse<OkrDto.ObjectiveResponse>> createObjective(@Valid @RequestBody OkrDto.CreateObjectiveRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Objective created", service.createObjective(req)));
    }

    @GetMapping("/objectives")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_READ')")
    @Operation(summary = "List all objectives")
    public ResponseEntity<ApiResponse<PagedResponse<OkrDto.ObjectiveResponse>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/objectives/owner/{ownerId}")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_READ')")
    @Operation(summary = "Get objectives by owner")
    public ResponseEntity<ApiResponse<List<OkrDto.ObjectiveResponse>>> listByOwner(@PathVariable UUID ownerId) {
        return ResponseEntity.ok(ApiResponse.success(service.listByOwner(ownerId)));
    }

    @PostMapping("/objectives/{objectiveId}/key-results")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Add key result to objective")
    public ResponseEntity<ApiResponse<OkrDto.KeyResultResponse>> addKeyResult(
        @PathVariable UUID objectiveId, @Valid @RequestBody OkrDto.CreateKeyResultRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Key result added", service.addKeyResult(objectiveId, req)));
    }

    @PutMapping("/key-results/{keyResultId}/progress")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Update key result progress (check-in)")
    public ResponseEntity<ApiResponse<OkrDto.ObjectiveResponse>> updateProgress(
        @PathVariable UUID keyResultId, @Valid @RequestBody OkrDto.UpdateProgressRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Progress updated", service.updateKeyResultProgress(keyResultId, req)));
    }
}
