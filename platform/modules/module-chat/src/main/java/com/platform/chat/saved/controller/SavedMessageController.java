package com.platform.chat.saved.controller;

import com.platform.api.ApiResponse;
import com.platform.chat.dto.ChatDto;
import com.platform.chat.saved.service.SavedMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/chat/saved-messages")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Chat - Saved Messages")
public class SavedMessageController {

    private final SavedMessageService savedMessageService;

    @GetMapping
    @Operation(summary = "Get my saved messages")
    public ResponseEntity<ApiResponse<List<ChatDto.SavedMessageResponse>>> getMySaved(
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
            savedMessageService.getMySaved(UUID.fromString(jwt.getSubject()))));
    }

    @PostMapping("/{messageId}")
    @Operation(summary = "Save (bookmark) a message")
    public ResponseEntity<ApiResponse<ChatDto.SavedMessageResponse>> save(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Message saved",
            savedMessageService.save(UUID.fromString(jwt.getSubject()), messageId)));
    }

    @DeleteMapping("/{messageId}")
    @Operation(summary = "Unsave (remove bookmark) a message")
    public ResponseEntity<ApiResponse<Void>> unsave(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt) {
        savedMessageService.unsave(UUID.fromString(jwt.getSubject()), messageId);
        return ResponseEntity.ok(ApiResponse.success("Message unsaved", null));
    }
}
