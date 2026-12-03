package com.platform.performance.appraisal.service;

import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.performance.appraisal.dto.AppraisalDto;
import com.platform.performance.appraisal.entity.Appraisal;
import com.platform.performance.appraisal.entity.Appraisal.AppraisalStatus;
import com.platform.performance.appraisal.repository.AppraisalRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AppraisalService {

    private final AppraisalRepository repository;
    private final NotificationService notificationService;

    @Auditable(entity = "Appraisal", action = AuditLog.AuditAction.CREATE)
    public AppraisalDto.Response create(AppraisalDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        if (repository.existsByEmployeeIdAndCompanyIdAndCycleYearAndCycleType(req.getEmployeeId(), companyId, req.getCycleYear(), req.getCycleType()))
            throw PlatformException.conflict("Appraisal already exists for this cycle");
        Appraisal appraisal = Appraisal.builder()
            .employeeId(req.getEmployeeId()).reviewerId(req.getReviewerId())
            .cycleName(req.getCycleName()).cycleYear(req.getCycleYear())
            .cycleType(req.getCycleType()).reviewStartDate(req.getReviewStartDate())
            .reviewEndDate(req.getReviewEndDate()).status(AppraisalStatus.PENDING)
            .build();
        appraisal.setCompanyId(companyId);
        Appraisal saved = repository.save(appraisal);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(req.getEmployeeId())
            .title("Appraisal Initiated").message("Your " + req.getCycleName() + " appraisal has been initiated.")
            .type(Notification.NotificationType.GENERAL)
            .referenceId(saved.getId().toString()).referenceType("APPRAISAL").build());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AppraisalDto.Response> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(repository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toResponse));
    }

    @Auditable(entity = "Appraisal", action = AuditLog.AuditAction.UPDATE)
    public AppraisalDto.Response submitSelfReview(UUID id, AppraisalDto.SelfReviewRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Appraisal a = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Appraisal"));
        if (a.getStatus() != AppraisalStatus.PENDING)
            throw PlatformException.badRequest("Self review already submitted");
        a.setSelfRating(req.getSelfRating());
        a.setSelfComments(req.getSelfComments());
        a.setStatus(AppraisalStatus.SELF_REVIEW);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(a.getReviewerId())
            .title("Self Review Submitted").message("Employee has submitted self review. Please complete manager review.")
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("APPRAISAL").build());
        return toResponse(repository.save(a));
    }

    @Auditable(entity = "Appraisal", action = AuditLog.AuditAction.UPDATE)
    public AppraisalDto.Response submitManagerReview(UUID id, AppraisalDto.ManagerReviewRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Appraisal a = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Appraisal"));
        a.setManagerRating(req.getManagerRating());
        a.setManagerComments(req.getManagerComments());
        a.setIncrementPercent(req.getIncrementPercent());
        a.setFinalRating(((a.getSelfRating() != null ? a.getSelfRating() : 0.0) + req.getManagerRating()) / 2);
        a.setStatus(AppraisalStatus.COMPLETED);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(a.getEmployeeId())
            .title("Appraisal Completed").message("Your appraisal has been completed. Final rating: " + a.getFinalRating())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("APPRAISAL").build());
        return toResponse(repository.save(a));
    }

    private AppraisalDto.Response toResponse(Appraisal a) {
        AppraisalDto.Response r = new AppraisalDto.Response();
        r.setId(a.getId()); r.setEmployeeId(a.getEmployeeId()); r.setReviewerId(a.getReviewerId());
        r.setCycleName(a.getCycleName()); r.setCycleYear(a.getCycleYear()); r.setCycleType(a.getCycleType());
        r.setReviewStartDate(a.getReviewStartDate()); r.setReviewEndDate(a.getReviewEndDate());
        r.setSelfRating(a.getSelfRating()); r.setManagerRating(a.getManagerRating());
        r.setFinalRating(a.getFinalRating()); r.setSelfComments(a.getSelfComments());
        r.setManagerComments(a.getManagerComments()); r.setStatus(a.getStatus());
        r.setIncrementPercent(a.getIncrementPercent()); r.setCreatedAt(a.getCreatedAt());
        return r;
    }
}
