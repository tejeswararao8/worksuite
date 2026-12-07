package com.platform.hr.position.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.hr.department.repository.DepartmentRepository;
import com.platform.hr.designation.repository.DesignationRepository;
import com.platform.hr.employee.repository.EmployeeRepository;
import com.platform.hr.position.dto.PositionDto;
import com.platform.hr.position.entity.Position;
import com.platform.hr.position.entity.Position.PositionStatus;
import com.platform.hr.position.repository.PositionRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PositionService {

    private final PositionRepository repository;
    private final DepartmentRepository departmentRepository;
    private final DesignationRepository designationRepository;
    private final EmployeeRepository employeeRepository;

    @Auditable(entity = "Position", action = AuditLog.AuditAction.CREATE)
    public PositionDto.Response create(PositionDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Position pos = Position.builder()
            .title(req.getTitle()).departmentId(req.getDepartmentId())
            .designationId(req.getDesignationId()).reportsToPositionId(req.getReportsToPositionId())
            .headcount(req.getHeadcount() != null ? req.getHeadcount() : 1)
            .filledCount(0).targetFillDate(req.getTargetFillDate())
            .description(req.getDescription())
            .employmentType(req.getEmploymentType() != null ? req.getEmploymentType() : Position.EmploymentType.FULL_TIME)
            .status(PositionStatus.OPEN)
            .build();
        pos.setCompanyId(companyId);
        return toResponse(repository.save(pos));
    }

    @Transactional(readOnly = true)
    public PagedResponse<PositionDto.Response> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public List<PositionDto.Response> listOpen() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndStatusAndIsActiveTrue(companyId, PositionStatus.OPEN)
            .stream().map(this::toResponse).toList();
    }

    @Auditable(entity = "Position", action = AuditLog.AuditAction.UPDATE)
    public PositionDto.Response update(UUID id, PositionDto.UpdateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Position pos = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Position"));
        if (req.getTitle() != null)               pos.setTitle(req.getTitle());
        if (req.getDesignationId() != null)        pos.setDesignationId(req.getDesignationId());
        if (req.getReportsToPositionId() != null)  pos.setReportsToPositionId(req.getReportsToPositionId());
        if (req.getHeadcount() != null)            pos.setHeadcount(req.getHeadcount());
        if (req.getTargetFillDate() != null)       pos.setTargetFillDate(req.getTargetFillDate());
        if (req.getDescription() != null)          pos.setDescription(req.getDescription());
        if (req.getStatus() != null)               pos.setStatus(req.getStatus());
        if (req.getEmploymentType() != null)       pos.setEmploymentType(req.getEmploymentType());
        return toResponse(repository.save(pos));
    }

    @Auditable(entity = "Position", action = AuditLog.AuditAction.UPDATE)
    public PositionDto.Response fillPosition(UUID id, PositionDto.FillRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Position pos = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Position"));
        pos.setFilledByEmployeeId(req.getEmployeeId());
        pos.setFilledCount(pos.getFilledCount() + 1);
        if (pos.getFilledCount() >= pos.getHeadcount()) pos.setStatus(PositionStatus.FILLED);
        return toResponse(repository.save(pos));
    }

    @Auditable(entity = "Position", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Position pos = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Position"));
        pos.setIsActive(false);
        repository.save(pos);
    }

    private PositionDto.Response toResponse(Position p) {
        UUID companyId = p.getCompanyId();
        PositionDto.Response r = new PositionDto.Response();
        r.setId(p.getId()); r.setTitle(p.getTitle()); r.setDepartmentId(p.getDepartmentId());
        r.setDesignationId(p.getDesignationId()); r.setReportsToPositionId(p.getReportsToPositionId());
        r.setFilledByEmployeeId(p.getFilledByEmployeeId()); r.setStatus(p.getStatus());
        r.setHeadcount(p.getHeadcount()); r.setFilledCount(p.getFilledCount());
        r.setOpenCount(Math.max(0, p.getHeadcount() - p.getFilledCount()));
        r.setTargetFillDate(p.getTargetFillDate()); r.setDescription(p.getDescription());
        r.setEmploymentType(p.getEmploymentType()); r.setCreatedAt(p.getCreatedAt());
        departmentRepository.findByIdAndCompanyIdAndIsActiveTrue(p.getDepartmentId(), companyId)
            .ifPresent(d -> r.setDepartmentName(d.getName()));
        if (p.getDesignationId() != null)
            designationRepository.findByIdAndCompanyIdAndIsActiveTrue(p.getDesignationId(), companyId)
                .ifPresent(d -> r.setDesignationTitle(d.getTitle()));
        if (p.getFilledByEmployeeId() != null)
            employeeRepository.findById(p.getFilledByEmployeeId())
                .ifPresent(e -> r.setFilledByEmployeeName(e.getFirstName() + " " + e.getLastName()));
        return r;
    }
}
