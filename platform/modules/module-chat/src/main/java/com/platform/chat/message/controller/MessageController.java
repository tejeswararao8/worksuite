package com.platform.chat.message.controller;

import com.platform.api.ApiResponse;
import com.platform.chat.dto.ChatDto;
import com.platform.chat.message.model.Message.MessageType;
import com.platform.chat.message.service.MessageService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@RestController
@RequiredArgsConstructor
@Validated
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Chat - Messages")
public class MessageController {

    private static final Pattern SAFE_SEARCH = Pattern.compile("[^\\w\\s@#\\-]");

    private final MessageService messageService;
    private final MinioClient minioClient;

    @Value("${minio.bucket-name:chat-files}")
    private String bucket;

    @Value("${minio.endpoint:http://localhost:9000}")
    private String minioEndpoint;

    // ── Messages ──────────────────────────────────────────────────────────────

    @GetMapping("/chat/conversations/{conversationId}/messages")
    @Operation(summary = "Get messages for a conversation")
    public ResponseEntity<ApiResponse<Page<ChatDto.MessageResponse>>> getMessages(
            @PathVariable String conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            messageService.getMessages(conversationId, page, size)));
    }

    @PostMapping("/chat/conversations/{conversationId}/messages")
    @Operation(summary = "Send a message (set scheduledAt for future delivery)")
    public ResponseEntity<ApiResponse<ChatDto.MessageResponse>> send(
            @PathVariable String conversationId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.SendMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Message sent",
            messageService.send(
                conversationId,
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString("name"),
                extractCompanyId(jwt),
                request)));
    }

    @GetMapping("/chat/conversations/{conversationId}/scheduled")
    @Operation(summary = "Get my scheduled messages for a conversation")
    public ResponseEntity<ApiResponse<List<ChatDto.MessageResponse>>> getScheduled(
            @PathVariable String conversationId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
            messageService.getScheduled(conversationId, UUID.fromString(jwt.getSubject()))));
    }

    @DeleteMapping("/chat/messages/{messageId}/scheduled")
    @Operation(summary = "Cancel a scheduled message")
    public ResponseEntity<ApiResponse<Void>> cancelScheduled(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt) {
        messageService.cancelScheduled(messageId, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok(ApiResponse.success("Scheduled message cancelled", null));
    }

    @PutMapping("/chat/messages/{messageId}")
    @Operation(summary = "Edit a message")
    public ResponseEntity<ApiResponse<ChatDto.MessageResponse>> edit(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.EditMessageRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Message edited",
            messageService.edit(messageId, UUID.fromString(jwt.getSubject()), request)));
    }

    @DeleteMapping("/chat/messages/{messageId}")
    @Operation(summary = "Delete a message")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChatDto.DeleteMessageRequest request) {
        messageService.delete(messageId, UUID.fromString(jwt.getSubject()), request.isDeleteForEveryone());
        return ResponseEntity.ok(ApiResponse.success("Message deleted", null));
    }

    @PostMapping("/chat/messages/{messageId}/reactions")
    @Operation(summary = "React to a message")
    public ResponseEntity<ApiResponse<ChatDto.MessageResponse>> react(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatDto.ReactRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
            messageService.react(messageId, UUID.fromString(jwt.getSubject()), request.getEmoji())));
    }

    @PostMapping("/chat/messages/{messageId}/pin")
    @Operation(summary = "Pin or unpin a message")
    public ResponseEntity<ApiResponse<ChatDto.MessageResponse>> pin(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChatDto.PinRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
            messageService.pin(messageId, UUID.fromString(jwt.getSubject()), request.isPin())));
    }

    @GetMapping("/chat/conversations/{conversationId}/pinned")
    @Operation(summary = "Get pinned messages")
    public ResponseEntity<ApiResponse<List<ChatDto.MessageResponse>>> getPinned(
            @PathVariable String conversationId) {
        return ResponseEntity.ok(ApiResponse.success(messageService.getPinned(conversationId)));
    }

    @PostMapping("/chat/messages/{messageId}/forward")
    @Operation(summary = "Forward a message to other conversations")
    public ResponseEntity<ApiResponse<Void>> forward(
            @PathVariable String messageId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChatDto.ForwardRequest request) {
        messageService.forward(
            messageId,
            UUID.fromString(jwt.getSubject()),
            jwt.getClaimAsString("name"),
            extractCompanyId(jwt),
            request.getTargetConversationIds());
        return ResponseEntity.ok(ApiResponse.success("Message forwarded", null));
    }

    @PostMapping("/chat/conversations/{conversationId}/read")
    @Operation(summary = "Mark conversation as read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable String conversationId,
            @AuthenticationPrincipal Jwt jwt) {
        messageService.markRead(conversationId, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok(ApiResponse.success("Marked as read", null));
    }

    // ── File Upload ───────────────────────────────────────────────────────────

    @PostMapping(value = "/chat/conversations/{conversationId}/files",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file to a conversation")
    public ResponseEntity<ApiResponse<ChatDto.FileInfo>> uploadFile(
            @PathVariable String conversationId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("file") MultipartFile file) throws Exception {

        if (file.getSize() > 25L * 1024 * 1024) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("File size exceeds 25MB limit"));
        }

        String fileId    = UUID.randomUUID().toString();
        String safeName  = file.getOriginalFilename() != null
            ? file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_")
            : "file";
        String objectName = conversationId + "/" + fileId + "_" + safeName;

        minioClient.putObject(PutObjectArgs.builder()
            .bucket(bucket)
            .object(objectName)
            .stream(file.getInputStream(), file.getSize(), -1)
            .contentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
            .build());

        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
        String url         = minioEndpoint + "/" + bucket + "/" + objectName;

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("File uploaded",
            ChatDto.FileInfo.builder()
                .fileId(fileId)
                .name(file.getOriginalFilename())
                .url(url)
                .contentType(contentType)
                .sizeBytes(file.getSize())
                .build()));
    }

    // ── Search ────────────────────────────────────────────────────────────────

    @GetMapping("/chat/search/messages")
    @Operation(summary = "Search messages")
    public ResponseEntity<ApiResponse<Page<ChatDto.MessageResponse>>> searchMessages(
            @RequestParam String conversationId,
            @RequestParam @Size(min = 1, max = 200) String q,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Sanitize: strip special chars, then quote remaining string for safe regex use
        String safeQuery = Pattern.quote(SAFE_SEARCH.matcher(q).replaceAll(""));
        return ResponseEntity.ok(ApiResponse.success(
            messageService.search(conversationId, safeQuery, from, to, page, size)));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private UUID extractCompanyId(Jwt jwt) {
        String companyId = jwt.getClaimAsString("companyId");
        if (companyId == null || companyId.isBlank()) {
            throw new IllegalStateException("companyId claim missing from JWT token");
        }
        return UUID.fromString(companyId);
    }
}
