package com.platform.chat.dto;

import com.platform.chat.conversation.model.Conversation.ConversationType;
import com.platform.chat.message.model.Message.MessageStatus;
import com.platform.chat.message.model.Message.MessageType;
import com.platform.chat.presence.model.UserPresence.PresenceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ChatDto {

    // ── Conversation ──────────────────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ConversationResponse {
        private String id;
        private ConversationType type;
        private String name;
        private String iconUrl;
        private UUID otherUserId;       // for DIRECT only
        private int memberCount;
        private List<MemberInfo> members;
        private List<UUID> adminIds;
        private boolean isPrivate;
        private String lastMessage;
        private Instant lastMessageAt;
        private int unreadCount;
        private Instant createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CreateDirectRequest {
        @NotNull
        private UUID targetUserId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CreateGroupRequest {
        @NotBlank
        private String name;
        @NotNull
        private List<UUID> memberIds;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class UpdateGroupRequest {
        private String name;
        private String iconUrl;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class AddMembersRequest {
        @NotNull
        private List<UUID> memberIds;
    }

    // ── Message ───────────────────────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MessageResponse {
        private String id;
        private String conversationId;
        private UUID senderId;
        private String senderName;
        private MessageType type;
        private String content;
        private String replyToId;
        private String replyToContent;
        private String threadId;
        private int threadReplyCount;
        private FileInfo file;
        private List<ReactionInfo> reactions;
        private List<ReadReceiptInfo> readBy;
        private MessageStatus status;
        private Instant editedAt;
        private boolean deletedForEveryone;
        private boolean pinned;
        private Instant scheduledAt;
        private Instant createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class SendMessageRequest {
        @NotNull
        private MessageType type;
        private String content;
        private String replyTo;
        private String fileId;
        private String threadId;
        private Instant scheduledAt;  // null = send immediately
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class EditMessageRequest {
        @NotBlank
        private String content;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class DeleteMessageRequest {
        private boolean deleteForEveryone;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class ReactRequest {
        @NotBlank
        private String emoji;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class PinRequest {
        private boolean pin;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class ForwardRequest {
        @NotNull
        private List<String> targetConversationIds;
    }

    // ── Channel ───────────────────────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CreateChannelRequest {
        @NotBlank
        private String name;
        private boolean isPrivate;
        private List<UUID> memberIds;
    }

    // ── Presence ──────────────────────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class UpdatePresenceRequest {
        @NotNull
        private PresenceStatus status;
        private String customStatus;  // e.g. "In a meeting", "On vacation"
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PresenceResponse {
        private UUID userId;
        private PresenceStatus status;
        private String customStatus;
        private Instant lastActiveAt;
    }

    // ── WebSocket events ──────────────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TypingEvent {
        private String conversationId;
        private UUID userId;
        private String userName;
        private boolean typing;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReadReceiptEvent {
        private String conversationId;
        private UUID userId;
        private Instant readAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MentionEvent {
        private String conversationId;
        private String messageId;
        private UUID mentionedBy;
        private String mentionedByName;
        private String content;
    }

    // ── Saved Messages (Bookmarks) ────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SavedMessageResponse {
        private String id;
        private String messageId;
        private String conversationId;
        private String content;
        private String senderName;
        private Instant savedAt;
        private Instant originalCreatedAt;
    }

    // ── Shared inner types ────────────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MemberInfo {
        private UUID userId;
        private String name;
        private String email;
        private PresenceStatus status;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReactionInfo {
        private String emoji;
        private UUID userId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReadReceiptInfo {
        private UUID userId;
        private Instant readAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class FileInfo {
        private String fileId;
        private String name;
        private String url;
        private String contentType;
        private long sizeBytes;
    }
}
