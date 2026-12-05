package com.platform.notification;

import com.platform.api.ApiResponse;
import com.platform.api.PagedResponse;
import com.platform.security.EmployeeIdentityService;
import com.platform.security.user.UserPrincipal;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * In-app notifications for the signed-in user. Every query is restricted to the caller's tenant and
 * to notifications addressed to the caller (by Keycloak user id or by linked employee id).
 */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;
    private final EmployeeIdentityService identity;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<NotificationView>>> list(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = service.getForRecipients(recipients(), unreadOnly,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100)));
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(result.map(NotificationView::of))));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> unreadCount() {
        return ResponseEntity.ok(ApiResponse.success(Map.of("count", service.countUnread(recipients()))));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationView>> markRead(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Marked as read", NotificationView.of(service.markRead(id, recipients()))));
    }

    @PostMapping("/read-all")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllRead() {
        return ResponseEntity.ok(ApiResponse.success("All marked as read", Map.of("updated", service.markAllRead(recipients()))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id, recipients());
        return ResponseEntity.noContent().build();
    }

    private Set<UUID> recipients() {
        UUID sub = UserPrincipal.currentUserId();
        if (sub == null) throw new AuthenticationCredentialsNotFoundException("No authenticated user");
        Set<UUID> ids = new LinkedHashSet<>();
        ids.add(sub);
        identity.findCurrentEmployeeId().ifPresent(ids::add);
        return ids;
    }

    @Getter
    @Builder
    public static class NotificationView {
        private UUID id;
        private String title;
        private String message;
        private Notification.NotificationType type;
        private boolean read;
        private String referenceId;
        private String referenceType;
        private LocalDateTime createdAt;

        static NotificationView of(Notification n) {
            return NotificationView.builder()
                    .id(n.getId()).title(n.getTitle()).message(n.getMessage()).type(n.getType())
                    .read(Boolean.TRUE.equals(n.getIsRead()))
                    .referenceId(n.getReferenceId()).referenceType(n.getReferenceType())
                    .createdAt(n.getCreatedAt())
                    .build();
        }
    }
}
