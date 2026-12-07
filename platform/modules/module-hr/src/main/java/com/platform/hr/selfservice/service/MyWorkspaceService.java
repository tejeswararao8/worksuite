package com.platform.hr.selfservice.service;

import com.platform.api.PlatformException;
import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.hr.selfservice.dto.SelfServiceDto;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.holiday.repository.HolidayRepository;
import com.platform.leave.request.entity.LeaveRequest;
import com.platform.leave.request.repository.LeaveRequestRepository;
import com.platform.notification.NotificationRepository;
import com.platform.security.EmployeeIdentityService;
import com.platform.security.user.UserPrincipal;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Read models for My Workspace. Each method runs a fixed number of queries (no per-row lookups).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyWorkspaceService {

    private static final int UPCOMING_HOLIDAYS = 5;

    private final JdbcTemplate jdbc;
    private final AttendanceLogRepository attendanceRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveRequestRepository requestRepo;
    private final HolidayRepository holidayRepo;
    private final NotificationRepository notificationRepo;
    private final EmployeeIdentityService identity;

    /** One query: employee row joined with department, designation, branch, team and manager. */
    public SelfServiceDto.EmploymentResponse employment(UUID employeeId) {
        UUID companyId = companyId();
        List<SelfServiceDto.EmploymentResponse> rows = jdbc.query(
                "SELECT e.id, e.employee_code, e.joining_date, e.employment_status, e.employment_type, e.work_location, "
                        + "e.department_id, d.name AS dept, e.designation_id, g.title AS desig, e.branch_id, b.name AS branch, "
                        + "e.team_id, t.name AS team, e.manager_id, "
                        + "trim(concat(m.first_name, ' ', m.last_name)) AS manager, m.email AS manager_email "
                        + "FROM employees e "
                        + "LEFT JOIN departments d ON d.id = e.department_id AND d.company_id = e.company_id "
                        + "LEFT JOIN designations g ON g.id = e.designation_id AND g.company_id = e.company_id "
                        + "LEFT JOIN branches b ON b.id = e.branch_id AND b.company_id = e.company_id "
                        + "LEFT JOIN teams t ON t.id = e.team_id AND t.company_id = e.company_id "
                        + "LEFT JOIN employees m ON m.id = e.manager_id AND m.company_id = e.company_id "
                        + "WHERE e.id = ? AND e.company_id = ?",
                (rs, i) -> SelfServiceDto.EmploymentResponse.builder()
                        .employeeId(rs.getObject("id", UUID.class))
                        .employeeCode(rs.getString("employee_code"))
                        .joiningDate(rs.getObject("joining_date", LocalDate.class))
                        .employmentStatus(enumOrNull(com.platform.hr.employee.entity.Employee.EmploymentStatus.class, rs.getString("employment_status")))
                        .employmentType(enumOrNull(com.platform.hr.employee.entity.Employee.EmploymentType.class, rs.getString("employment_type")))
                        .workLocation(rs.getString("work_location"))
                        .departmentId(rs.getObject("department_id", UUID.class)).departmentName(rs.getString("dept"))
                        .designationId(rs.getObject("designation_id", UUID.class)).designationTitle(rs.getString("desig"))
                        .branchId(rs.getObject("branch_id", UUID.class)).branchName(rs.getString("branch"))
                        .teamId(rs.getObject("team_id", UUID.class)).teamName(rs.getString("team"))
                        .managerId(rs.getObject("manager_id", UUID.class))
                        .managerName(blankToNull(rs.getString("manager")))
                        .managerEmail(rs.getString("manager_email"))
                        .build(),
                employeeId, companyId);
        return rows.stream().findFirst().orElseThrow(() -> PlatformException.notFound("Employee profile"));
    }

    public SelfServiceDto.DashboardResponse dashboard(UUID employeeId, String firstName, String lastName) {
        UUID companyId = companyId();
        LocalDate today = LocalDate.now();
        SelfServiceDto.EmploymentResponse job = employment(employeeId);

        // attendance: today + this month in one query
        List<AttendanceLog> month = attendanceRepo.findByEmployeeIdAndCompanyIdAndDateBetween(
                employeeId, companyId, today.withDayOfMonth(1), today.withDayOfMonth(today.lengthOfMonth()));
        AttendanceLog todayLog = month.stream().filter(a -> today.equals(a.getDate())).findFirst().orElse(null);
        long present = month.stream().filter(a -> a.getStatus() == AttendanceLog.AttendanceStatus.PRESENT
                || a.getStatus() == AttendanceLog.AttendanceStatus.WFH
                || a.getStatus() == AttendanceLog.AttendanceStatus.HALF_DAY).count();
        long late = month.stream().filter(a -> Boolean.TRUE.equals(a.getIsLate())).count();
        BigDecimal hours = month.stream().map(AttendanceLog::getWorkingHours).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var balances = balanceRepo.findByEmployeeIdAndCompanyIdAndYear(employeeId, companyId, today.getYear()).stream()
                .map(b -> SelfServiceDto.LeaveBalanceItem.builder()
                        .leaveTypeId(b.getLeaveTypeId()).leaveTypeName(b.getLeaveTypeName())
                        .totalDays(b.getTotalDays()).usedDays(b.getUsedDays()).pendingDays(b.getPendingDays())
                        .remainingDays(b.getRemainingDays()).build())
                .toList();

        long myPending = requestRepo.countByEmployeeIdAndCompanyIdAndStatus(employeeId, companyId, LeaveRequest.LeaveStatus.PENDING);
        long approvals = identity.isHrAdmin()
                ? requestRepo.countByCompanyIdAndStatus(companyId, LeaveRequest.LeaveStatus.PENDING) - myPending
                : requestRepo.countPendingForManager(companyId, employeeId);

        var holidays = holidayRepo.findByCompanyIdAndDateBetweenOrderByDateAsc(companyId, today, today.plusYears(1)).stream()
                .filter(h -> h.getBranchId() == null || h.getBranchId().equals(job.getBranchId()))
                .limit(UPCOMING_HOLIDAYS)
                .map(h -> SelfServiceDto.HolidayItem.builder().id(h.getId()).name(h.getName()).date(h.getDate())
                        .holidayType(h.getHolidayType() != null ? h.getHolidayType().name() : null).build())
                .toList();

        Set<UUID> recipients = new LinkedHashSet<>();
        UUID sub = UserPrincipal.currentUserId();
        if (sub != null) recipients.add(sub);
        recipients.add(employeeId);
        long unread = notificationRepo.countVisibleUnread(recipients, companyId);

        return SelfServiceDto.DashboardResponse.builder()
                .employeeId(employeeId).firstName(firstName).lastName(lastName)
                .employeeCode(job.getEmployeeCode())
                .designationTitle(job.getDesignationTitle()).departmentName(job.getDepartmentName())
                .today(todayLog == null ? null : SelfServiceDto.TodayAttendance.builder()
                        .date(todayLog.getDate()).clockIn(todayLog.getClockIn()).clockOut(todayLog.getClockOut())
                        .workingHours(todayLog.getWorkingHours())
                        .status(todayLog.getStatus() != null ? todayLog.getStatus().name() : null).build())
                .month(SelfServiceDto.MonthAttendance.builder().year(today.getYear()).month(today.getMonthValue())
                        .presentDays(present).lateDays(late).totalHours(hours).build())
                .leaveBalances(balances)
                .pendingLeaveRequests(myPending)
                .pendingApprovals(Math.max(0, approvals))
                .upcomingHolidays(holidays)
                .unreadNotifications(unread)
                .build();
    }

    private static <E extends Enum<E>> E enumOrNull(Class<E> type, String v) {
        if (v == null) return null;
        try { return Enum.valueOf(type, v); } catch (IllegalArgumentException e) { return null; }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private static UUID companyId() {
        return UUID.fromString(TenantContext.requireTenantId());
    }
}
