package com.platform.chat.saved.service;

import com.platform.chat.dto.ChatDto;
import com.platform.chat.message.repository.MessageRepository;
import com.platform.chat.saved.model.SavedMessage;
import com.platform.chat.saved.repository.SavedMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavedMessageService {

    private final SavedMessageRepository savedMessageRepository;
    private final MessageRepository messageRepository;

    public ChatDto.SavedMessageResponse save(UUID userId, String messageId) {
        if (savedMessageRepository.existsByUserIdAndMessageId(userId, messageId)) {
            return savedMessageRepository.findByUserIdAndMessageId(userId, messageId)
                .map(this::toResponse).orElseThrow();
        }
        return messageRepository.findById(messageId).map(msg -> {
            SavedMessage saved = SavedMessage.builder()
                .userId(userId)
                .messageId(messageId)
                .conversationId(msg.getConversationId())
                .content(msg.getContent())
                .senderName(msg.getSenderName())
                .originalCreatedAt(msg.getCreatedAt())
                .build();
            return toResponse(savedMessageRepository.save(saved));
        }).orElseThrow(() -> new IllegalArgumentException("Message not found: " + messageId));
    }

    public void unsave(UUID userId, String messageId) {
        savedMessageRepository.deleteByUserIdAndMessageId(userId, messageId);
    }

    public List<ChatDto.SavedMessageResponse> getMySaved(UUID userId) {
        return savedMessageRepository.findByUserIdOrderBySavedAtDesc(userId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public boolean isSaved(UUID userId, String messageId) {
        return savedMessageRepository.existsByUserIdAndMessageId(userId, messageId);
    }

    private ChatDto.SavedMessageResponse toResponse(SavedMessage s) {
        return ChatDto.SavedMessageResponse.builder()
            .id(s.getId())
            .messageId(s.getMessageId())
            .conversationId(s.getConversationId())
            .content(s.getContent())
            .senderName(s.getSenderName())
            .savedAt(s.getSavedAt())
            .originalCreatedAt(s.getOriginalCreatedAt())
            .build();
    }
}
