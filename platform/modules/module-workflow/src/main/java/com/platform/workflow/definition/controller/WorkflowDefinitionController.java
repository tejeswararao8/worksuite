package com.platform.workflow.definition.controller;

import com.platform.api.response.ApiResponse;
import com.platform.workflow.definition.dto.WorkflowDto.*;
import com.platform.workflow.definition.service.WorkflowDefinitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/workflow/definitions")
@RequiredArgsConstructor
public class WorkflowDefinitionController {

    private final WorkflowDefinitionService service;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<DefinitionResponse>> create(@RequestBody DefinitionRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Workflow created", service.create(req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<DefinitionResponse>> update(
            @PathVariable UUID id, @RequestBody DefinitionRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Workflow updated", service.update(id, req)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DefinitionResponse>>> listAll() {
        return ResponseEntity.ok(ApiResponse.success(service.listAll()));
    }

    @GetMapping("/entity/{entityType}")
    public ResponseEntity<ApiResponse<DefinitionResponse>> getByEntityType(@PathVariable String entityType) {
        return ResponseEntity.ok(ApiResponse.success(service.getByEntityType(entityType)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Workflow deleted", null));
    }
}
