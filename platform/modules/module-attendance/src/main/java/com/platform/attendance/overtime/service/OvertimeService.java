package com.platform.attendance.overtime.service;

import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.attendance.overtime.dto.OvertimeDto;
import com.platform.attendance.overtime.entity.OvertimeRequest;
import com.platform.attendance.overtime.entity.OvertimeRequest.OvertimeStatus;
import com.platform.attendance.overtime.repository.OvertimeRepository;
import com.platform.leave.compoff.dto.CompOffDto;
import com.platform.leave.compoff.service.CompOffService;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OvertimeService {

    private final OvertimeRepository repository;
    private final NotificationService notificationService;
    private final CompOffService compOffService;

    @Auditable(entity = "OvertimeRequest", action = AuditLog.AuditAction.CREATE)
    public OvertimeDto.Response create(OvertimeDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        long minutes = ChronoUnit.MINUTES.between(req.getStartTime(), req.getEndTime());
        if (minutes <= 0) throw PlatformException.badRequest("End time must be after start time");

        OvertimeRequest ot = OvertimeRequest.builder()
            .employeeId(req.getEmployeeId())
            .date(req.getDate())
            .startTime(req.getStartTime())
            .endTime(req.getEndTime())
            .overtimeHours(BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP))
            .type(req.getType())
            .reason(req.getReason())
            .status(OvertimeStatus.PENDING)
            .build();
        ot.setCompanyId(companyId);
        return toResponse(repository.save(ot));
    }

    @Transactional(readOnly = true)
    public PagedResponse<OvertimeDto.Response> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(repository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public List<OvertimeDto.Response> listByEmployee(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return repository.findByEmployeeIdAndCompanyIdAndIsActiveTrue(employeeId, companyId)
            .stream().map(this::toResponse).toList();
    }

    @Auditable(entity = "OvertimeRequest", action = AuditLog.AuditAction.UPDATE)
    public OvertimeDto.Response approve(UUID id, OvertimeDto.ApprovalRequest req, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        OvertimeRequest ot = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("OvertimeRequest"));
        if (ot.getStatus() != OvertimeStatus.PENDING)
            throw PlatformException.badRequest("Request already processed");

        ot.setStatus(req.getStatus());
        ot.setApprovedBy(approverId);
        ot.setApproverRemarks(req.getApproverRemarks());

        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(ot.getEmployeeId())
            .title("Overtime Request " + req.getStatus().name())
            .message("Your overtime request for " + ot.getDate() + " has been " + req.getStatus().name().toLowerCase())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("OVERTIME").build());

        OvertimeRequest saved = repository.save(ot);

        // Auto-generate comp-off when weekend/holiday OT is approved
        if (req.getStatus() == OvertimeStatus.APPROVED &&
            (ot.getType() == OvertimeRequest.OvertimeType.WEEKEND || ot.getType() == OvertimeRequest.OvertimeType.HOLIDAY)) {
            CompOffDto compOffDto = new CompOffDto();
            compOffDto.setWorkDate(ot.getDate());
            compOffDto.setHoursWorked(ot.getOvertimeHours().doubleValue());
            compOffDto.setReason("Auto-generated from approved overtime on " + ot.getDate());
            compOffService.request(ot.getEmployeeId(), compOffDto);
        }

        return toResponse(saved);
    }

    private OvertimeDto.Response toResponse(OvertimeRequest o) {
        OvertimeDto.Response r = new OvertimeDto.Response();
        r.setId(o.getId()); r.setEmployeeId(o.getEmployeeId()); r.setDate(o.getDate());
        r.setStartTime(o.getStartTime()); r.setEndTime(o.getEndTime());
        r.setOvertimeHours(o.getOvertimeHours()); r.setType(o.getType());
        r.setReason(o.getReason()); r.setStatus(o.getStatus());
        r.setApprovedBy(o.getApprovedBy()); r.setApproverRemarks(o.getApproverRemarks());
        r.setCreatedAt(o.getCreatedAt());
        return r;
    }
}
