package com.platform.hr.separation.service;

import com.platform.api.PlatformException;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.hr.employee.entity.Employee;
import com.platform.hr.employee.repository.EmployeeRepository;
import com.platform.hr.separation.dto.SeparationDto;
import com.platform.hr.separation.entity.SeparationRequest;
import com.platform.hr.separation.entity.SeparationRequest.FnFStatus;
import com.platform.hr.separation.entity.SeparationRequest.SeparationStatus;
import com.platform.hr.separation.repository.SeparationRepository;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SeparationService {

    private final SeparationRepository repository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;

    @Auditable(entity = "SeparationRequest", action = AuditLog.AuditAction.CREATE)
    public SeparationDto.Response create(SeparationDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        repository.findByEmployeeIdAndCompanyIdAndStatusNotIn(req.getEmployeeId(), companyId,
            List.of(SeparationStatus.REJECTED, SeparationStatus.WITHDRAWN, SeparationStatus.COMPLETED))
            .ifPresent(s -> { throw PlatformException.conflict("Active separation request already exists"); });

        int noticeDays = (int) ChronoUnit.DAYS.between(req.getResignationDate(), req.getLastWorkingDay());

        SeparationRequest sep = SeparationRequest.builder()
            .employeeId(req.getEmployeeId())
            .separationType(req.getSeparationType())
            .resignationDate(req.getResignationDate())
            .lastWorkingDay(req.getLastWorkingDay())
            .noticePeriodDays(noticeDays)
            .reason(req.getReason())
            .status(SeparationStatus.SUBMITTED)
            .exitInterviewDone(false)
            .fnfStatus(FnFStatus.PENDING)
            .build();
        sep.setCompanyId(companyId);
        SeparationRequest saved = repository.save(sep);

        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(req.getEmployeeId())
            .title("Separation Request Submitted")
            .message("Your separation request has been submitted and is under review.")
            .type(Notification.NotificationType.GENERAL)
            .referenceId(saved.getId().toString()).referenceType("SEPARATION").build());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public com.platform.api.PagedResponse<SeparationDto.Response> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return com.platform.api.PagedResponse.of(
            repository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toResponse));
    }

    @Auditable(entity = "SeparationRequest", action = AuditLog.AuditAction.UPDATE)
    public SeparationDto.Response approve(UUID id, SeparationDto.ApprovalRequest req, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        SeparationRequest sep = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("SeparationRequest"));
        sep.setStatus(req.getStatus());
        sep.setApprovedBy(approverId);
        sep.setHrRemarks(req.getHrRemarks());

        if (req.getStatus() == SeparationStatus.APPROVED) {
            employeeRepository.findById(sep.getEmployeeId()).ifPresent(e -> {
                e.setEmploymentStatus(Employee.EmploymentStatus.RESIGNED);
                employeeRepository.save(e);
            });
        }

        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(sep.getEmployeeId())
            .title("Separation Request " + req.getStatus().name())
            .message("Your separation request has been " + req.getStatus().name().toLowerCase())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("SEPARATION").build());

        return toResponse(repository.save(sep));
    }

    @Auditable(entity = "SeparationRequest", action = AuditLog.AuditAction.UPDATE)
    public SeparationDto.Response submitExitInterview(UUID id, SeparationDto.ExitInterviewRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        SeparationRequest sep = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("SeparationRequest"));
        sep.setExitInterviewDone(true);
        sep.setExitInterviewerId(req.getExitInterviewerId());
        sep.setExitInterviewDate(req.getExitInterviewDate());
        sep.setOverallExperienceRating(req.getOverallExperienceRating());
        sep.setWouldRecommendCompany(req.getWouldRecommendCompany());
        sep.setExitFeedback(req.getExitFeedback());
        return toResponse(repository.save(sep));
    }

    @Auditable(entity = "SeparationRequest", action = AuditLog.AuditAction.UPDATE)
    public SeparationDto.Response processFnF(UUID id, SeparationDto.FnFRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        SeparationRequest sep = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("SeparationRequest"));
        sep.setFnfStatus(FnFStatus.COMPLETED);
        sep.setFnfProcessedBy(req.getFnfProcessedBy());
        sep.setFnfProcessedDate(req.getFnfProcessedDate());
        if (sep.getExitInterviewDone()) sep.setStatus(SeparationStatus.COMPLETED);
        return toResponse(repository.save(sep));
    }

    @Auditable(entity = "SeparationRequest", action = AuditLog.AuditAction.UPDATE)
    public SeparationDto.Response requestNoticeBuyout(UUID id, SeparationDto.NoticeBuyoutRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        SeparationRequest sep = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("SeparationRequest"));
        sep.setNoticeBuyoutRequested(true);
        sep.setNoticeBuyoutDays(req.getBuyoutDays());
        sep.setNoticeBuyoutAmount(req.getBuyoutAmount());
        sep.setNoticeBuyoutStatus(SeparationRequest.NoticeBuyoutStatus.REQUESTED);
        // Adjust last working day by reducing notice period
        if (sep.getLastWorkingDay() != null)
            sep.setLastWorkingDay(sep.getLastWorkingDay().minusDays(req.getBuyoutDays()));
        return toResponse(repository.save(sep));
    }

    @Auditable(entity = "SeparationRequest", action = AuditLog.AuditAction.UPDATE)
    public SeparationDto.Response approveNoticeBuyout(UUID id, SeparationDto.NoticeBuyoutApprovalRequest req, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        SeparationRequest sep = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("SeparationRequest"));
        sep.setNoticeBuyoutStatus(req.getStatus());
        sep.setNoticeBuyoutApprovedBy(approverId);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(sep.getEmployeeId())
            .title("Notice Buyout " + req.getStatus().name())
            .message("Your notice period buyout request has been " + req.getStatus().name().toLowerCase())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("SEPARATION").build());
        return toResponse(repository.save(sep));
    }

    private SeparationDto.Response toResponse(SeparationRequest s) {
        SeparationDto.Response r = new SeparationDto.Response();
        r.setId(s.getId()); r.setEmployeeId(s.getEmployeeId());
        r.setSeparationType(s.getSeparationType()); r.setResignationDate(s.getResignationDate());
        r.setLastWorkingDay(s.getLastWorkingDay()); r.setNoticePeriodDays(s.getNoticePeriodDays());
        r.setReason(s.getReason()); r.setStatus(s.getStatus());
        r.setApprovedBy(s.getApprovedBy()); r.setHrRemarks(s.getHrRemarks());
        r.setExitInterviewDone(s.getExitInterviewDone()); r.setExitInterviewerId(s.getExitInterviewerId());
        r.setExitInterviewDate(s.getExitInterviewDate()); r.setOverallExperienceRating(s.getOverallExperienceRating());
        r.setWouldRecommendCompany(s.getWouldRecommendCompany()); r.setExitFeedback(s.getExitFeedback());
        r.setFnfStatus(s.getFnfStatus()); r.setFnfProcessedBy(s.getFnfProcessedBy());
        r.setFnfProcessedDate(s.getFnfProcessedDate());
        r.setNoticeBuyoutRequested(s.getNoticeBuyoutRequested()); r.setNoticeBuyoutDays(s.getNoticeBuyoutDays());
        r.setNoticeBuyoutAmount(s.getNoticeBuyoutAmount()); r.setNoticeBuyoutStatus(s.getNoticeBuyoutStatus());
        r.setNoticeBuyoutApprovedBy(s.getNoticeBuyoutApprovedBy());
        r.setCreatedAt(s.getCreatedAt());
        employeeRepository.findById(s.getEmployeeId()).ifPresent(e ->
            r.setEmployeeName(e.getFirstName() + " " + e.getLastName()));
        return r;
    }
}
