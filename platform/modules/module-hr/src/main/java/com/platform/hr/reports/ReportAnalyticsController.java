package com.platform.hr.reports;

import com.platform.api.ApiResponse;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/hr/reports/analytics")
@RequiredArgsConstructor
public class ReportAnalyticsController {

    private final ReportAnalyticsService service;

    @GetMapping("/headcount/by-department")
    public ResponseEntity<ApiResponse<?>> headcountByDepartment() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.headcountByDepartment(companyId)));
    }

    @GetMapping("/headcount/by-branch")
    public ResponseEntity<ApiResponse<?>> headcountByBranch() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.headcountByBranch(companyId)));
    }

    @GetMapping("/headcount/trend")
    public ResponseEntity<ApiResponse<?>> headcountTrend(@RequestParam(defaultValue = "12") int months) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.headcountTrend(companyId, months)));
    }

    @GetMapping("/attrition/trend")
    public ResponseEntity<ApiResponse<?>> attritionTrend(@RequestParam(defaultValue = "12") int months) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.attritionTrend(companyId, months)));
    }

    @GetMapping("/diversity/gender")
    public ResponseEntity<ApiResponse<?>> genderDiversity() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.genderDiversity(companyId)));
    }

    @GetMapping("/diversity/age")
    public ResponseEntity<ApiResponse<?>> ageDiversity() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.ageDiversity(companyId)));
    }

    @GetMapping("/attendance/summary")
    public ResponseEntity<ApiResponse<?>> attendanceSummary(@RequestParam int year, @RequestParam int month) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.attendanceSummary(companyId, year, month)));
    }

    @GetMapping("/attendance/late-trend")
    public ResponseEntity<ApiResponse<?>> lateArrivalTrend(@RequestParam(defaultValue = "3") int months) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.lateArrivalTrend(companyId, months)));
    }

    @GetMapping("/leave/utilization")
    public ResponseEntity<ApiResponse<?>> leaveUtilization(@RequestParam(defaultValue = "0") int year) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return ResponseEntity.ok(ApiResponse.success(service.leaveUtilization(companyId, y)));
    }

    @GetMapping("/leave/trend")
    public ResponseEntity<ApiResponse<?>> leaveTrend(@RequestParam(defaultValue = "12") int months) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.leaveTrend(companyId, months)));
    }

    @GetMapping("/expense/by-category")
    public ResponseEntity<ApiResponse<?>> expenseByCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LocalDate f = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate t = to   != null ? to   : LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(service.expenseByCategory(companyId, f, t)));
    }

    @GetMapping("/expense/trend")
    public ResponseEntity<ApiResponse<?>> expenseTrend(@RequestParam(defaultValue = "6") int months) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.expenseTrend(companyId, months)));
    }

    @GetMapping("/recruitment/funnel")
    public ResponseEntity<ApiResponse<?>> recruitmentFunnel() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.recruitmentFunnel(companyId)));
    }

    @GetMapping("/recruitment/time-to-hire")
    public ResponseEntity<ApiResponse<?>> timeToHire(@RequestParam(defaultValue = "6") int months) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.timeToHire(companyId, months)));
    }

    @GetMapping("/timesheet/utilization")
    public ResponseEntity<ApiResponse<?>> timesheetUtilization(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LocalDate f = from != null ? from : LocalDate.now().minusMonths(1);
        LocalDate t = to   != null ? to   : LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(service.timesheetUtilization(companyId, f, t)));
    }

    @GetMapping("/performance/rating-distribution")
    public ResponseEntity<ApiResponse<?>> ratingDistribution(@RequestParam(defaultValue = "0") int year) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return ResponseEntity.ok(ApiResponse.success(service.ratingDistribution(companyId, y)));
    }

    @GetMapping("/kpi-summary")
    public ResponseEntity<ApiResponse<?>> kpiSummary() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.kpiSummary(companyId)));
    }
}
