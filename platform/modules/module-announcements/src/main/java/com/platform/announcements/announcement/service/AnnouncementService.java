package com.platform.announcements.announcement.service;

import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.announcements.announcement.dto.AnnouncementDto;
import com.platform.announcements.announcement.entity.Announcement;
import com.platform.announcements.announcement.repository.AnnouncementRepository;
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
public class AnnouncementService {

    private final AnnouncementRepository repository;
    private final NotificationService notificationService;

    @Auditable(entity = "Announcement", action = AuditLog.AuditAction.CREATE)
    public AnnouncementDto.Response create(AnnouncementDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Announcement announcement = Announcement.builder()
            .title(req.getTitle()).content(req.getContent())
            .authorId(req.getAuthorId()).audience(req.getAudience())
            .departmentId(req.getDepartmentId()).branchId(req.getBranchId())
            .publishDate(req.getPublishDate()).expiryDate(req.getExpiryDate())
            .isPinned(req.getIsPinned()).priority(req.getPriority())
            .build();
        announcement.setCompanyId(companyId);
        Announcement saved = repository.save(announcement);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).title("New Announcement: " + req.getTitle())
            .message(req.getContent()).type(Notification.NotificationType.GENERAL)
            .referenceId(saved.getId().toString()).referenceType("ANNOUNCEMENT").build());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AnnouncementDto.Response> listActive(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(repository.findActiveAnnouncements(companyId, LocalDate.now(), pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public AnnouncementDto.Response findById(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return repository.findByIdAndCompanyId(id, companyId)
            .map(this::toResponse)
            .orElseThrow(() -> PlatformException.notFound("Announcement"));
    }

    @Auditable(entity = "Announcement", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Announcement a = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Announcement"));
        a.setIsActive(false);
        repository.save(a);
    }

    private AnnouncementDto.Response toResponse(Announcement a) {
        AnnouncementDto.Response r = new AnnouncementDto.Response();
        r.setId(a.getId()); r.setTitle(a.getTitle()); r.setContent(a.getContent());
        r.setAuthorId(a.getAuthorId()); r.setAudience(a.getAudience());
        r.setDepartmentId(a.getDepartmentId()); r.setBranchId(a.getBranchId());
        r.setPublishDate(a.getPublishDate()); r.setExpiryDate(a.getExpiryDate());
        r.setIsPinned(a.getIsPinned()); r.setPriority(a.getPriority());
        r.setCreatedAt(a.getCreatedAt());
        return r;
    }
}
