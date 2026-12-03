package com.platform.hr.reports;

import com.platform.api.response.ApiResponse;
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

    /** Headcount by department */
    @GetMapping("/headcount/by-department")
    public ResponseEntity<ApiResponse<?>> headcountByDepartment() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.headcountByDepartment(companyId)));
    }

    /** Headcount by branch */
    @GetMapping("/headcount/by-branch")
    public ResponseEntity<ApiResponse<?>> headcountByBranch() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.headcountByBranch(companyId)));
    }

    /** Headcount trend — monthly new hires over last N months */
    @GetMapping("/headcount/trend")
    public ResponseEntity<ApiResponse<?>> headcountTrend(@RequestParam(defaultValue = "12") int months) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.headcountTrend(companyId, months)));
    }

    /** Attrition / turnover rate by month */
    @GetMapping("/attrition/trend")
    public ResponseEntity<ApiResponse<?>> attritionTrend(@RequestParam(defaultValue = "12") int months) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.attritionTrend(companyId, months)));
    }

    /** Gender diversity breakdown */
    @GetMapping("/diversity/gender")
    public ResponseEntity<ApiResponse<?>> genderDiversity() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.genderDiversity(companyId)));
    }

    /** Age distribution buckets */
    @GetMapping("/diversity/age")
    public ResponseEntity<ApiResponse<?>> ageDiversity() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.ageDiversity(companyId)));
    }

    /** Attendance summary for a month */
    @GetMapping("/attendance/summary")
    public ResponseEntity<ApiResponse<?>> attendanceSummary(
            @RequestParam int year,
            @RequestParam int month) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.attendanceSummary(companyId, year, month)));
    }

    /** Late arrivals trend */
    @GetMapping("/attendance/late-trend")
    public ResponseEntity<ApiResponse<?>> lateArrivalTrend(@RequestParam(defaultValue = "3") int months) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.lateArrivalTrend(companyId, months)));
    }

    /** Leave utilization by leave type */
    @GetMapping("/leave/utilization")
    public ResponseEntity<ApiResponse<?>> leaveUtilization(@RequestParam(defaultValue = "0") int year) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return ResponseEntity.ok(ApiResponse.success(service.leaveUtilization(companyId, y)));
    }

    /** Leave requests trend by month */
    @GetMapping("/leave/trend")
    public ResponseEntity<ApiResponse<?>> leaveTrend(@RequestParam(defaultValue = "12") int months) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.leaveTrend(companyId, months)));
    }

    /** Expense summary by category */
    @GetMapping("/expense/by-category")
    public ResponseEntity<ApiResponse<?>> expenseByCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LocalDate f = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate t = to   != null ? to   : LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(service.expenseByCategory(companyId, f, t)));
    }

    /** Expense trend by month */
    @GetMapping("/expense/trend")
    public ResponseEntity<ApiResponse<?>> expenseTrend(@RequestParam(defaultValue = "6") int months) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.expenseTrend(companyId, months)));
    }

    /** Recruitment funnel — applications by stage */
    @GetMapping("/recruitment/funnel")
    public ResponseEntity<ApiResponse<?>> recruitmentFunnel() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.recruitmentFunnel(companyId)));
    }

    /** Time-to-hire trend */
    @GetMapping("/recruitment/time-to-hire")
    public ResponseEntity<ApiResponse<?>> timeToHire(@RequestParam(defaultValue = "6") int months) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.timeToHire(companyId, months)));
    }

    /** Timesheet utilization — logged vs expected hours by employee */
    @GetMapping("/timesheet/utilization")
    public ResponseEntity<ApiResponse<?>> timesheetUtilization(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LocalDate f = from != null ? from : LocalDate.now().minusMonths(1);
        LocalDate t = to   != null ? to   : LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(service.timesheetUtilization(companyId, f, t)));
    }

    /** Performance rating distribution */
    @GetMapping("/performance/rating-distribution")
    public ResponseEntity<ApiResponse<?>> ratingDistribution(@RequestParam(defaultValue = "0") int year) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return ResponseEntity.ok(ApiResponse.success(service.ratingDistribution(companyId, y)));
    }

    /** Dashboard KPI summary — single call for all top-level numbers */
    @GetMapping("/kpi-summary")
    public ResponseEntity<ApiResponse<?>> kpiSummary() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(service.kpiSummary(companyId)));
    }
}
