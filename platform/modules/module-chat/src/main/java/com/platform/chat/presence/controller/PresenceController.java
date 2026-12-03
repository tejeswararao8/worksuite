package com.platform.chat.presence.controller;

import com.platform.api.ApiResponse;
import com.platform.chat.dto.ChatDto;
import com.platform.chat.presence.service.PresenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/chat/presence")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Chat - Presence")
public class PresenceController {

    private final PresenceService presenceService;

    @PostMapping
    @Operation(summary = "Update my presence status")
    public ResponseEntity<ApiResponse<Void>> updatePresence(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.UpdatePresenceRequest request) {
        presenceService.updateStatus(
            UUID.fromString(jwt.getSubject()),
            request.getStatus(),
            request.getCustomStatus());
        return ResponseEntity.ok(ApiResponse.success("Presence updated", null));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get presence status of a user")
    public ResponseEntity<ApiResponse<ChatDto.PresenceResponse>> getPresence(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(presenceService.getPresenceResponse(userId)));
    }
}
