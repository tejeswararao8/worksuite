package com.platform.hr.approvals;

import com.platform.api.ApiResponse;
import com.platform.security.CurrentEmployee;
import com.platform.security.EmployeeIdentityService;
import com.platform.tenancy.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Approvals Inbox — aggregates pending items across leave, attendance, timesheet,
 * expense, and overtime for the authenticated approver, scoped to their tenant
 * and reporting hierarchy.
 *
 * HR_ADMIN / HR_MANAGER: tenant-wide pending items.
 * MANAGER: direct reports only.
 * EMPLOYEE: empty (no approver scope).
 */
@RestController
@RequestMapping("/approvals/inbox")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Approvals Inbox")
public class ApprovalsInboxController {

    private final JdbcTemplate jdbc;
    private final EmployeeIdentityService identityService;

    @GetMapping("/summary")
    @Operation(summary = "Pending approval counts per category")
    public ApiResponse<Map<String, Long>> summary(@CurrentEmployee UUID approverId) {
        UUID company = UUID.fromString(TenantContext.requireTenantId());
        boolean isHr = identityService.isHrAdmin()
                || identityService.hasAnyRole("HR_MANAGER");

        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("leave",      countLeave(company, approverId, isHr));
        counts.put("attendance", countAttendance(company, approverId, isHr));
        counts.put("timesheet",  countTimesheet(company, approverId, isHr));
        counts.put("expense",    countExpense(company, approverId, isHr));
        counts.put("overtime",   countOvertime(company, approverId, isHr));
        counts.put("total", counts.values().stream().mapToLong(Long::longValue).sum());
        return ApiResponse.success(counts);
    }

    @GetMapping("/leave")
    @Operation(summary = "Pending leave requests for this approver")
    public ApiResponse<List<Map<String, Object>>> leave(
            @CurrentEmployee UUID approverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID company = UUID.fromString(TenantContext.requireTenantId());
        boolean isHr = identityService.isHrAdmin() || identityService.hasAnyRole("HR_MANAGER");
        int safeSize = Math.min(size, 100);
        int offset = page * safeSize;
        if (isHr) {
            return ApiResponse.success(jdbc.queryForList(
                "SELECT lr.id, lr.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
                + " lt.name AS leave_type, lr.start_date, lr.end_date, lr.number_of_days, lr.reason, lr.status, lr.created_at"
                + " FROM leave_requests lr JOIN employees e ON e.id=lr.employee_id"
                + " JOIN leave_types lt ON lt.id=lr.leave_type_id"
                + " WHERE lr.company_id=? AND lr.status='PENDING' ORDER BY lr.created_at ASC LIMIT ? OFFSET ?",
                company, safeSize, offset));
        }
        return ApiResponse.success(jdbc.queryForList(
            "SELECT lr.id, lr.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
            + " lt.name AS leave_type, lr.start_date, lr.end_date, lr.number_of_days, lr.reason, lr.status, lr.created_at"
            + " FROM leave_requests lr JOIN employees e ON e.id=lr.employee_id"
            + " JOIN leave_types lt ON lt.id=lr.leave_type_id"
            + " WHERE lr.company_id=? AND lr.status='PENDING' AND e.manager_id=?"
            + " ORDER BY lr.created_at ASC LIMIT ? OFFSET ?",
            company, approverId, safeSize, offset));
    }

