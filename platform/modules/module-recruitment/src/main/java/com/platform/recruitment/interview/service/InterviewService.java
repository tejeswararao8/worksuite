package com.platform.recruitment.interview.service;

import com.platform.api.PlatformException;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.recruitment.interview.dto.InterviewDto;
import com.platform.recruitment.interview.entity.Interview;
import com.platform.recruitment.interview.entity.Interview.InterviewStatus;
import com.platform.recruitment.interview.repository.InterviewRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class InterviewService {

    private final InterviewRepository repository;
    private final NotificationService notificationService;

    @Auditable(entity = "Interview", action = AuditLog.AuditAction.CREATE)
    public InterviewDto.Response schedule(InterviewDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Interview interview = Interview.builder()
            .applicationId(req.getApplicationId()).interviewerId(req.getInterviewerId())
            .scheduledAt(req.getScheduledAt()).durationMinutes(req.getDurationMinutes())
            .mode(req.getMode()).meetingLink(req.getMeetingLink())
            .location(req.getLocation()).round(req.getRound())
            .status(InterviewStatus.SCHEDULED).build();
        interview.setCompanyId(companyId);
        Interview saved = repository.save(interview);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(req.getInterviewerId())
            .title("Interview Scheduled").message("You have an interview scheduled for " + req.getScheduledAt())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(saved.getId().toString()).referenceType("INTERVIEW").build());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InterviewDto.Response> listByApplication(UUID applicationId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByApplicationIdAndCompanyId(applicationId, companyId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Auditable(entity = "Interview", action = AuditLog.AuditAction.UPDATE)
    public InterviewDto.Response submitFeedback(UUID id, InterviewDto.FeedbackRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Interview interview = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Interview"));
        interview.setFeedback(req.getFeedback());
        interview.setRating(req.getRating());
        interview.setRecommendation(req.getRecommendation());
        interview.setStatus(InterviewStatus.COMPLETED);
        return toResponse(repository.save(interview));
    }

    @Auditable(entity = "Interview", action = AuditLog.AuditAction.UPDATE)
    public InterviewDto.Response cancel(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Interview interview = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Interview"));
        interview.setStatus(InterviewStatus.CANCELLED);
        return toResponse(repository.save(interview));
    }

    private InterviewDto.Response toResponse(Interview i) {
        InterviewDto.Response r = new InterviewDto.Response();
        r.setId(i.getId()); r.setApplicationId(i.getApplicationId());
        r.setInterviewerId(i.getInterviewerId()); r.setScheduledAt(i.getScheduledAt());
        r.setDurationMinutes(i.getDurationMinutes()); r.setMode(i.getMode());
        r.setMeetingLink(i.getMeetingLink()); r.setLocation(i.getLocation());
        r.setRound(i.getRound()); r.setStatus(i.getStatus());
        r.setFeedback(i.getFeedback()); r.setRating(i.getRating());
        r.setRecommendation(i.getRecommendation()); r.setCreatedAt(i.getCreatedAt());
        return r;
    }
}
