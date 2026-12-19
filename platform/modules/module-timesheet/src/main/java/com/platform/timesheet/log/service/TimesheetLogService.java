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

    /**
     * Log time for the authenticated employee.
     * employeeId is resolved from the JWT by the controller — never from the request body.
     */
    @Auditable(entity = "TimesheetLog", action = AuditLog.AuditAction.CREATE)
    public TimesheetLogDto.Response log(UUID employeeId, TimesheetLogDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        TimesheetLog log = TimesheetLog.builder()
            .employeeId(employeeId)
            .projectId(req.getProjectId())
            .taskId(req.getTaskId())
            .logDate(req.getLogDate())
            .hoursLogged(req.getHoursLogged())
            .description(req.getDescription())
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

    /**
     * Submit a draft log for approval.
     * callerEmployeeId must own the log; HR admins are not exempt — only the owner submits.
     */
    public TimesheetLogDto.Response submit(UUID id, UUID callerEmployeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        TimesheetLog log = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("TimesheetLog"));
        if (!log.getEmployeeId().equals(callerEmployeeId))
            throw PlatformException.forbidden("You can only submit your own timesheet logs");
        if (log.getStatus() != LogStatus.DRAFT)
            throw PlatformException.badRequest("Only draft logs can be submitted");
        log.setStatus(LogStatus.SUBMITTED);
        return toResponse(repository.save(log));
    }

    /**
     * Delete a draft log.
     * callerEmployeeId must own the log.
     */
    public void delete(UUID id, UUID callerEmployeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        TimesheetLog log = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("TimesheetLog"));
        if (!log.getEmployeeId().equals(callerEmployeeId))
            throw PlatformException.forbidden("You can only delete your own timesheet logs");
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