    @GetMapping("/attendance")
    @Operation(summary = "Pending attendance corrections for this approver")
    public ApiResponse<List<Map<String, Object>>> attendance(
            @CurrentEmployee UUID approverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID company = UUID.fromString(TenantContext.requireTenantId());
        boolean isHr = identityService.isHrAdmin() || identityService.hasAnyRole("HR_MANAGER");
        int safeSize = Math.min(size, 100);
        int offset = page * safeSize;
        if (isHr) {
            return ApiResponse.success(jdbc.queryForList(
                "SELECT ar.id, ar.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
                + " ar.date, ar.requested_clock_in, ar.requested_clock_out, ar.reason, ar.status, ar.created_at"
                + " FROM attendance_regularizations ar JOIN employees e ON e.id=ar.employee_id"
                + " WHERE ar.company_id=? AND ar.status='PENDING' ORDER BY ar.created_at ASC LIMIT ? OFFSET ?",
                company, safeSize, offset));
        }
        return ApiResponse.success(jdbc.queryForList(
            "SELECT ar.id, ar.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
            + " ar.date, ar.requested_clock_in, ar.requested_clock_out, ar.reason, ar.status, ar.created_at"
            + " FROM attendance_regularizations ar JOIN employees e ON e.id=ar.employee_id"
            + " WHERE ar.company_id=? AND ar.status='PENDING' AND e.manager_id=?"
            + " ORDER BY ar.created_at ASC LIMIT ? OFFSET ?",
            company, approverId, safeSize, offset));
    }

    @GetMapping("/timesheet")
    @Operation(summary = "Pending timesheet approvals for this approver")
    public ApiResponse<List<Map<String, Object>>> timesheet(
            @CurrentEmployee UUID approverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID company = UUID.fromString(TenantContext.requireTenantId());
        boolean isHr = identityService.isHrAdmin() || identityService.hasAnyRole("HR_MANAGER");
        int safeSize = Math.min(size, 100);
        int offset = page * safeSize;
        if (isHr) {
            return ApiResponse.success(jdbc.queryForList(
                "SELECT ta.id, ta.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
                + " ta.week_start_date, ta.week_end_date, ta.total_hours, ta.status, ta.created_at"
                + " FROM timesheet_approvals ta JOIN employees e ON e.id=ta.employee_id"
                + " WHERE ta.company_id=? AND ta.status='PENDING' ORDER BY ta.created_at ASC LIMIT ? OFFSET ?",
                company, safeSize, offset));
        }
        return ApiResponse.success(jdbc.queryForList(
            "SELECT ta.id, ta.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
            + " ta.week_start_date, ta.week_end_date, ta.total_hours, ta.status, ta.created_at"
            + " FROM timesheet_approvals ta JOIN employees e ON e.id=ta.employee_id"
            + " WHERE ta.company_id=? AND ta.status='PENDING' AND e.manager_id=?"
            + " ORDER BY ta.created_at ASC LIMIT ? OFFSET ?",
            company, approverId, safeSize, offset));
    }

    @GetMapping("/expense")
    @Operation(summary = "Pending expense approvals for this approver")
    public ApiResponse<List<Map<String, Object>>> expense(
            @CurrentEmployee UUID approverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID company = UUID.fromString(TenantContext.requireTenantId());
        boolean isHr = identityService.isHrAdmin() || identityService.hasAnyRole("HR_MANAGER");
        int safeSize = Math.min(size, 100);
        int offset = page * safeSize;
        if (isHr) {
            return ApiResponse.success(jdbc.queryForList(
                "SELECT ex.id, ex.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
                + " ex.title, ex.amount, ex.currency, ex.expense_date, ex.category_name, ex.status, ex.created_at"
                + " FROM expenses ex JOIN employees e ON e.id=ex.employee_id"
                + " WHERE ex.company_id=? AND ex.status='PENDING' ORDER BY ex.created_at ASC LIMIT ? OFFSET ?",
                company, safeSize, offset));
        }
        return ApiResponse.success(jdbc.queryForList(
            "SELECT ex.id, ex.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
            + " ex.title, ex.amount, ex.currency, ex.expense_date, ex.category_name, ex.status, ex.created_at"
            + " FROM expenses ex JOIN employees e ON e.id=ex.employee_id"
            + " WHERE ex.company_id=? AND ex.status='PENDING' AND e.manager_id=?"
            + " ORDER BY ex.created_at ASC LIMIT ? OFFSET ?",
            company, approverId, safeSize, offset));
    }

