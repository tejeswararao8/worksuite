package com.platform.workflow.instance.service;

import com.platform.api.PlatformException;
import com.platform.tenancy.TenantContext;
import com.platform.workflow.definition.dto.WorkflowDto.*;
import com.platform.workflow.definition.entity.WorkflowDefinition;
import com.platform.workflow.definition.entity.WorkflowStep;
import com.platform.workflow.definition.repository.WorkflowDefinitionRepository;
import com.platform.workflow.instance.entity.WorkflowApproval;
import com.platform.workflow.instance.entity.WorkflowApproval.ApprovalStatus;
import com.platform.workflow.instance.entity.WorkflowInstance;
import com.platform.workflow.instance.entity.WorkflowInstance.InstanceStatus;
import com.platform.workflow.instance.repository.WorkflowApprovalRepository;
import com.platform.workflow.instance.repository.WorkflowInstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkflowEngineService {

    private final WorkflowDefinitionRepository definitionRepo;
    private final WorkflowInstanceRepository instanceRepo;
    private final WorkflowApprovalRepository approvalRepo;

    /**
     * Start a workflow instance for a given entity.
     * Called by any module (leave, expense, etc.) when a request is submitted.
     */
    @Transactional
    public InstanceResponse startWorkflow(String entityType, UUID entityId, UUID initiatedBy) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());

        WorkflowDefinition def = definitionRepo.findByCompanyIdAndEntityType(companyId, entityType)
                .orElseThrow(() -> PlatformException.notFound("No workflow defined for: " + entityType));

        List<WorkflowStep> steps = def.getSteps();
        if (steps.isEmpty())
            throw PlatformException.badRequest("Workflow has no steps configured");

        WorkflowInstance instance = WorkflowInstance.builder()
                .definitionId(def.getId())
                .entityType(entityType)
                .entityId(entityId)
                .initiatedBy(initiatedBy)
                .currentStep(1)
                .totalSteps(steps.size())
                .status(InstanceStatus.IN_PROGRESS)
                .build();
        instance.setCompanyId(companyId);
        instance = instanceRepo.save(instance);

        // Create approval record for step 1
        WorkflowStep firstStep = steps.get(0);
        createApprovalRecord(instance, firstStep);

        return toInstanceResponse(instance);
    }

    @Transactional
    public InstanceResponse approve(UUID instanceId, UUID approverId, ActionRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        WorkflowInstance instance = instanceRepo.findByIdAndCompanyId(instanceId, companyId)
                .orElseThrow(() -> PlatformException.notFound("Workflow instance"));

        if (instance.getStatus() != InstanceStatus.IN_PROGRESS)
            throw PlatformException.badRequest("Workflow is not in progress");

        WorkflowApproval approval = approvalRepo
                .findByInstanceIdAndStepOrder(instanceId, instance.getCurrentStep())
                .orElseThrow(() -> PlatformException.notFound("Approval record"));

        if (!approval.getApproverId().equals(approverId))
            throw PlatformException.forbidden("You are not the approver for this step");

        approval.setStatus(ApprovalStatus.APPROVED);
        approval.setActionAt(LocalDateTime.now());
        approval.setRemarks(req != null ? req.getRemarks() : null);
        approvalRepo.save(approval);

        // Advance to next step or complete
        if (instance.getCurrentStep() < instance.getTotalSteps()) {
            instance.setCurrentStep(instance.getCurrentStep() + 1);
            instanceRepo.save(instance);

            // Create approval record for next step
            WorkflowDefinition def = definitionRepo.findById(instance.getDefinitionId())
                    .orElseThrow(() -> PlatformException.notFound("Workflow definition"));
            WorkflowStep nextStep = def.getSteps().stream()
                    .filter(s -> s.getStepOrder().equals(instance.getCurrentStep()))
                    .findFirst()
                    .orElseThrow(() -> PlatformException.notFound("Next workflow step"));
            createApprovalRecord(instance, nextStep);
        } else {
            instance.setStatus(InstanceStatus.APPROVED);
            instance.setCompletedAt(LocalDateTime.now());
            instanceRepo.save(instance);
        }

        return toInstanceResponse(instance);
    }

    @Transactional
    public InstanceResponse reject(UUID instanceId, UUID approverId, ActionRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        WorkflowInstance instance = instanceRepo.findByIdAndCompanyId(instanceId, companyId)
                .orElseThrow(() -> PlatformException.notFound("Workflow instance"));

        if (instance.getStatus() != InstanceStatus.IN_PROGRESS)
            throw PlatformException.badRequest("Workflow is not in progress");

        WorkflowApproval approval = approvalRepo
                .findByInstanceIdAndStepOrder(instanceId, instance.getCurrentStep())
                .orElseThrow(() -> PlatformException.notFound("Approval record"));

        if (!approval.getApproverId().equals(approverId))
            throw PlatformException.forbidden("You are not the approver for this step");

        approval.setStatus(ApprovalStatus.REJECTED);
        approval.setActionAt(LocalDateTime.now());
        approval.setRemarks(req != null ? req.getRemarks() : null);
        approvalRepo.save(approval);

        instance.setStatus(InstanceStatus.REJECTED);
        instance.setCompletedAt(LocalDateTime.now());
        instanceRepo.save(instance);

        return toInstanceResponse(instance);
    }

    @Transactional
    public InstanceResponse delegate(UUID instanceId, UUID approverId, ActionRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        WorkflowInstance instance = instanceRepo.findByIdAndCompanyId(instanceId, companyId)
                .orElseThrow(() -> PlatformException.notFound("Workflow instance"));

        WorkflowApproval approval = approvalRepo
                .findByInstanceIdAndStepOrder(instanceId, instance.getCurrentStep())
                .orElseThrow(() -> PlatformException.notFound("Approval record"));

        if (!approval.getApproverId().equals(approverId))
            throw PlatformException.forbidden("You are not the approver for this step");

        if (req == null || req.getDelegateTo() == null)
            throw PlatformException.badRequest("Delegate target required");

        approval.setStatus(ApprovalStatus.DELEGATED);
        approval.setDelegatedTo(req.getDelegateTo());
        approval.setRemarks(req.getRemarks());
        approval.setActionAt(LocalDateTime.now());
        approvalRepo.save(approval);

        // Create new approval record for the delegate
        WorkflowApproval delegated = WorkflowApproval.builder()
                .instance(instance)
                .stepId(approval.getStepId())
                .stepOrder(approval.getStepOrder())
                .approverId(req.getDelegateTo())
                .status(ApprovalStatus.PENDING)
                .build();
        delegated.setCompanyId(companyId);
        approvalRepo.save(delegated);

        return toInstanceResponse(instance);
    }

    public List<InstanceResponse> getMyPendingApprovals(UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return approvalRepo.findByApproverIdAndStatus(approverId, ApprovalStatus.PENDING)
                .stream()
                .map(a -> instanceRepo.findById(a.getInstance().getId()).orElse(null))
                .filter(i -> i != null && i.getCompanyId().equals(companyId))
                .map(this::toInstanceResponse)
                .collect(Collectors.toList());
    }

    public InstanceResponse getByEntityId(String entityType, UUID entityId) {
        return instanceRepo.findByEntityIdAndEntityTypeAndStatus(entityId, entityType, InstanceStatus.IN_PROGRESS)
                .map(this::toInstanceResponse)
                .orElse(null);
    }

    private void createApprovalRecord(WorkflowInstance instance, WorkflowStep step) {
        UUID approverId = resolveApprover(step, instance.getInitiatedBy());
        WorkflowApproval approval = WorkflowApproval.builder()
                .instance(instance)
                .stepId(step.getId())
                .stepOrder(step.getStepOrder())
                .approverId(approverId)
                .status(ApprovalStatus.PENDING)
                .build();
        approval.setCompanyId(instance.getCompanyId());
        approvalRepo.save(approval);
    }

    private UUID resolveApprover(WorkflowStep step, UUID initiatedBy) {
        return switch (step.getApproverType()) {
            case SPECIFIC_USER -> step.getApproverId();
            // For DIRECT_MANAGER, DEPARTMENT_HEAD, HR_MANAGER — would resolve via HR module
            // For now fall back to approverId if set, else initiatedBy (placeholder)
            default -> step.getApproverId() != null ? step.getApproverId() : initiatedBy;
        };
    }

    private InstanceResponse toInstanceResponse(WorkflowInstance i) {
        List<ApprovalResponse> approvals = approvalRepo.findByInstanceId(i.getId()).stream()
                .map(a -> ApprovalResponse.builder()
                        .id(a.getId()).instanceId(i.getId())
                        .stepOrder(a.getStepOrder()).approverId(a.getApproverId())
                        .status(a.getStatus()).actionAt(a.getActionAt())
                        .remarks(a.getRemarks()).delegatedTo(a.getDelegatedTo())
                        .build())
                .collect(Collectors.toList());

        return InstanceResponse.builder()
                .id(i.getId()).entityId(i.getEntityId()).entityType(i.getEntityType())
                .initiatedBy(i.getInitiatedBy()).currentStep(i.getCurrentStep())
                .totalSteps(i.getTotalSteps()).status(i.getStatus())
                .completedAt(i.getCompletedAt()).approvals(approvals)
                .build();
    }
}
