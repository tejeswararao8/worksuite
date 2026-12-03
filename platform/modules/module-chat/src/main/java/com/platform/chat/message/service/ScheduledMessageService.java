package com.platform.chat.message.service;

import com.platform.chat.conversation.service.ConversationService;
import com.platform.chat.dto.ChatDto;
import com.platform.chat.message.model.Message;
import com.platform.chat.message.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledMessageService {

    private final MessageRepository messageRepository;
    private final MessageService messageService;
    private final ConversationService conversationService;
    private final SimpMessagingTemplate messagingTemplate;

    // Runs every 30 seconds — dispatches any scheduled messages that are due
    @Scheduled(fixedDelay = 30_000)
    public void dispatchDueMessages() {
        List<Message> due = messageRepository.findDueScheduledMessages(Instant.now());
        if (due.isEmpty()) return;

        for (Message msg : due) {
            try {
                // Clear scheduledAt so it won't be picked up again
                msg.setScheduledAt(null);
                messageRepository.save(msg);

                ChatDto.MessageResponse response = messageService.toResponse(msg);

                // Push to conversation topic and non-muted members
                conversationService.getNonMutedMemberIds(msg.getConversationId()).forEach(memberId ->
                    messagingTemplate.convertAndSendToUser(
                        memberId.toString(), "/queue/messages", response));
                messagingTemplate.convertAndSend(
                    "/topic/conversation." + msg.getConversationId(), response);

                conversationService.updateLastMessage(msg.getConversationId(),
                    msg.getType() == Message.MessageType.TEXT ? msg.getContent() : "📎 File");

                log.debug("Dispatched scheduled message {} in conversation {}", msg.getId(), msg.getConversationId());
            } catch (Exception e) {
                log.error("Failed to dispatch scheduled message {}: {}", msg.getId(), e.getMessage());
            }
        }
    }
}