    @GetMapping("/overtime")
    @Operation(summary = "Pending overtime requests for this approver")
    public ApiResponse<List<Map<String, Object>>> overtime(
            @CurrentEmployee UUID approverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID company = UUID.fromString(TenantContext.requireTenantId());
        boolean isHr = identityService.isHrAdmin() || identityService.hasAnyRole("HR_MANAGER");
        int safeSize = Math.min(size, 100);
        int offset = page * safeSize;
        try {
            if (isHr) {
                return ApiResponse.success(jdbc.queryForList(
                    "SELECT ot.id, ot.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
                    + " ot.date AS overtime_date, ot.overtime_hours AS hours, ot.reason, ot.status, ot.created_at"
                    + " FROM overtime_requests ot JOIN employees e ON e.id=ot.employee_id"
                    + " WHERE ot.company_id=? AND ot.status='PENDING' ORDER BY ot.created_at ASC LIMIT ? OFFSET ?",
                    company, safeSize, offset));
            }
            return ApiResponse.success(jdbc.queryForList(
                "SELECT ot.id, ot.employee_id, trim(concat(e.first_name,' ',e.last_name)) AS employee_name,"
                + " ot.date AS overtime_date, ot.overtime_hours AS hours, ot.reason, ot.status, ot.created_at"
                + " FROM overtime_requests ot JOIN employees e ON e.id=ot.employee_id"
                + " WHERE ot.company_id=? AND ot.status='PENDING' AND e.manager_id=?"
                + " ORDER BY ot.created_at ASC LIMIT ? OFFSET ?",
                company, approverId, safeSize, offset));
        } catch (Exception e) {
            // overtime_requests table may not exist in all environments
            return ApiResponse.success(List.of());
        }
    }

    // ── private count helpers ────────────────────────────────────────────────

    private long countLeave(UUID company, UUID approverId, boolean isHr) {
        if (isHr) return q("SELECT count(*) FROM leave_requests WHERE company_id=? AND status='PENDING'", company);
        return q("SELECT count(*) FROM leave_requests lr JOIN employees e ON e.id=lr.employee_id"
            + " WHERE lr.company_id=? AND lr.status='PENDING' AND e.manager_id=?", company, approverId);
    }

    private long countAttendance(UUID company, UUID approverId, boolean isHr) {
        if (isHr) return q("SELECT count(*) FROM attendance_regularizations WHERE company_id=? AND status='PENDING'", company);
        return q("SELECT count(*) FROM attendance_regularizations ar JOIN employees e ON e.id=ar.employee_id"
            + " WHERE ar.company_id=? AND ar.status='PENDING' AND e.manager_id=?", company, approverId);
    }

    private long countTimesheet(UUID company, UUID approverId, boolean isHr) {
        if (isHr) return q("SELECT count(*) FROM timesheet_approvals WHERE company_id=? AND status='PENDING'", company);
        return q("SELECT count(*) FROM timesheet_approvals ta JOIN employees e ON e.id=ta.employee_id"
            + " WHERE ta.company_id=? AND ta.status='PENDING' AND e.manager_id=?", company, approverId);
    }

    private long countExpense(UUID company, UUID approverId, boolean isHr) {
        if (isHr) return q("SELECT count(*) FROM expenses WHERE company_id=? AND status='PENDING'", company);
        return q("SELECT count(*) FROM expenses ex JOIN employees e ON e.id=ex.employee_id"
            + " WHERE ex.company_id=? AND ex.status='PENDING' AND e.manager_id=?", company, approverId);
    }

    private long countOvertime(UUID company, UUID approverId, boolean isHr) {
        try {
            if (isHr) return q("SELECT count(*) FROM overtime_requests WHERE company_id=? AND status='PENDING'", company);
            return q("SELECT count(*) FROM overtime_requests ot JOIN employees e ON e.id=ot.employee_id"
                + " WHERE ot.company_id=? AND ot.status='PENDING' AND e.manager_id=?", company, approverId);
        } catch (Exception ignored) { return 0L; }
    }

    private long q(String sql, Object... args) {
        Long n = jdbc.queryForObject(sql, Long.class, args);
        return n != null ? n : 0L;
    }
}
