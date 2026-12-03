package com.platform.chat.message.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Document(collection = "messages")
@CompoundIndexes({
    @CompoundIndex(name = "conv_created", def = "{'conversationId': 1, 'createdAt': -1}"),
    @CompoundIndex(name = "conv_pinned",  def = "{'conversationId': 1, 'pinned': 1}")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Message {

    @Id
    private String id;

    @Indexed
    private String conversationId;

    private UUID companyId;
    private UUID senderId;
    private String senderName;

    private MessageType type; // TEXT, FILE, IMAGE

    private String content;

    // Reply
    private String replyToId;
    private String replyToContent;   // snapshot for display

    // Thread
    private String threadId;         // parent message id if this is a thread reply
    private int threadReplyCount;

    // File attachment
    private FileAttachment file;

    // Reactions: { emoji -> [userId, ...] }
    @Builder.Default
    private List<Reaction> reactions = new ArrayList<>();

    // Read receipts
    @Builder.Default
    private List<ReadReceipt> readBy = new ArrayList<>();

    private MessageStatus status; // SENT, DELIVERED, READ

    // Edit
    private Instant editedAt;

    // Delete
    @Builder.Default
    private List<UUID> deletedFor = new ArrayList<>();  // delete for me
    private boolean deletedForEveryone;

    private boolean pinned;

    private Instant scheduledAt;   // null = send immediately

    @CreatedDate
    private Instant createdAt;

    public enum MessageType   { TEXT, FILE, IMAGE }
    public enum MessageStatus { SENDING, SENT, DELIVERED, READ }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Reaction {
        private String emoji;
        private UUID userId;
        private Instant reactedAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReadReceipt {
        private UUID userId;
        private Instant readAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class FileAttachment {
        private String fileId;
        private String name;
        private String url;
        private String contentType;
        private long sizeBytes;
    }
}
