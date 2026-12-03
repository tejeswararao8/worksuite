package com.platform.workflow.definition.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "workflow_steps")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WorkflowStep extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "definition_id", nullable = false)
    private WorkflowDefinition definition;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Column(name = "step_name", nullable = false)
    private String stepName;

    @Enumerated(EnumType.STRING)
    @Column(name = "approver_type", nullable = false)
    private ApproverType approverType;

    /** Specific user UUID — used when approverType = SPECIFIC_USER */
    @Column(name = "approver_id")
    private UUID approverId;

    /** Role name — used when approverType = ROLE */
    @Column(name = "approver_role")
    private String approverRole;

    @Column(name = "is_mandatory", nullable = false)
    private Boolean isMandatory = true;

    @Column(name = "timeout_hours")
    private Integer timeoutHours;

    /** Escalate to this user if timeout exceeded */
    @Column(name = "escalate_to_id")
    private UUID escalateToId;

    public enum ApproverType { SPECIFIC_USER, ROLE, DIRECT_MANAGER, DEPARTMENT_HEAD, HR_MANAGER }
}
