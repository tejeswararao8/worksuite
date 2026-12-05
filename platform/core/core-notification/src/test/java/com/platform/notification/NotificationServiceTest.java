package com.platform.notification;

import com.platform.api.PlatformException;
import com.platform.tenancy.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    static final UUID COMPANY = UUID.fromString("00000000-0000-0000-0000-000000000001");

    NotificationRepository repo = mock(NotificationRepository.class);
    NotificationService service = new NotificationService(repo, mock(JavaMailSender.class));

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(COMPANY.toString());
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void markRead_someoneElsesNotification_is404_andNothingSaved() {
        UUID id = UUID.randomUUID();
        Set<UUID> me = Set.of(UUID.randomUUID());
        when(repo.findVisibleById(id, me, COMPANY)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.markRead(id, me))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(repo, never()).save(any());
    }

    @Test
    void markRead_own_setsRead() {
        UUID id = UUID.randomUUID();
        Set<UUID> me = Set.of(UUID.randomUUID());
        Notification n = Notification.builder().isRead(false).title("t").message("m").build();
        when(repo.findVisibleById(id, me, COMPANY)).thenReturn(Optional.of(n));
        when(repo.save(n)).thenReturn(n);
        assertThat(service.markRead(id, me).getIsRead()).isTrue();
    }

    @Test
    void delete_isSoft() {
        UUID id = UUID.randomUUID();
        Set<UUID> me = Set.of(UUID.randomUUID());
        Notification n = Notification.builder().isRead(true).title("t").message("m").build();
        when(repo.findVisibleById(id, me, COMPANY)).thenReturn(Optional.of(n));
        service.delete(id, me);
        assertThat(n.getIsActive()).isFalse();
        verify(repo, never()).delete(any());
    }

    @Test
    void queriesAreTenantScoped() {
        Set<UUID> me = Set.of(UUID.randomUUID());
        service.countUnread(me);
        verify(repo).countVisibleUnread(me, COMPANY);
    }
}
