package com.platform.attendance.shift.controller;

import com.platform.attendance.shift.dto.ShiftDto;
import com.platform.attendance.shift.service.ShiftService;
import com.platform.api.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/attendance/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ShiftDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ShiftDto>> create(@RequestBody ShiftDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Shift created", service.create(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ShiftDto>> update(@PathVariable UUID id, @RequestBody ShiftDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Updated", service.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Deleted", null));
    }
}
