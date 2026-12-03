package com.platform.chat.saved.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Document(collection = "saved_messages")
@CompoundIndex(name = "user_msg", def = "{'userId': 1, 'messageId': 1}", unique = true)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SavedMessage {

    @Id
    private String id;

    private UUID userId;
    private String messageId;
    private String conversationId;

    // Snapshot so bookmarks survive message deletion
    private String content;
    private String senderName;
    private Instant originalCreatedAt;

    @CreatedDate
    private Instant savedAt;
}
