package com.platform.leave.balance.controller;

import com.platform.api.ApiResponse;
import com.platform.leave.balance.dto.LeaveBalanceAdjustmentRequest;
import com.platform.leave.balance.dto.LeaveBalanceDto;
import com.platform.leave.balance.service.LeaveBalanceService;
import com.platform.security.CurrentEmployee;
import com.platform.security.EmployeeIdentityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave/balance")
@RequiredArgsConstructor
public class LeaveBalanceController {

    private final LeaveBalanceService service;
    private final EmployeeIdentityService identity;

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<LeaveBalanceDto>>> getMyBalance(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(service.getMyBalance(employeeId)));
    }

    /** Own balance, a direct report's balance (manager), or anyone's (HR admin). */
    @GetMapping({"/{employeeId}", "/employee/{employeeId}"})
    public ResponseEntity<ApiResponse<List<LeaveBalanceDto>>> getEmployeeBalance(
            @PathVariable UUID employeeId, @CurrentEmployee UUID me) {
        if (!me.equals(employeeId)) identity.requireApproverFor(employeeId);
        return ResponseEntity.ok(ApiResponse.success(service.getMyBalance(employeeId)));
    }

    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @PostMapping("/initialize/{employeeId}")
    public ResponseEntity<ApiResponse<Void>> initialize(@PathVariable UUID employeeId) {
        identity.requireEmployeeInTenant(employeeId);
        service.initializeForEmployee(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Balances initialized", null));
    }

    @PreAuthorize("hasAuthority('HR_ADMIN')")
    @PostMapping("/{employeeId}/adjustments")
    public ResponseEntity<ApiResponse<LeaveBalanceDto>> adjust(
            @PathVariable UUID employeeId, @CurrentEmployee UUID me,
            @RequestBody LeaveBalanceAdjustmentRequest body) {
        identity.requireEmployeeInTenant(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Balance adjusted", service.adjust(employeeId, me, body)));
    }
}
