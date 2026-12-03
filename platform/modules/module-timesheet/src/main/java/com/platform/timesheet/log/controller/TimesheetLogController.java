package com.platform.timesheet.log.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.timesheet.log.dto.TimesheetLogDto;
import com.platform.timesheet.log.service.TimesheetLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/timesheet/logs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Timesheet - Logs")
public class TimesheetLogController {

    private final TimesheetLogService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Log time")
    public ResponseEntity<ApiResponse<TimesheetLogDto.Response>> log(@Valid @RequestBody TimesheetLogDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Time logged", service.log(req)));
    }

    @GetMapping("/employee/{employeeId}/week")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get logs by week")
    public ResponseEntity<ApiResponse<List<TimesheetLogDto.Response>>> getByWeek(
        @PathVariable UUID employeeId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(service.getByWeek(employeeId, from, to)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all logs by employee")
    public ResponseEntity<ApiResponse<PagedResponse<TimesheetLogDto.Response>>> listByEmployee(
        @PathVariable UUID employeeId,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.listByEmployee(employeeId, PageRequest.of(page, size, Sort.by("logDate").descending()))));
    }

    @PutMapping("/{id}/submit")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Submit log for approval")
    public ResponseEntity<ApiResponse<TimesheetLogDto.Response>> submit(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Log submitted", service.submit(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete draft log")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Log deleted", null));
    }
}
