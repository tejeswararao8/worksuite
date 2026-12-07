package com.platform.performance.feedback.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.performance.feedback.dto.FeedbackDto;
import com.platform.performance.feedback.entity.FeedbackCycle;
import com.platform.performance.feedback.entity.FeedbackRequest;
import com.platform.performance.feedback.entity.FeedbackRequest.FeedbackStatus;
import com.platform.performance.feedback.repository.FeedbackCycleRepository;
import com.platform.performance.feedback.repository.FeedbackRequestRepository;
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
public class FeedbackService {

    private final FeedbackCycleRepository cycleRepository;
    private final FeedbackRequestRepository requestRepository;
    private final NotificationService notificationService;

    @Auditable(entity = "FeedbackCycle", action = AuditLog.AuditAction.CREATE)
    public FeedbackDto.CycleResponse createCycle(FeedbackDto.CreateCycleRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        FeedbackCycle cycle = FeedbackCycle.builder()
            .name(req.getName()).cycleYear(req.getCycleYear())
            .startDate(req.getStartDate()).endDate(req.getEndDate())
            .status(FeedbackCycle.CycleStatus.ACTIVE)
            .build();
        cycle.setCompanyId(companyId);
        return toCycleResponse(cycleRepository.save(cycle));
    }

    @Transactional(readOnly = true)
    public PagedResponse<FeedbackDto.CycleResponse> listCycles(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(cycleRepository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toCycleResponse));
    }

    @Auditable(entity = "FeedbackRequest", action = AuditLog.AuditAction.CREATE)
    public List<FeedbackDto.Response> assignReviewers(FeedbackDto.AssignReviewersRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        cycleRepository.findByIdAndCompanyId(req.getCycleId(), companyId)
            .orElseThrow(() -> PlatformException.notFound("FeedbackCycle"));

        return req.getReviewers().stream().map(assignment -> {
            if (requestRepository.existsByCycleIdAndSubjectIdAndReviewerIdAndCompanyId(
                req.getCycleId(), req.getSubjectId(), assignment.getReviewerId(), companyId))
                throw PlatformException.conflict("Reviewer already assigned");

            FeedbackRequest fr = FeedbackRequest.builder()
                .cycleId(req.getCycleId()).subjectId(req.getSubjectId())
                .reviewerId(assignment.getReviewerId()).reviewerType(assignment.getReviewerType())
                .status(FeedbackStatus.PENDING)
                .build();
            fr.setCompanyId(companyId);
            FeedbackRequest saved = requestRepository.save(fr);

            notificationService.send(NotificationRequest.builder()
                .companyId(companyId).recipientId(assignment.getReviewerId())
                .title("360° Feedback Request").message("You have been requested to provide feedback.")
                .type(Notification.NotificationType.GENERAL)
                .referenceId(saved.getId().toString()).referenceType("FEEDBACK").build());

            return toResponse(saved);
        }).toList();
    }

    @Auditable(entity = "FeedbackRequest", action = AuditLog.AuditAction.UPDATE)
    public FeedbackDto.Response submitFeedback(UUID requestId, FeedbackDto.SubmitFeedbackRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        FeedbackRequest fr = requestRepository.findByIdAndCompanyId(requestId, companyId)
            .orElseThrow(() -> PlatformException.notFound("FeedbackRequest"));
        if (fr.getStatus() == FeedbackStatus.SUBMITTED)
            throw PlatformException.badRequest("Feedback already submitted");
        fr.setRating(req.getRating());
        fr.setStrengths(req.getStrengths());
        fr.setImprovements(req.getImprovements());
        fr.setComments(req.getComments());
        fr.setStatus(FeedbackStatus.SUBMITTED);
        return toResponse(requestRepository.save(fr));
    }

    @Transactional(readOnly = true)
    public FeedbackDto.SummaryResponse getSummary(UUID cycleId, UUID subjectId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        FeedbackCycle cycle = cycleRepository.findByIdAndCompanyId(cycleId, companyId)
            .orElseThrow(() -> PlatformException.notFound("FeedbackCycle"));
        List<FeedbackDto.Response> feedbacks = requestRepository
            .findByCycleIdAndSubjectIdAndCompanyId(cycleId, subjectId, companyId)
            .stream().map(this::toResponse).toList();

        FeedbackDto.SummaryResponse summary = new FeedbackDto.SummaryResponse();
        summary.setSubjectId(subjectId); summary.setCycleId(cycleId); summary.setCycleName(cycle.getName());
        summary.setAverageRating(requestRepository.avgRatingByCycleAndSubject(cycleId, subjectId));
        summary.setTotalReviewers(requestRepository.countByCycleIdAndSubjectIdAndCompanyId(cycleId, subjectId, companyId));
        summary.setSubmittedCount(requestRepository.countByCycleIdAndSubjectIdAndStatusAndCompanyId(cycleId, subjectId, FeedbackStatus.SUBMITTED, companyId));
        summary.setFeedbacks(feedbacks);
        return summary;
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto.Response> myPendingFeedbacks(UUID reviewerId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return requestRepository.findByReviewerIdAndCompanyIdAndIsActiveTrue(reviewerId, companyId)
            .stream().filter(f -> f.getStatus() == FeedbackStatus.PENDING).map(this::toResponse).toList();
    }

    private FeedbackDto.CycleResponse toCycleResponse(FeedbackCycle c) {
        FeedbackDto.CycleResponse r = new FeedbackDto.CycleResponse();
        r.setId(c.getId()); r.setName(c.getName()); r.setCycleYear(c.getCycleYear());
        r.setStartDate(c.getStartDate()); r.setEndDate(c.getEndDate());
        r.setStatus(c.getStatus()); r.setCreatedAt(c.getCreatedAt());
        return r;
    }

    private FeedbackDto.Response toResponse(FeedbackRequest f) {
        FeedbackDto.Response r = new FeedbackDto.Response();
        r.setId(f.getId()); r.setCycleId(f.getCycleId()); r.setSubjectId(f.getSubjectId());
        r.setReviewerId(f.getReviewerId()); r.setReviewerType(f.getReviewerType());
        r.setRating(f.getRating()); r.setStrengths(f.getStrengths());
        r.setImprovements(f.getImprovements()); r.setComments(f.getComments());
        r.setStatus(f.getStatus()); r.setCreatedAt(f.getCreatedAt());
        cycleRepository.findById(f.getCycleId()).ifPresent(c -> r.setCycleName(c.getName()));
        return r;
    }
}
