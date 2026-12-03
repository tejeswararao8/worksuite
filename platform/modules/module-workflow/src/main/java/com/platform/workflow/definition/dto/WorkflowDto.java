package com.platform.workflow.definition.dto;

import com.platform.workflow.definition.entity.WorkflowStep.ApproverType;
import com.platform.workflow.instance.entity.WorkflowApproval.ApprovalStatus;
import com.platform.workflow.instance.entity.WorkflowInstance.InstanceStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class WorkflowDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DefinitionRequest {
        private String name;
        private String module;
        private String entityType;
        private String description;
        private List<StepRequest> steps;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StepRequest {
        private Integer stepOrder;
        private String stepName;
        private ApproverType approverType;
        private UUID approverId;
        private String approverRole;
        private Boolean isMandatory;
        private Integer timeoutHours;
        private UUID escalateToId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DefinitionResponse {
        private UUID id;
        private String name;
        private String module;
        private String entityType;
        private String description;
        private List<StepResponse> steps;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StepResponse {
        private UUID id;
        private Integer stepOrder;
        private String stepName;
        private ApproverType approverType;
        private UUID approverId;
        private String approverRole;
        private Boolean isMandatory;
        private Integer timeoutHours;
        private UUID escalateToId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InstanceResponse {
        private UUID id;
        private UUID entityId;
        private String entityType;
        private UUID initiatedBy;
        private Integer currentStep;
        private Integer totalSteps;
        private InstanceStatus status;
        private LocalDateTime completedAt;
        private List<ApprovalResponse> approvals;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ApprovalResponse {
        private UUID id;
        private UUID instanceId;
        private Integer stepOrder;
        private UUID approverId;
        private ApprovalStatus status;
        private LocalDateTime actionAt;
        private String remarks;
        private UUID delegatedTo;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ActionRequest {
        private String remarks;
        private UUID delegateTo;
    }
}
