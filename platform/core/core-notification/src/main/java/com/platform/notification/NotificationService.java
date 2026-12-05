package com.platform.notification;

import com.platform.api.PlatformException;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    @Async
    public void send(NotificationRequest request) {
        // Save in-app notification
        Notification notification = Notification.builder()
            .recipientId(request.getRecipientId())
            .title(request.getTitle())
            .message(request.getMessage())
            .type(request.getType())
            .channel(Notification.NotificationChannel.IN_APP)
            .referenceId(request.getReferenceId())
            .referenceType(request.getReferenceType())
            .isRead(false)
            .build();
        notification.setCompanyId(request.getCompanyId());
        notificationRepository.save(notification);

        // Send email if requested
        if (request.isSendEmail() && request.getRecipientEmail() != null) {
            sendEmail(request.getRecipientEmail(), request.getTitle(), request.getMessage());
        }
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Email send failed to {}: {}", to, e.getMessage());
        }
    }

    public Page<Notification> getForRecipients(Collection<UUID> recipients, boolean unreadOnly, Pageable pageable) {
        return notificationRepository.findVisible(recipients, companyId(), unreadOnly, pageable);
    }

    public long countUnread(Collection<UUID> recipients) {
        return notificationRepository.countVisibleUnread(recipients, companyId());
    }

    /** 404 when the notification does not exist or belongs to someone else (no existence leak). */
    @Transactional
    public Notification markRead(UUID notificationId, Collection<UUID> recipients) {
        Notification n = notificationRepository.findVisibleById(notificationId, recipients, companyId())
                .orElseThrow(() -> PlatformException.notFound("Notification"));
        if (!Boolean.TRUE.equals(n.getIsRead())) {
            n.setIsRead(true);
            n = notificationRepository.save(n);
        }
        return n;
    }

    @Transactional
    public int markAllRead(Collection<UUID> recipients) {
        return notificationRepository.markAllReadFor(recipients, companyId());
    }

    /** Soft delete: hides the notification from the recipient; the row is kept. */
    @Transactional
    public void delete(UUID notificationId, Collection<UUID> recipients) {
        Notification n = notificationRepository.findVisibleById(notificationId, recipients, companyId())
                .orElseThrow(() -> PlatformException.notFound("Notification"));
        n.setIsActive(false);
        notificationRepository.save(n);
    }

    private static UUID companyId() {
        return UUID.fromString(TenantContext.getTenantId());
    }
}
