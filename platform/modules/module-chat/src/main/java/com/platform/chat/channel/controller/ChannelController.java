package com.platform.chat.channel.controller;

import com.platform.api.ApiResponse;
import com.platform.chat.conversation.service.ConversationService;
import com.platform.chat.dto.ChatDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/chat/channels")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Chat - Channels")
public class ChannelController {

    private final ConversationService conversationService;

    @PostMapping
    @Operation(summary = "Create a channel")
    public ResponseEntity<ApiResponse<ChatDto.ConversationResponse>> createChannel(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.CreateChannelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Channel created",
            conversationService.createChannel(UUID.fromString(jwt.getSubject()), request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a channel")
    public ResponseEntity<ApiResponse<ChatDto.ConversationResponse>> updateChannel(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChatDto.UpdateGroupRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Channel updated",
            conversationService.updateGroup(id, UUID.fromString(jwt.getSubject()), request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (deactivate) a channel")
    public ResponseEntity<ApiResponse<Void>> deleteChannel(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt) {
        conversationService.leaveGroup(id, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok(ApiResponse.success("Channel deleted", null));
    }
}
