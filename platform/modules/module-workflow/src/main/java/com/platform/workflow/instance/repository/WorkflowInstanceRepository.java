package com.platform.workflow.instance.repository;

import com.platform.workflow.instance.entity.WorkflowInstance;
import com.platform.workflow.instance.entity.WorkflowInstance.InstanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, UUID> {
    Optional<WorkflowInstance> findByEntityIdAndEntityTypeAndStatus(UUID entityId, String entityType, InstanceStatus status);
    List<WorkflowInstance> findByCompanyIdAndStatus(UUID companyId, InstanceStatus status);
    Optional<WorkflowInstance> findByIdAndCompanyId(UUID id, UUID companyId);
}
