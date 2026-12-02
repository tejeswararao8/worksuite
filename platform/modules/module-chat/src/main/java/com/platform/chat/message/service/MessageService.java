package com.platform.chat.message.service;

import com.platform.chat.conversation.service.ConversationService;
import com.platform.chat.dto.ChatDto;
import com.platform.chat.message.model.Message;
import com.platform.chat.message.model.Message.*;
import com.platform.chat.message.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationService conversationService;
    private final SimpMessagingTemplate messagingTemplate;

    public Page<ChatDto.MessageResponse> getMessages(String conversationId, int page, int size) {
        return messageRepository
            .findByConversationIdAndDeletedForEveryoneFalseOrderByCreatedAtAsc(
                conversationId, PageRequest.of(page, size, Sort.by("createdAt").ascending()))
            .map(this::toResponse);
    }

    public ChatDto.MessageResponse send(String conversationId, UUID senderId, String senderName,
                                         UUID companyId, ChatDto.SendMessageRequest request) {
        // Validate membership
        conversationService.getById(conversationId);

        // Build reply snapshot
        String replyContent = null;
        if (request.getReplyTo() != null) {
            replyContent = messageRepository.findById(request.getReplyTo())
                .map(Message::getContent).orElse(null);
        }

        Message message = Message.builder()
            .conversationId(conversationId)
            .companyId(companyId)
            .senderId(senderId)
            .senderName(senderName)
            .type(request.getType())
            .content(request.getContent())
            .replyToId(request.getReplyTo())
            .replyToContent(replyContent)
            .threadId(request.getThreadId())
            .status(MessageStatus.SENT)
            .build();

        Message saved = messageRepository.save(message);

        // Update conversation last message
        conversationService.updateLastMessage(conversationId,
            request.getType() == MessageType.TEXT ? request.getContent() : "📎 File");

        ChatDto.MessageResponse response = toResponse(saved);

        // Push to all conversation members via WebSocket
        messagingTemplate.convertAndSend("/topic/conversation." + conversationId, response);

        return response;
    }

    public ChatDto.MessageResponse edit(String messageId, UUID userId, ChatDto.EditMessageRequest request) {
        Message message = getAndValidateOwner(messageId, userId);
        message.setContent(request.getContent());
        message.setEditedAt(Instant.now());
        Message saved = messageRepository.save(message);
        ChatDto.MessageResponse response = toResponse(saved);
        messagingTemplate.convertAndSend("/topic/conversation." + message.getConversationId(), response);
        return response;
    }

    public void delete(String messageId, UUID userId, boolean deleteForEveryone) {
        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new IllegalArgumentException("Message not found"));

        if (deleteForEveryone) {
            if (!message.getSenderId().equals(userId)) {
                throw new IllegalStateException("Only sender can delete for everyone");
            }
            message.setDeletedForEveryone(true);
            message.setContent(null);
        } else {
            List<UUID> deletedFor = new ArrayList<>(message.getDeletedFor());
            deletedFor.add(userId);
            message.setDeletedFor(deletedFor);
        }

        messageRepository.save(message);
        messagingTemplate.convertAndSend("/topic/conversation." + message.getConversationId(),
            toResponse(message));
    }

    public ChatDto.MessageResponse react(String messageId, UUID userId, String emoji) {
        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new IllegalArgumentException("Message not found"));

        List<Reaction> reactions = new ArrayList<>(message.getReactions());
        // Toggle: remove if already reacted with same emoji, else add
        boolean removed = reactions.removeIf(r -> r.getUserId().equals(userId) && r.getEmoji().equals(emoji));
        if (!removed) {
            reactions.add(Reaction.builder().emoji(emoji).userId(userId).reactedAt(Instant.now()).build());
        }
        message.setReactions(reactions);
        Message saved = messageRepository.save(message);
        ChatDto.MessageResponse response = toResponse(saved);
        messagingTemplate.convertAndSend("/topic/conversation." + message.getConversationId(), response);
        return response;
    }

    public ChatDto.MessageResponse pin(String messageId, UUID userId, boolean pin) {
        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        message.setPinned(pin);
        Message saved = messageRepository.save(message);
        return toResponse(saved);
    }

    public List<ChatDto.MessageResponse> getPinned(String conversationId) {
        return messageRepository.findByConversationIdAndPinnedTrue(conversationId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void markRead(String conversationId, UUID userId) {
        // Mark all unread messages in this conversation as read by this user
        messageRepository
            .findByConversationIdAndDeletedForEveryoneFalseOrderByCreatedAtAsc(
                conversationId, PageRequest.of(0, 200))
            .forEach(msg -> {
                boolean alreadyRead = msg.getReadBy().stream()
                    .anyMatch(r -> r.getUserId().equals(userId));
                if (!alreadyRead && !msg.getSenderId().equals(userId)) {
                    List<ReadReceipt> readBy = new ArrayList<>(msg.getReadBy());
                    readBy.add(ReadReceipt.builder().userId(userId).readAt(Instant.now()).build());
                    msg.setReadBy(readBy);
                    msg.setStatus(MessageStatus.READ);
                    messageRepository.save(msg);
                }
            });

        // Notify sender of read receipt via WebSocket
        ChatDto.ReadReceiptEvent event = ChatDto.ReadReceiptEvent.builder()
            .conversationId(conversationId)
            .userId(userId)
            .readAt(Instant.now())
            .build();
        messagingTemplate.convertAndSend("/topic/read." + conversationId, event);
    }

    public Page<ChatDto.MessageResponse> search(String conversationId, String query,
                                                  Instant from, Instant to, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (from != null && to != null) {
            return messageRepository.searchByContentAndDateRange(conversationId, query, from, to, pageable)
                .map(this::toResponse);
        }
        return messageRepository.searchByContent(conversationId, query, pageable).map(this::toResponse);
    }

    public void forward(String messageId, UUID senderId, String senderName,
                        UUID companyId, List<String> targetConversationIds) {
        Message original = messageRepository.findById(messageId)
            .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        targetConversationIds.forEach(convId ->
            send(convId, senderId, senderName, companyId,
                new ChatDto.SendMessageRequest(original.getType(), original.getContent(), null, null, null)));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Message getAndValidateOwner(String messageId, UUID userId) {
        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        if (!message.getSenderId().equals(userId)) {
            throw new IllegalStateException("Not the message owner");
        }
        return message;
    }

    public ChatDto.MessageResponse toResponse(Message m) {
        return ChatDto.MessageResponse.builder()
            .id(m.getId())
            .conversationId(m.getConversationId())
            .senderId(m.getSenderId())
            .senderName(m.getSenderName())
            .type(m.getType())
            .content(m.isDeletedForEveryone() ? null : m.getContent())
            .replyToId(m.getReplyToId())
            .replyToContent(m.getReplyToContent())
            .threadId(m.getThreadId())
            .threadReplyCount(m.getThreadReplyCount())
            .file(m.getFile() != null ? ChatDto.FileInfo.builder()
                .fileId(m.getFile().getFileId())
                .name(m.getFile().getName())
                .url(m.getFile().getUrl())
                .contentType(m.getFile().getContentType())
                .sizeBytes(m.getFile().getSizeBytes())
                .build() : null)
            .reactions(m.getReactions().stream()
                .map(r -> ChatDto.ReactionInfo.builder().emoji(r.getEmoji()).userId(r.getUserId()).build())
                .collect(Collectors.toList()))
            .readBy(m.getReadBy().stream()
                .map(r -> ChatDto.ReadReceiptInfo.builder().userId(r.getUserId()).readAt(r.getReadAt()).build())
                .collect(Collectors.toList()))
            .status(m.getStatus())
            .editedAt(m.getEditedAt())
            .deletedForEveryone(m.isDeletedForEveryone())
            .pinned(m.isPinned())
            .createdAt(m.getCreatedAt())
            .build();
    }
}
