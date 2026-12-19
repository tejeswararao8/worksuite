package com.platform.hr.approvals;

import com.platform.api.PlatformException;
import com.platform.security.EmployeeIdentityService;
import com.platform.security.user.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the manager approval workflow rules enforced by EmployeeIdentityService.
 *
 * Covers:
 *  - HR_ADMIN can approve any employee's request (tenant-wide)
 *  - HR_MANAGER can approve any employee's request (tenant-wide)
 *  - MANAGER can approve only their direct reports
 *  - EMPLOYEE cannot approve anyone
 *  - Self-approval is always blocked regardless of role
 *  - hasAnyRole helper works correctly
 */
@ExtendWith(MockitoExtension.class)
class ManagerApprovalWorkflowTest {

    @Mock
    JdbcTemplate jdbc;

    @InjectMocks
    EmployeeIdentityService identityService;

    private static final UUID COMPANY_ID   = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID MANAGER_EMP  = UUID.randomUUID();
    private static final UUID DIRECT_REP   = UUID.randomUUID();
    private static final UUID OTHER_EMP    = UUID.randomUUID();

    // ── isHrAdmin ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("isHrAdmin → true when JWT has HR_ADMIN")
    void isHrAdmin_hrAdminRole_true() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("HR_ADMIN"));
            assert identityService.isHrAdmin();
        }
    }

    @Test
    @DisplayName("isHrAdmin → false when JWT has MANAGER only")
    void isHrAdmin_managerRole_false() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("MANAGER"));
            assert !identityService.isHrAdmin();
        }
    }

    // ── isHrManager ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("isHrManager → true when JWT has HR_MANAGER")
    void isHrManager_hrManagerRole_true() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("HR_MANAGER"));
            assert identityService.isHrManager();
        }
    }

    @Test
    @DisplayName("isHrManager → false when JWT has EMPLOYEE only")
    void isHrManager_employeeRole_false() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("EMPLOYEE"));
            assert !identityService.isHrManager();
        }
    }

    // ── hasAnyRole ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("hasAnyRole → true when user has one of the supplied roles")
    void hasAnyRole_matchFound_true() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("MANAGER", "EMPLOYEE"));
            assert identityService.hasAnyRole("HR_ADMIN", "MANAGER");
        }
    }

    @Test
    @DisplayName("hasAnyRole → false when user has none of the supplied roles")
    void hasAnyRole_noMatch_false() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("EMPLOYEE"));
            assert !identityService.hasAnyRole("HR_ADMIN", "HR_MANAGER", "MANAGER");
        }
    }

    // ── requireApproverFor — self-approval ────────────────────────────────────

    @Test
    @DisplayName("requireApproverFor → 403 when approver is the same employee (self-approval)")
    void requireApproverFor_selfApproval_throws() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("MANAGER"));
            up.when(UserPrincipal::currentUserId).thenReturn(MANAGER_EMP);
            up.when(UserPrincipal::currentCompanyId).thenReturn(COMPANY_ID);
            up.when(UserPrincipal::currentEmail).thenReturn("manager@test.com");

            // findCurrentEmployeeId resolves to MANAGER_EMP
            when(jdbc.query(anyString(), any(RowMapper.class),
                    eq(COMPANY_ID), eq(MANAGER_EMP), eq("manager@test.com"),
                    eq("manager@test.com"), eq(MANAGER_EMP)))
                    .thenReturn(List.of(MANAGER_EMP));

            assertThatThrownBy(() -> identityService.requireApproverFor(MANAGER_EMP))
                    .isInstanceOf(PlatformException.class)
                    .hasMessageContaining("cannot approve or reject your own request");
        }
    }

    // ── requireApproverFor — HR_ADMIN ─────────────────────────────────────────

    @Test
    @DisplayName("requireApproverFor → no exception for HR_ADMIN approving any employee")
    void requireApproverFor_hrAdmin_passes() {
        UUID adminEmp = UUID.randomUUID();
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("HR_ADMIN"));
            up.when(UserPrincipal::currentUserId).thenReturn(adminEmp);
            up.when(UserPrincipal::currentCompanyId).thenReturn(COMPANY_ID);
            up.when(UserPrincipal::currentEmail).thenReturn("admin@test.com");

            when(jdbc.query(anyString(), any(RowMapper.class),
                    any(), any(), any(), any(), any()))
                    .thenReturn(List.of(adminEmp));

            assertThatCode(() -> identityService.requireApproverFor(DIRECT_REP))
                    .doesNotThrowAnyException();
        }
    }

    // ── requireApproverFor — HR_MANAGER ──────────────────────────────────────

    @Test
    @DisplayName("requireApproverFor → no exception for HR_MANAGER approving any employee")
    void requireApproverFor_hrManager_passes() {
        UUID hrEmp = UUID.randomUUID();
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("HR_MANAGER"));
            up.when(UserPrincipal::currentUserId).thenReturn(hrEmp);
            up.when(UserPrincipal::currentCompanyId).thenReturn(COMPANY_ID);
            up.when(UserPrincipal::currentEmail).thenReturn("hr@test.com");

            when(jdbc.query(anyString(), any(RowMapper.class),
                    any(), any(), any(), any(), any()))
                    .thenReturn(List.of(hrEmp));

            assertThatCode(() -> identityService.requireApproverFor(DIRECT_REP))
                    .doesNotThrowAnyException();
        }
    }

    // ── requireApproverFor — MANAGER direct report ────────────────────────────

    @Test
    @DisplayName("requireApproverFor → no exception when MANAGER approves their direct report")
    void requireApproverFor_managerDirectReport_passes() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("MANAGER"));
            up.when(UserPrincipal::currentUserId).thenReturn(MANAGER_EMP);
            up.when(UserPrincipal::currentCompanyId).thenReturn(COMPANY_ID);
            up.when(UserPrincipal::currentEmail).thenReturn("manager@test.com");

            when(jdbc.query(anyString(), any(RowMapper.class),
                    eq(COMPANY_ID), eq(MANAGER_EMP), eq("manager@test.com"),
                    eq("manager@test.com"), eq(MANAGER_EMP)))
                    .thenReturn(List.of(MANAGER_EMP));

            // isManagerOf: DIRECT_REP.manager_id = MANAGER_EMP → count = 1
            when(jdbc.queryForObject(
                    contains("manager_id"),
                    eq(Integer.class),
                    eq(DIRECT_REP), eq(COMPANY_ID), eq(MANAGER_EMP)))
                    .thenReturn(1);

            assertThatCode(() -> identityService.requireApproverFor(DIRECT_REP))
                    .doesNotThrowAnyException();
        }
    }

    // ── requireApproverFor — MANAGER non-direct-report ───────────────────────

    @Test
    @DisplayName("requireApproverFor → 403 when MANAGER tries to approve non-direct-report")
    void requireApproverFor_managerNonDirectReport_throws() {
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("MANAGER"));
            up.when(UserPrincipal::currentUserId).thenReturn(MANAGER_EMP);
            up.when(UserPrincipal::currentCompanyId).thenReturn(COMPANY_ID);
            up.when(UserPrincipal::currentEmail).thenReturn("manager@test.com");

            when(jdbc.query(anyString(), any(RowMapper.class),
                    eq(COMPANY_ID), eq(MANAGER_EMP), eq("manager@test.com"),
                    eq("manager@test.com"), eq(MANAGER_EMP)))
                    .thenReturn(List.of(MANAGER_EMP));

            // isManagerOf: OTHER_EMP.manager_id ≠ MANAGER_EMP → count = 0
            when(jdbc.queryForObject(
                    contains("manager_id"),
                    eq(Integer.class),
                    eq(OTHER_EMP), eq(COMPANY_ID), eq(MANAGER_EMP)))
                    .thenReturn(0);

            assertThatThrownBy(() -> identityService.requireApproverFor(OTHER_EMP))
                    .isInstanceOf(PlatformException.class)
                    .hasMessageContaining("not authorised");
        }
    }

    // ── requireApproverFor — EMPLOYEE blocked ────────────────────────────────

    @Test
    @DisplayName("requireApproverFor → 403 when plain EMPLOYEE tries to approve")
    void requireApproverFor_employee_throws() {
        UUID empId = UUID.randomUUID();
        try (MockedStatic<UserPrincipal> up = mockStatic(UserPrincipal.class)) {
            up.when(UserPrincipal::currentRoles).thenReturn(Set.of("EMPLOYEE"));
            up.when(UserPrincipal::currentUserId).thenReturn(empId);
            up.when(UserPrincipal::currentCompanyId).thenReturn(COMPANY_ID);
            up.when(UserPrincipal::currentEmail).thenReturn("emp@test.com");

            when(jdbc.query(anyString(), any(RowMapper.class),
                    any(), any(), any(), any(), any()))
                    .thenReturn(List.of(empId));

            // isManagerOf: OTHER_EMP is not a direct report of empId
            when(jdbc.queryForObject(
                    contains("manager_id"),
                    eq(Integer.class),
                    eq(OTHER_EMP), eq(COMPANY_ID), eq(empId)))
                    .thenReturn(0);

            assertThatThrownBy(() -> identityService.requireApproverFor(OTHER_EMP))
                    .isInstanceOf(PlatformException.class)
                    .hasMessageContaining("not authorised");
        }
    }
}
