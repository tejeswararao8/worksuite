package com.platform.announcements.announcement.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.announcements.announcement.dto.AnnouncementDto;
import com.platform.announcements.announcement.service.AnnouncementService;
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
@RequestMapping("/announcements")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Announcements")
public class AnnouncementController {

    private final AnnouncementService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ANNOUNCEMENT_WRITE')")
    @Operation(summary = "Create announcement")
    public ResponseEntity<ApiResponse<AnnouncementDto.Response>> create(@Valid @RequestBody AnnouncementDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Announcement created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List active announcements")
    public ResponseEntity<ApiResponse<PagedResponse<AnnouncementDto.Response>>> listActive(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.listActive(PageRequest.of(page, size, Sort.by("isPinned").descending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get announcement by ID")
    public ResponseEntity<ApiResponse<AnnouncementDto.Response>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ANNOUNCEMENT_WRITE')")
    @Operation(summary = "Delete announcement")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Announcement deleted", null));
    }
}
