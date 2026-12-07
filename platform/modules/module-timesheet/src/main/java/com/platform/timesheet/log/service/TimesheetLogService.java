package com.platform.timesheet.log.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.timesheet.log.dto.TimesheetLogDto;
import com.platform.timesheet.log.entity.TimesheetLog;
import com.platform.timesheet.log.entity.TimesheetLog.LogStatus;
import com.platform.timesheet.log.repository.TimesheetLogRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TimesheetLogService {

    private final TimesheetLogRepository repository;

    @Auditable(entity = "TimesheetLog", action = AuditLog.AuditAction.CREATE)
    public TimesheetLogDto.Response log(TimesheetLogDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        TimesheetLog log = TimesheetLog.builder()
            .employeeId(req.getEmployeeId()).projectId(req.getProjectId())
            .taskId(req.getTaskId()).logDate(req.getLogDate())
            .hoursLogged(req.getHoursLogged()).description(req.getDescription())
            .workType(req.getWorkType() != null ? req.getWorkType() : TimesheetLog.WorkType.REGULAR)
            .status(LogStatus.DRAFT).build();
        log.setCompanyId(companyId);
        return toResponse(repository.save(log));
    }

    @Transactional(readOnly = true)
    public List<TimesheetLogDto.Response> getByWeek(UUID employeeId, LocalDate from, LocalDate to) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByEmployeeIdAndCompanyIdAndLogDateBetweenAndIsActiveTrue(employeeId, companyId, from, to)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<TimesheetLogDto.Response> listByEmployee(UUID employeeId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByEmployeeIdAndCompanyIdAndIsActiveTrue(employeeId, companyId, pageable).map(this::toResponse));
    }

    public TimesheetLogDto.Response submit(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        TimesheetLog log = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("TimesheetLog"));
        log.setStatus(LogStatus.SUBMITTED);
        return toResponse(repository.save(log));
    }

    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        TimesheetLog log = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("TimesheetLog"));
        if (log.getStatus() != LogStatus.DRAFT)
            throw PlatformException.badRequest("Only draft logs can be deleted");
        log.setIsActive(false);
        repository.save(log);
    }

    private TimesheetLogDto.Response toResponse(TimesheetLog t) {
        TimesheetLogDto.Response r = new TimesheetLogDto.Response();
        r.setId(t.getId()); r.setEmployeeId(t.getEmployeeId()); r.setProjectId(t.getProjectId());
        r.setTaskId(t.getTaskId()); r.setLogDate(t.getLogDate()); r.setHoursLogged(t.getHoursLogged());
        r.setDescription(t.getDescription()); r.setWorkType(t.getWorkType()); r.setStatus(t.getStatus());
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
