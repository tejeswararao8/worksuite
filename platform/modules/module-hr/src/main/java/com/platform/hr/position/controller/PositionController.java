package com.platform.hr.position.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.hr.position.dto.PositionDto;
import com.platform.hr.position.service.PositionService;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hr/positions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "HR - Position Management")
public class PositionController {

    private final PositionService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Create position")
    public ResponseEntity<ApiResponse<PositionDto.Response>> create(@Valid @RequestBody PositionDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Position created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all positions")
    public ResponseEntity<ApiResponse<PagedResponse<PositionDto.Response>>> list(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/open")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List open positions")
    public ResponseEntity<ApiResponse<List<PositionDto.Response>>> listOpen() {
        return ResponseEntity.ok(ApiResponse.success(service.listOpen()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Update position")
    public ResponseEntity<ApiResponse<PositionDto.Response>> update(
        @PathVariable UUID id, @Valid @RequestBody PositionDto.UpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Position updated", service.update(id, req)));
    }

    @PutMapping("/{id}/fill")
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Fill position with employee")
    public ResponseEntity<ApiResponse<PositionDto.Response>> fill(
        @PathVariable UUID id, @Valid @RequestBody PositionDto.FillRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Position filled", service.fillPosition(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('HR_ADMIN')")
    @Operation(summary = "Delete position")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Position deleted", null));
    }
}
