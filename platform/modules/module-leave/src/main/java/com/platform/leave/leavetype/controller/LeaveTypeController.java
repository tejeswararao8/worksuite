package com.platform.leave.leavetype.controller;

import com.platform.api.response.ApiResponse;
import com.platform.leave.leavetype.dto.LeaveTypeDto;
import com.platform.leave.leavetype.service.LeaveTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave/types")
@RequiredArgsConstructor
public class LeaveTypeController {

    private final LeaveTypeService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<LeaveTypeDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LeaveTypeDto>> create(@RequestBody LeaveTypeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Created", service.create(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LeaveTypeDto>> update(@PathVariable UUID id, @RequestBody LeaveTypeDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Updated", service.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Deleted", null));
    }
}
