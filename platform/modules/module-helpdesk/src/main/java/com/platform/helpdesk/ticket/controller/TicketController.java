package com.platform.helpdesk.ticket.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.helpdesk.ticket.dto.TicketDto;
import com.platform.helpdesk.ticket.service.TicketService;
import com.platform.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/helpdesk/tickets")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Helpdesk - Tickets")
public class TicketController {

    private final TicketService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Raise a ticket")
    public ResponseEntity<ApiResponse<TicketDto.Response>> create(
        @Valid @RequestBody TicketDto.CreateRequest req,
        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Ticket raised", service.create(req, principal.getId())));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('HELPDESK_READ')")
    @Operation(summary = "List all tickets")
    public ResponseEntity<ApiResponse<PagedResponse<TicketDto.Response>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "My tickets")
    public ResponseEntity<ApiResponse<PagedResponse<TicketDto.Response>>> myTickets(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.myTickets(principal.getId(), PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasAnyAuthority('HELPDESK_WRITE')")
    @Operation(summary = "Assign ticket")
    public ResponseEntity<ApiResponse<TicketDto.Response>> assign(
        @PathVariable UUID id, @Valid @RequestBody TicketDto.AssignRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Ticket assigned", service.assign(id, req)));
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasAnyAuthority('HELPDESK_WRITE')")
    @Operation(summary = "Resolve ticket")
    public ResponseEntity<ApiResponse<TicketDto.Response>> resolve(
        @PathVariable UUID id, @Valid @RequestBody TicketDto.ResolveRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Ticket resolved", service.resolve(id, req)));
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Close ticket")
    public ResponseEntity<ApiResponse<TicketDto.Response>> close(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Ticket closed", service.close(id)));
    }
}
