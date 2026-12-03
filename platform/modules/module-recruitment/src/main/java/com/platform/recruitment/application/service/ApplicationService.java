package com.platform.recruitment.application.service;

import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.notification.Notification;
import com.platform.recruitment.application.dto.ApplicationDto;
import com.platform.recruitment.application.entity.Application;
import com.platform.recruitment.application.entity.Application.ApplicationStage;
import com.platform.recruitment.application.repository.ApplicationRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationService {

    private final ApplicationRepository repository;
    private final NotificationService notificationService;

    @Auditable(entity = "Application", action = AuditLog.AuditAction.CREATE)
    public ApplicationDto.Response apply(ApplicationDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        if (repository.existsByCandidateEmailAndJobPostingIdAndCompanyId(req.getCandidateEmail(), req.getJobPostingId(), companyId))
            throw PlatformException.conflict("Candidate already applied for this job");
        Application app = Application.builder()
            .jobPostingId(req.getJobPostingId()).candidateName(req.getCandidateName())
            .candidateEmail(req.getCandidateEmail()).candidatePhone(req.getCandidatePhone())
            .resumeUrl(req.getResumeUrl()).coverLetter(req.getCoverLetter())
            .experienceYears(req.getExperienceYears()).currentCompany(req.getCurrentCompany())
            .currentCtc(req.getCurrentCtc()).expectedCtc(req.getExpectedCtc())
            .noticePeriodDays(req.getNoticePeriodDays()).source(req.getSource())
            .stage(ApplicationStage.APPLIED).appliedDate(LocalDate.now())
            .build();
        app.setCompanyId(companyId);
        return toResponse(repository.save(app));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ApplicationDto.Response> listByJob(UUID jobPostingId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(repository.findByJobPostingIdAndCompanyIdAndIsActiveTrue(jobPostingId, companyId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public ApplicationDto.Response findById(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return repository.findByIdAndCompanyId(id, companyId)
            .map(this::toResponse)
            .orElseThrow(() -> PlatformException.notFound("Application"));
    }

    @Auditable(entity = "Application", action = AuditLog.AuditAction.UPDATE)
    public ApplicationDto.Response moveStage(UUID id, ApplicationDto.StageUpdateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Application app = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Application"));
        app.setStage(req.getStage());
        if (req.getStage() == ApplicationStage.HIRED) app.setStatus(Application.ApplicationStatus.HIRED);
        if (req.getStage() == ApplicationStage.REJECTED) app.setStatus(Application.ApplicationStatus.REJECTED);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).title("Application Stage Updated")
            .message(app.getCandidateName() + " moved to " + req.getStage())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("APPLICATION").build());
        return toResponse(repository.save(app));
    }

    private ApplicationDto.Response toResponse(Application a) {
        ApplicationDto.Response r = new ApplicationDto.Response();
        r.setId(a.getId()); r.setJobPostingId(a.getJobPostingId());
        r.setCandidateName(a.getCandidateName()); r.setCandidateEmail(a.getCandidateEmail());
        r.setCandidatePhone(a.getCandidatePhone()); r.setResumeUrl(a.getResumeUrl());
        r.setExperienceYears(a.getExperienceYears()); r.setCurrentCompany(a.getCurrentCompany());
        r.setCurrentCtc(a.getCurrentCtc()); r.setExpectedCtc(a.getExpectedCtc());
        r.setNoticePeriodDays(a.getNoticePeriodDays()); r.setStage(a.getStage());
        r.setStatus(a.getStatus()); r.setAppliedDate(a.getAppliedDate());
        r.setSource(a.getSource()); r.setCreatedAt(a.getCreatedAt());
        return r;
    }
}
