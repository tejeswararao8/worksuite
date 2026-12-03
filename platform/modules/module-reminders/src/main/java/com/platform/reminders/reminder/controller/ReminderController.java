package com.platform.reminders.reminder.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.reminders.reminder.dto.ReminderDto;
import com.platform.reminders.reminder.service.ReminderService;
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
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/reminders")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reminders")
public class ReminderController {

    private final ReminderService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create reminder")
    public ResponseEntity<ApiResponse<ReminderDto.Response>> create(@Valid @RequestBody ReminderDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Reminder created", service.create(req)));
    }

    @GetMapping("/my/{ownerId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List my reminders")
    public ResponseEntity<ApiResponse<PagedResponse<ReminderDto.Response>>> listMine(
        @PathVariable UUID ownerId,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.listMine(ownerId, PageRequest.of(page, size, Sort.by("remindAt").ascending()))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete reminder")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Reminder deleted", null));
    }
}
