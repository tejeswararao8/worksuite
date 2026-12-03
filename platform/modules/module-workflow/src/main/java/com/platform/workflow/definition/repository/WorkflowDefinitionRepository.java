package com.platform.workflow.definition.repository;

import com.platform.workflow.definition.entity.WorkflowDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinition, UUID> {
    List<WorkflowDefinition> findByCompanyId(UUID companyId);
    Optional<WorkflowDefinition> findByCompanyIdAndEntityType(UUID companyId, String entityType);
    Optional<WorkflowDefinition> findByIdAndCompanyId(UUID id, UUID companyId);
}
