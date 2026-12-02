package com.platform.chat.conversation.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Document(collection = "conversations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Conversation {

    @Id
    private String id;

    @Indexed
    private UUID companyId;

    private ConversationType type; // DIRECT, GROUP, CHANNEL

    private String name;           // null for DIRECT
    private String iconUrl;        // group/channel icon

    @Indexed
    private List<ConversationMember> members;

    private List<UUID> adminIds;   // group/channel admins

    private boolean isPrivate;     // for channels

    private String lastMessage;
    private Instant lastMessageAt;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    private boolean isActive = true;

    public enum ConversationType { DIRECT, GROUP, CHANNEL }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ConversationMember {
        private UUID userId;
        private String name;
        private String email;
        private Instant joinedAt;
        private boolean notificationsMuted;
    }
}
