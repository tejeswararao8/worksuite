package com.platform.hr.reports;

import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.hr.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ReportAnalyticsService {

    private final EmployeeRepository employeeRepo;
    private final AttendanceLogRepository attendanceRepo;

    // ─── Headcount ────────────────────────────────────────────────────────────

    public List<Map<String, Object>> headcountByDepartment(UUID companyId) {
        return employeeRepo.countByDepartmentAndCompanyId(companyId).stream()
                .map(r -> Map.of("department", r[0] != null ? r[0] : "Unassigned", "count", r[1]))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> headcountByBranch(UUID companyId) {
        return employeeRepo.countByBranchAndCompanyId(companyId).stream()
                .map(r -> Map.of("branch", r[0] != null ? r[0] : "Unassigned", "count", r[1]))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> headcountTrend(UUID companyId, int months) {
        return buildMonthlyTrend(months, month ->
                employeeRepo.countHiredInMonth(companyId, month.getYear(), month.getMonthValue()));
    }

    // ─── Attrition ────────────────────────────────────────────────────────────

    public List<Map<String, Object>> attritionTrend(UUID companyId, int months) {
        return buildMonthlyTrend(months, month ->
                employeeRepo.countTerminatedInMonth(companyId, month.getYear(), month.getMonthValue()));
    }

    // ─── Diversity ────────────────────────────────────────────────────────────

    public List<Map<String, Object>> genderDiversity(UUID companyId) {
        return employeeRepo.countByGenderAndCompanyId(companyId).stream()
                .map(r -> Map.of("gender", r[0] != null ? r[0] : "Not Specified", "count", r[1]))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> ageDiversity(UUID companyId) {
        List<Object[]> raw = employeeRepo.findDobByCompanyId(companyId);
        Map<String, Long> buckets = new LinkedHashMap<>();
        buckets.put("< 25", 0L); buckets.put("25-34", 0L);
        buckets.put("35-44", 0L); buckets.put("45-54", 0L); buckets.put("55+", 0L);

        int currentYear = LocalDate.now().getYear();
        for (Object[] row : raw) {
            if (row[0] == null) continue;
            int age = currentYear - ((Number) row[0]).intValue();
            if      (age < 25) buckets.merge("< 25",  1L, Long::sum);
            else if (age < 35) buckets.merge("25-34", 1L, Long::sum);
            else if (age < 45) buckets.merge("35-44", 1L, Long::sum);
            else if (age < 55) buckets.merge("45-54", 1L, Long::sum);
            else               buckets.merge("55+",   1L, Long::sum);
        }
        return buckets.entrySet().stream()
                .map(e -> Map.<String, Object>of("ageGroup", e.getKey(), "count", e.getValue()))
                .collect(Collectors.toList());
    }

    // ─── Attendance ───────────────────────────────────────────────────────────

    public Map<String, Object> attendanceSummary(UUID companyId, int year, int month) {
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());
        var records = attendanceRepo.findByCompanyIdAndDateBetween(companyId, from, to);

        Map<String, Long> statusCounts = records.stream()
                .collect(Collectors.groupingBy(r -> r.getStatus().name(), Collectors.counting()));

        long total = records.size();
        long late  = records.stream().filter(r -> Boolean.TRUE.equals(r.getIsLate())).count();

        return Map.of(
                "statusBreakdown", statusCounts,
                "totalRecords", total,
                "lateCount", late,
                "latePercent", total > 0 ? Math.round((late * 100.0) / total) : 0
        );
    }

    public List<Map<String, Object>> lateArrivalTrend(UUID companyId, int months) {
        return buildMonthlyTrend(months, month -> {
            LocalDate from = LocalDate.of(month.getYear(), month.getMonthValue(), 1);
            LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());
            return attendanceRepo.findByCompanyIdAndDateBetween(companyId, from, to)
                    .stream().filter(r -> Boolean.TRUE.equals(r.getIsLate())).count();
        });
    }

    // ─── Leave ────────────────────────────────────────────────────────────────

    public List<Map<String, Object>> leaveUtilization(UUID companyId, int year) {
        return employeeRepo.leaveUtilizationByType(companyId, year).stream()
                .map(r -> Map.of(
                        "leaveType", r[0] != null ? r[0] : "Unknown",
                        "totalDays", r[1], "usedDays", r[2],
                        "utilizationPercent", r[1] != null && ((Number) r[1]).doubleValue() > 0
                                ? Math.round(((Number) r[2]).doubleValue() / ((Number) r[1]).doubleValue() * 100) : 0))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> leaveTrend(UUID companyId, int months) {
        return buildMonthlyTrend(months, month ->
                employeeRepo.countLeaveRequestsInMonth(companyId, month.getYear(), month.getMonthValue()));
    }

    // ─── Expense ──────────────────────────────────────────────────────────────

    public List<Map<String, Object>> expenseByCategory(UUID companyId, LocalDate from, LocalDate to) {
        return employeeRepo.expenseSumByCategory(companyId, from, to).stream()
                .map(r -> Map.of("category", r[0] != null ? r[0] : "Uncategorized",
                        "totalAmount", r[1], "count", r[2]))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> expenseTrend(UUID companyId, int months) {
        return buildMonthlyTrend(months, month ->
                employeeRepo.sumExpensesInMonth(companyId, month.getYear(), month.getMonthValue()));
    }

    // ─── Recruitment ──────────────────────────────────────────────────────────

    public List<Map<String, Object>> recruitmentFunnel(UUID companyId) {
        return employeeRepo.applicationsByStage(companyId).stream()
                .map(r -> Map.of("stage", r[0] != null ? r[0] : "Unknown", "count", r[1]))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> timeToHire(UUID companyId, int months) {
        return buildMonthlyTrend(months, month ->
                employeeRepo.avgDaysToHireInMonth(companyId, month.getYear(), month.getMonthValue()));
    }

    // ─── Timesheet ────────────────────────────────────────────────────────────

    public List<Map<String, Object>> timesheetUtilization(UUID companyId, LocalDate from, LocalDate to) {
        return employeeRepo.timesheetUtilization(companyId, from, to).stream()
                .map(r -> Map.of(
                        "employeeId", r[0], "employeeName", r[1] != null ? r[1] : "Unknown",
                        "loggedHours", r[2] != null ? r[2] : 0))
                .collect(Collectors.toList());
    }

    // ─── Performance ──────────────────────────────────────────────────────────

    public List<Map<String, Object>> ratingDistribution(UUID companyId, int year) {
        return employeeRepo.appraisalRatingDistribution(companyId, year).stream()
                .map(r -> Map.of("ratingBucket", r[0] != null ? r[0] : "N/A", "count", r[1]))
                .collect(Collectors.toList());
    }

    // ─── KPI Summary ──────────────────────────────────────────────────────────

    public Map<String, Object> kpiSummary(UUID companyId) {
        int year  = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();
        long totalEmployees  = employeeRepo.countActiveByCompanyId(companyId);
        long newHiresMonth   = employeeRepo.countHiredInMonth(companyId, year, month);
        long exitedMonth     = employeeRepo.countTerminatedInMonth(companyId, year, month);
        long pendingLeaves   = employeeRepo.countPendingLeaves(companyId);
        long openTickets     = employeeRepo.countOpenTickets(companyId);
        long pendingExpenses = employeeRepo.countPendingExpenses(companyId);

        return Map.of(
                "totalEmployees",  totalEmployees,
                "newHiresThisMonth", newHiresMonth,
                "exitedThisMonth", exitedMonth,
                "pendingLeaveRequests", pendingLeaves,
                "openHelpdeskTickets", openTickets,
                "pendingExpenses", pendingExpenses
        );
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private List<Map<String, Object>> buildMonthlyTrend(int months, java.util.function.Function<YearMonth, Number> counter) {
        return IntStream.rangeClosed(1, months)
                .mapToObj(i -> YearMonth.now().minusMonths(months - i))
                .map(ym -> {
                    Number val = counter.apply(ym);
                    return Map.<String, Object>of(
                            "month", ym.getMonth().name().substring(0, 3) + " " + ym.getYear(),
                            "value", val != null ? val : 0
                    );
                })
                .collect(Collectors.toList());
    }
}
