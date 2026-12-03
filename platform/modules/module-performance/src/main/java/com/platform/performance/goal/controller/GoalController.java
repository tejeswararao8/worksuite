package com.platform.performance.goal.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.performance.goal.dto.GoalDto;
import com.platform.performance.goal.service.GoalService;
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
@RequestMapping("/performance/goals")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Performance - Goals")
public class GoalController {

    private final GoalService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Create goal")
    public ResponseEntity<ApiResponse<GoalDto.Response>> create(@Valid @RequestBody GoalDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Goal created", service.create(req)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_READ')")
    @Operation(summary = "List goals by employee")
    public ResponseEntity<ApiResponse<PagedResponse<GoalDto.Response>>> listByEmployee(
        @PathVariable UUID employeeId,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.listByEmployee(employeeId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}/progress")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Update goal progress")
    public ResponseEntity<ApiResponse<GoalDto.Response>> updateProgress(
        @PathVariable UUID id, @Valid @RequestBody GoalDto.UpdateProgressRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Progress updated", service.updateProgress(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERFORMANCE_WRITE')")
    @Operation(summary = "Delete goal")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Goal deleted", null));
    }
}
