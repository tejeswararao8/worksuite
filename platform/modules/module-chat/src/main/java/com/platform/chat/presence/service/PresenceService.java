package com.platform.chat.presence.service;

import com.platform.chat.dto.ChatDto;
import com.platform.chat.presence.model.UserPresence;
import com.platform.chat.presence.model.UserPresence.PresenceStatus;
import com.platform.chat.presence.repository.UserPresenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PresenceService {

    private final UserPresenceRepository presenceRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public void setOnline(UUID userId) {
        save(userId, PresenceStatus.ONLINE);
        broadcast(userId, PresenceStatus.ONLINE);
    }

    public void setOffline(UUID userId) {
        presenceRepository.deleteById(userId);
        broadcast(userId, PresenceStatus.OFFLINE);
    }

    public void updateStatus(UUID userId, PresenceStatus status, String customStatus) {
        save(userId, status, customStatus);
        broadcast(userId, status, customStatus);
    }

    public void updateStatus(UUID userId, PresenceStatus status) {
        updateStatus(userId, status, null);
    }

    public PresenceStatus getStatus(UUID userId) {
        return presenceRepository.findById(userId)
            .map(UserPresence::getStatus)
            .orElse(PresenceStatus.OFFLINE);
    }

    public ChatDto.PresenceResponse getPresenceResponse(UUID userId) {
        return presenceRepository.findById(userId)
            .map(p -> ChatDto.PresenceResponse.builder()
                .userId(p.getUserId())
                .status(p.getStatus())
                .customStatus(p.getCustomStatus())
                .lastActiveAt(p.getLastActiveAt())
                .build())
            .orElse(ChatDto.PresenceResponse.builder()
                .userId(userId)
                .status(PresenceStatus.OFFLINE)
                .build());
    }

    private void save(UUID userId, PresenceStatus status, String customStatus) {
        UserPresence presence = UserPresence.builder()
            .userId(userId)
            .status(status)
            .customStatus(customStatus)
            .lastActiveAt(Instant.now())
            .ttl(status == PresenceStatus.ONLINE ? 60L : 300L)
            .build();
        presenceRepository.save(presence);
    }

    private void save(UUID userId, PresenceStatus status) {
        save(userId, status, null);
    }

    private void broadcast(UUID userId, PresenceStatus status, String customStatus) {
        ChatDto.PresenceResponse event = ChatDto.PresenceResponse.builder()
            .userId(userId)
            .status(status)
            .customStatus(customStatus)
            .lastActiveAt(Instant.now())
            .build();
        messagingTemplate.convertAndSend("/topic/presence." + userId, event);
    }

    private void broadcast(UUID userId, PresenceStatus status) {
        broadcast(userId, status, null);
    }
}
