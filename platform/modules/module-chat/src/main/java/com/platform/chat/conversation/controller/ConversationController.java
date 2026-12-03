package com.platform.chat.conversation.controller;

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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/chat/conversations")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Chat - Conversations")
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    @Operation(summary = "Get my conversations")
    public ResponseEntity<ApiResponse<List<ChatDto.ConversationResponse>>> getMyConversations(
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
            conversationService.getMyConversations(UUID.fromString(jwt.getSubject()))));
    }

    @PostMapping("/direct")
    @Operation(summary = "Start a direct message conversation")
    public ResponseEntity<ApiResponse<ChatDto.ConversationResponse>> createDirect(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.CreateDirectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Conversation created",
            conversationService.createDirect(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("email"),
                request.getTargetUserId())));
    }

    @PostMapping("/group")
    @Operation(summary = "Create a group conversation")
    public ResponseEntity<ApiResponse<ChatDto.ConversationResponse>> createGroup(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.CreateGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Group created",
            conversationService.createGroup(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("email"),
                request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update group name or icon")
    public ResponseEntity<ApiResponse<ChatDto.ConversationResponse>> updateGroup(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChatDto.UpdateGroupRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Group updated",
            conversationService.updateGroup(id, UUID.fromString(jwt.getSubject()), request)));
    }

    @PostMapping("/{id}/members")
    @Operation(summary = "Add members to group")
    public ResponseEntity<ApiResponse<Void>> addMembers(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.AddMembersRequest request) {
        conversationService.addMembers(id, UUID.fromString(jwt.getSubject()), request.getMemberIds());
        return ResponseEntity.ok(ApiResponse.success("Members added", null));
    }

    @DeleteMapping("/{id}/members/{userId}")
    @Operation(summary = "Remove a member from group")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable String id,
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt jwt) {
        conversationService.removeMember(id, UUID.fromString(jwt.getSubject()), userId);
        return ResponseEntity.ok(ApiResponse.success("Member removed", null));
    }

    @PostMapping("/{id}/leave")
    @Operation(summary = "Leave a group conversation")
    public ResponseEntity<ApiResponse<Void>> leaveGroup(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt) {
        conversationService.leaveGroup(id, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok(ApiResponse.success("Left group", null));
    }
}
