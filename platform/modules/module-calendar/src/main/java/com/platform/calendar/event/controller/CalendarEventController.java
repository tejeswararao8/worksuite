package com.platform.calendar.event.controller;

import com.platform.api.ApiResponse;
import com.platform.calendar.event.dto.CalendarEventDto;
import com.platform.calendar.event.service.CalendarEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/calendar/events")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Calendar - Events")
public class CalendarEventController {

    private final CalendarEventService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CALENDAR_WRITE')")
    @Operation(summary = "Create calendar event")
    public ResponseEntity<ApiResponse<CalendarEventDto.Response>> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CalendarEventDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Event created",
            service.create(req,
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("email"))));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get events by date range")
    public ResponseEntity<ApiResponse<List<CalendarEventDto.Response>>> getByDateRange(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(service.getByDateRange(from, to)));
    }

    @GetMapping("/holidays")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all holidays")
    public ResponseEntity<ApiResponse<List<CalendarEventDto.Response>>> getHolidays() {
        return ResponseEntity.ok(ApiResponse.success(service.getHolidays()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CALENDAR_WRITE')")
    @Operation(summary = "Delete event")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Event deleted", null));
    }
}
