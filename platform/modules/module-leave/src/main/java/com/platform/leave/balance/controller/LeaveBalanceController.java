package com.platform.leave.balance.controller;

import com.platform.api.response.ApiResponse;
import com.platform.leave.balance.dto.LeaveBalanceDto;
import com.platform.leave.balance.service.LeaveBalanceService;
import com.platform.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave/balance")
@RequiredArgsConstructor
public class LeaveBalanceController {

    private final LeaveBalanceService service;

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<LeaveBalanceDto>>> getMyBalance(@CurrentUser UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getMyBalance(employeeId)));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<LeaveBalanceDto>>> getEmployeeBalance(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getMyBalance(employeeId)));
    }

    @PostMapping("/initialize/{employeeId}")
    public ResponseEntity<ApiResponse<Void>> initialize(@PathVariable UUID employeeId) {
        service.initializeForEmployee(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Balances initialized", null));
    }
}
