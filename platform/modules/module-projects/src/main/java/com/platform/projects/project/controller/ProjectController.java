package com.platform.projects.project.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.projects.project.dto.ProjectDto;
import com.platform.projects.project.entity.Project.ProjectStatus;
import com.platform.projects.project.service.ProjectService;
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
@RequestMapping("/projects")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Projects")
public class ProjectController {

    private final ProjectService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PROJECT_WRITE')")
    @Operation(summary = "Create project")
    public ResponseEntity<ApiResponse<ProjectDto.Response>> create(@Valid @RequestBody ProjectDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Project created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PROJECT_READ')")
    @Operation(summary = "List projects")
    public ResponseEntity<ApiResponse<PagedResponse<ProjectDto.Response>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PROJECT_READ')")
    @Operation(summary = "Get project by ID")
    public ResponseEntity<ApiResponse<ProjectDto.Response>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(id)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('PROJECT_WRITE')")
    @Operation(summary = "Update project status")
    public ResponseEntity<ApiResponse<ProjectDto.Response>> updateStatus(
        @PathVariable UUID id, @RequestParam ProjectStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", service.updateStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PROJECT_WRITE')")
    @Operation(summary = "Delete project")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Project deleted", null));
    }
}
