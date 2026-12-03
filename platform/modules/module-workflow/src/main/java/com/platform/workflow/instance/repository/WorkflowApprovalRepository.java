package com.platform.workflow.instance.repository;

import com.platform.workflow.instance.entity.WorkflowApproval;
import com.platform.workflow.instance.entity.WorkflowApproval.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowApprovalRepository extends JpaRepository<WorkflowApproval, UUID> {
    List<WorkflowApproval> findByApproverIdAndStatus(UUID approverId, ApprovalStatus status);
    Optional<WorkflowApproval> findByInstanceIdAndStepOrder(UUID instanceId, int stepOrder);
    List<WorkflowApproval> findByInstanceId(UUID instanceId);
}
