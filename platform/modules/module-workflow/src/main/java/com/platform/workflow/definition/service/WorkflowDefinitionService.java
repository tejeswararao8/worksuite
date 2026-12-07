package com.platform.workflow.definition.service;

import com.platform.api.PlatformException;
import com.platform.tenancy.TenantContext;
import com.platform.workflow.definition.dto.WorkflowDto.*;
import com.platform.workflow.definition.entity.WorkflowDefinition;
import com.platform.workflow.definition.entity.WorkflowStep;
import com.platform.workflow.definition.repository.WorkflowDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkflowDefinitionService {

    private final WorkflowDefinitionRepository repo;

    @Transactional
    public DefinitionResponse create(DefinitionRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());

        if (repo.findByCompanyIdAndEntityType(companyId, req.getEntityType()).isPresent())
            throw PlatformException.conflict("Workflow already defined for entity type: " + req.getEntityType());

        WorkflowDefinition def = WorkflowDefinition.builder()
                .name(req.getName())
                .module(req.getModule())
                .entityType(req.getEntityType())
                .description(req.getDescription())
                .build();
        def.setCompanyId(companyId);

        if (req.getSteps() != null) {
            req.getSteps().forEach(s -> {
                WorkflowStep step = buildStep(s, def);
                def.getSteps().add(step);
            });
        }

        return toResponse(repo.save(def));
    }

    @Transactional
    public DefinitionResponse update(UUID id, DefinitionRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        WorkflowDefinition def = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Workflow definition"));

        def.setName(req.getName());
        def.setDescription(req.getDescription());
        def.getSteps().clear();

        if (req.getSteps() != null) {
            req.getSteps().forEach(s -> def.getSteps().add(buildStep(s, def)));
        }

        return toResponse(repo.save(def));
    }

    public List<DefinitionResponse> listAll() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repo.findByCompanyId(companyId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public DefinitionResponse getByEntityType(String entityType) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repo.findByCompanyIdAndEntityType(companyId, entityType)
                .map(this::toResponse)
                .orElseThrow(() -> PlatformException.notFound("Workflow for entity type: " + entityType));
    }

    @Transactional
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        WorkflowDefinition def = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Workflow definition"));
        repo.delete(def);
    }

    private WorkflowStep buildStep(StepRequest s, WorkflowDefinition def) {
        WorkflowStep step = WorkflowStep.builder()
                .definition(def)
                .stepOrder(s.getStepOrder())
                .stepName(s.getStepName())
                .approverType(s.getApproverType())
                .approverId(s.getApproverId())
                .approverRole(s.getApproverRole())
                .isMandatory(s.getIsMandatory() != null ? s.getIsMandatory() : true)
                .timeoutHours(s.getTimeoutHours())
                .escalateToId(s.getEscalateToId())
                .build();
        step.setCompanyId(def.getCompanyId());
        return step;
    }

    public DefinitionResponse toResponse(WorkflowDefinition d) {
        return DefinitionResponse.builder()
                .id(d.getId()).name(d.getName()).module(d.getModule())
                .entityType(d.getEntityType()).description(d.getDescription())
                .steps(d.getSteps().stream().map(s -> StepResponse.builder()
                        .id(s.getId()).stepOrder(s.getStepOrder()).stepName(s.getStepName())
                        .approverType(s.getApproverType()).approverId(s.getApproverId())
                        .approverRole(s.getApproverRole()).isMandatory(s.getIsMandatory())
                        .timeoutHours(s.getTimeoutHours()).escalateToId(s.getEscalateToId())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
