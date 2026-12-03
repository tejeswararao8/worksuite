package com.platform.helpdesk.comment.controller;

import com.platform.api.ApiResponse;
import com.platform.helpdesk.comment.dto.TicketCommentDto;
import com.platform.helpdesk.comment.service.TicketCommentService;
import com.platform.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/helpdesk/comments")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Helpdesk - Comments")
public class TicketCommentController {

    private final TicketCommentService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Add comment to ticket")
    public ResponseEntity<ApiResponse<TicketCommentDto.Response>> addComment(
        @Valid @RequestBody TicketCommentDto.CreateRequest req,
        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Comment added", service.addComment(req, principal.getId())));
    }

    @GetMapping("/ticket/{ticketId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List comments by ticket")
    public ResponseEntity<ApiResponse<List<TicketCommentDto.Response>>> listByTicket(@PathVariable UUID ticketId) {
        return ResponseEntity.ok(ApiResponse.success(service.listByTicket(ticketId)));
    }
}
