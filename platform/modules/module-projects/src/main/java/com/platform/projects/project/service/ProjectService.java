package com.platform.projects.project.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.projects.project.dto.ProjectDto;
import com.platform.projects.project.entity.Project;
import com.platform.projects.project.repository.ProjectRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository repository;

    @Auditable(entity = "Project", action = AuditLog.AuditAction.CREATE)
    public ProjectDto.Response create(ProjectDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Project project = Project.builder()
            .name(req.getName()).description(req.getDescription())
            .ownerId(req.getOwnerId()).startDate(req.getStartDate())
            .endDate(req.getEndDate()).status(Project.ProjectStatus.ACTIVE)
            .priority(req.getPriority() != null ? req.getPriority() : Project.Priority.MEDIUM)
            .color(req.getColor()).build();
        project.setCompanyId(companyId);
        return toResponse(repository.save(project));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProjectDto.Response> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public ProjectDto.Response findById(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .map(this::toResponse)
            .orElseThrow(() -> PlatformException.notFound("Project"));
    }

    @Auditable(entity = "Project", action = AuditLog.AuditAction.UPDATE)
    public ProjectDto.Response updateStatus(UUID id, Project.ProjectStatus status) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Project project = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Project"));
        project.setStatus(status);
        return toResponse(repository.save(project));
    }

    @Auditable(entity = "Project", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Project project = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Project"));
        project.setIsActive(false);
        repository.save(project);
    }

    private ProjectDto.Response toResponse(Project p) {
        ProjectDto.Response r = new ProjectDto.Response();
        r.setId(p.getId()); r.setName(p.getName()); r.setDescription(p.getDescription());
        r.setOwnerId(p.getOwnerId()); r.setStartDate(p.getStartDate()); r.setEndDate(p.getEndDate());
        r.setStatus(p.getStatus()); r.setPriority(p.getPriority()); r.setColor(p.getColor());
        r.setCreatedAt(p.getCreatedAt());
        return r;
    }
}
