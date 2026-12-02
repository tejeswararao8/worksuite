package com.platform.chat.websocket;

import com.platform.chat.dto.ChatDto;
import com.platform.chat.presence.service.PresenceService;
import com.platform.chat.presence.model.UserPresence.PresenceStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.UUID;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final PresenceService presenceService;

    /**
     * Client sends: /app/chat.typing
     * Broadcasts to: /topic/typing.{conversationId}
     */
    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload ChatDto.TypingEvent event) {
        messagingTemplate.convertAndSend(
            "/topic/typing." + event.getConversationId(), event);
    }

    /**
     * Client sends: /app/chat.presence
     * Updates Redis and broadcasts to subscribers.
     */
    @MessageMapping("/chat.presence")
    public void handlePresence(@Payload ChatDto.UpdatePresenceRequest request,
                               StompHeaderAccessor accessor) {
        String userId = (String) accessor.getSessionAttributes().get("userId");
        if (userId != null) {
            presenceService.updateStatus(UUID.fromString(userId), request.getStatus());
        }
    }

    // ── Session lifecycle ─────────────────────────────────────────────────────

    @EventListener
    public void handleConnect(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String userId = (String) accessor.getSessionAttributes().get("userId");
        if (userId != null) {
            presenceService.setOnline(UUID.fromString(userId));
            log.debug("WebSocket connected: userId={}", userId);
        }
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String userId = (String) accessor.getSessionAttributes().get("userId");
        if (userId != null) {
            presenceService.setOffline(UUID.fromString(userId));
            log.debug("WebSocket disconnected: userId={}", userId);
        }
    }
}
