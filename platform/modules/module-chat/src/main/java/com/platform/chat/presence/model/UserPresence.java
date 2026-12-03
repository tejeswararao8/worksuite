package com.platform.chat.presence.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.time.Instant;
import java.util.UUID;

@RedisHash("user_presence")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserPresence {

    @Id
    private UUID userId;

    private PresenceStatus status;

    private String customStatus;  // e.g. "In a meeting"

    private Instant lastActiveAt;

    @TimeToLive
    private Long ttl = 60L; // seconds — auto-expires to OFFLINE

    public enum PresenceStatus { ONLINE, AWAY, BUSY, OFFLINE }
}
