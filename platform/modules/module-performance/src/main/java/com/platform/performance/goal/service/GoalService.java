package com.platform.performance.goal.service;

import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.performance.goal.dto.GoalDto;
import com.platform.performance.goal.entity.Goal;
import com.platform.performance.goal.repository.GoalRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class GoalService {

    private final GoalRepository repository;

    @Auditable(entity = "Goal", action = AuditLog.AuditAction.CREATE)
    public GoalDto.Response create(GoalDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Goal goal = Goal.builder()
            .employeeId(req.getEmployeeId()).title(req.getTitle())
            .description(req.getDescription()).targetValue(req.getTargetValue())
            .startDate(req.getStartDate()).dueDate(req.getDueDate())
            .category(req.getCategory()).cycleYear(req.getCycleYear())
            .cycleQuarter(req.getCycleQuarter()).status(Goal.GoalStatus.IN_PROGRESS)
            .build();
        goal.setCompanyId(companyId);
        return toResponse(repository.save(goal));
    }

    @Transactional(readOnly = true)
    public PagedResponse<GoalDto.Response> listByEmployee(UUID employeeId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(repository.findByEmployeeIdAndCompanyIdAndIsActiveTrue(employeeId, companyId, pageable).map(this::toResponse));
    }

    @Auditable(entity = "Goal", action = AuditLog.AuditAction.UPDATE)
    public GoalDto.Response updateProgress(UUID id, GoalDto.UpdateProgressRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Goal goal = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Goal"));
        goal.setAchievedValue(req.getAchievedValue());
        if (req.getStatus() != null) goal.setStatus(req.getStatus());
        return toResponse(repository.save(goal));
    }

    @Auditable(entity = "Goal", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Goal goal = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Goal"));
        goal.setIsActive(false);
        repository.save(goal);
    }

    private GoalDto.Response toResponse(Goal g) {
        GoalDto.Response r = new GoalDto.Response();
        r.setId(g.getId()); r.setEmployeeId(g.getEmployeeId()); r.setTitle(g.getTitle());
        r.setDescription(g.getDescription()); r.setTargetValue(g.getTargetValue());
        r.setAchievedValue(g.getAchievedValue()); r.setStartDate(g.getStartDate());
        r.setDueDate(g.getDueDate()); r.setStatus(g.getStatus()); r.setCategory(g.getCategory());
        r.setCycleYear(g.getCycleYear()); r.setCycleQuarter(g.getCycleQuarter());
        r.setCreatedAt(g.getCreatedAt());
        return r;
    }
}
