package com.platform.workflow.instance.controller;

import com.platform.api.response.ApiResponse;
import com.platform.security.CurrentUser;
import com.platform.workflow.definition.dto.WorkflowDto.*;
import com.platform.workflow.instance.service.WorkflowEngineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/workflow/instances")
@RequiredArgsConstructor
public class WorkflowInstanceController {

    private final WorkflowEngineService engine;

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<InstanceResponse>> start(
            @RequestParam String entityType,
            @RequestParam UUID entityId,
            @CurrentUser UUID initiatedBy) {
        return ResponseEntity.ok(ApiResponse.success("Workflow started",
                engine.startWorkflow(entityType, entityId, initiatedBy)));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<InstanceResponse>> approve(
            @PathVariable UUID id,
            @CurrentUser UUID approverId,
            @RequestBody(required = false) ActionRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Step approved", engine.approve(id, approverId, req)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<InstanceResponse>> reject(
            @PathVariable UUID id,
            @CurrentUser UUID approverId,
            @RequestBody(required = false) ActionRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Step rejected", engine.reject(id, approverId, req)));
    }

    @PostMapping("/{id}/delegate")
    public ResponseEntity<ApiResponse<InstanceResponse>> delegate(
            @PathVariable UUID id,
            @CurrentUser UUID approverId,
            @RequestBody ActionRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Delegated", engine.delegate(id, approverId, req)));
    }

    @GetMapping("/my-approvals")
    public ResponseEntity<ApiResponse<List<InstanceResponse>>> myPendingApprovals(@CurrentUser UUID approverId) {
        return ResponseEntity.ok(ApiResponse.success(engine.getMyPendingApprovals(approverId)));
    }

    @GetMapping("/entity")
    public ResponseEntity<ApiResponse<InstanceResponse>> getByEntity(
            @RequestParam String entityType,
            @RequestParam UUID entityId) {
        return ResponseEntity.ok(ApiResponse.success(engine.getByEntityId(entityType, entityId)));
    }
}
