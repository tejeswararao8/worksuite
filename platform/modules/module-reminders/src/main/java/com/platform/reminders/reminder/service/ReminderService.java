package com.platform.reminders.reminder.service;

import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.reminders.reminder.dto.ReminderDto;
import com.platform.reminders.reminder.entity.Reminder;
import com.platform.reminders.reminder.repository.ReminderRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReminderService {

    private final ReminderRepository repository;
    private final NotificationService notificationService;

    public ReminderDto.Response create(ReminderDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Reminder reminder = Reminder.builder()
            .ownerId(req.getOwnerId()).title(req.getTitle())
            .description(req.getDescription()).remindAt(req.getRemindAt())
            .repeatType(req.getRepeatType() != null ? req.getRepeatType() : Reminder.RepeatType.NONE)
            .referenceType(req.getReferenceType()).referenceId(req.getReferenceId())
            .isSent(false).build();
        reminder.setCompanyId(companyId);
        return toResponse(repository.save(reminder));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ReminderDto.Response> listMine(UUID ownerId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(repository.findByOwnerIdAndCompanyIdAndIsActiveTrue(ownerId, companyId, pageable).map(this::toResponse));
    }

    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Reminder reminder = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Reminder"));
        reminder.setIsActive(false);
        repository.save(reminder);
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void processDueReminders() {
        List<Reminder> due = repository.findByIsSentFalseAndRemindAtBeforeAndIsActiveTrue(LocalDateTime.now());
        for (Reminder r : due) {
            notificationService.send(NotificationRequest.builder()
                .companyId(r.getCompanyId()).recipientId(r.getOwnerId())
                .title("Reminder: " + r.getTitle()).message(r.getDescription())
                .type(Notification.NotificationType.GENERAL)
                .referenceId(r.getId().toString()).referenceType("REMINDER").build());
            r.setIsSent(true);
            repository.save(r);
        }
        if (!due.isEmpty()) log.info("Processed {} reminders", due.size());
    }

    private ReminderDto.Response toResponse(Reminder r) {
        ReminderDto.Response res = new ReminderDto.Response();
        res.setId(r.getId()); res.setOwnerId(r.getOwnerId()); res.setTitle(r.getTitle());
        res.setDescription(r.getDescription()); res.setRemindAt(r.getRemindAt());
        res.setRepeatType(r.getRepeatType()); res.setReferenceType(r.getReferenceType());
        res.setReferenceId(r.getReferenceId()); res.setIsSent(r.getIsSent());
        res.setCreatedAt(r.getCreatedAt());
        return res;
    }
}
