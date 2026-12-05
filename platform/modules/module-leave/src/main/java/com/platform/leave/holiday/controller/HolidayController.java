package com.platform.leave.holiday.controller;

import com.platform.api.ApiResponse;
import com.platform.leave.holiday.dto.HolidayDto;
import com.platform.leave.holiday.service.HolidayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave/holidays")
@RequiredArgsConstructor
public class HolidayController {

    private final HolidayService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<HolidayDto>>> getByYear(
            @RequestParam(defaultValue = "0") int year,
            @RequestParam(required = false) UUID branchId) {
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return ResponseEntity.ok(ApiResponse.success(service.getByYear(y, branchId)));
    }

    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<HolidayDto>> create(@RequestBody HolidayDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Created", service.create(dto)));
    }

    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HolidayDto>> update(@PathVariable UUID id, @RequestBody HolidayDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Updated", service.update(id, dto)));
    }

    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
