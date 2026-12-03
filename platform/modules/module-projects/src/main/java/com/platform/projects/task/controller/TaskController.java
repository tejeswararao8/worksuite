package com.platform.projects.task.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.projects.task.dto.TaskDto;
import com.platform.projects.task.service.TaskService;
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
@RequestMapping("/projects/tasks")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Projects - Tasks")
public class TaskController {

    private final TaskService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PROJECT_WRITE')")
    @Operation(summary = "Create task")
    public ResponseEntity<ApiResponse<TaskDto.Response>> create(@Valid @RequestBody TaskDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Task created", service.create(req)));
    }

    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasAnyAuthority('PROJECT_READ')")
    @Operation(summary = "List tasks by project")
    public ResponseEntity<ApiResponse<PagedResponse<TaskDto.Response>>> listByProject(
        @PathVariable UUID projectId,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.listByProject(projectId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('PROJECT_WRITE')")
    @Operation(summary = "Update task status")
    public ResponseEntity<ApiResponse<TaskDto.Response>> updateStatus(
        @PathVariable UUID id, @Valid @RequestBody TaskDto.UpdateStatusRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", service.updateStatus(id, req)));
    }

    @PutMapping("/{id}/log-hours")
    @PreAuthorize("hasAnyAuthority('PROJECT_WRITE')")
    @Operation(summary = "Log hours on task")
    public ResponseEntity<ApiResponse<TaskDto.Response>> logHours(
        @PathVariable UUID id, @Valid @RequestBody TaskDto.LogHoursRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Hours logged", service.logHours(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PROJECT_WRITE')")
    @Operation(summary = "Delete task")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Task deleted", null));
    }
}
