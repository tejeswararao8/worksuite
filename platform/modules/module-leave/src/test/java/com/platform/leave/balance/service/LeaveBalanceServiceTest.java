package com.platform.leave.balance.service;

import com.platform.leave.balance.dto.LeaveBalanceDto;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceAdjustmentRepository;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.tenancy.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LeaveBalanceServiceTest {

    static final UUID TENANT_A = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID TENANT_B = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID EMP      = UUID.randomUUID();
    static final int  THIS_YEAR = LocalDate.now().getYear();

    LeaveBalanceRepository           repo           = mock(LeaveBalanceRepository.class);
    LeaveTypeRepository              leaveTypeRepo  = mock(LeaveTypeRepository.class);
    LeaveBalanceAdjustmentRepository adjustmentRepo = mock(LeaveBalanceAdjustmentRepository.class);

    LeaveBalanceService service = new LeaveBalanceService(repo, leaveTypeRepo, adjustmentRepo);

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(TENANT_A.toString());
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    private LeaveBalance balance(UUID companyId, int year, String typeName, double total) {
        LeaveBalance b = LeaveBalance.builder()
                .employeeId(EMP).leaveTypeId(UUID.randomUUID()).leaveTypeName(typeName)
                .year(year).totalDays(total).usedDays(0.0).pendingDays(0.0).carriedForwardDays(0.0)
                .build();
        b.setCompanyId(companyId);
        return b;
    }

    // ── getMyBalance queries current year and correct tenant ─────────────────

    @Test
    void getMyBalance_queriesCurrentYearAndTenantFromContext() {
        LeaveBalance annual = balance(TENANT_A, THIS_YEAR, "Annual Leave", 21.0);
        when(repo.findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR))
                .thenReturn(List.of(annual));

        List<LeaveBalanceDto> result = service.getMyBalance(EMP);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLeaveTypeName()).isEqualTo("Annual Leave");
        assertThat(result.get(0).getTotalDays()).isEqualTo(21.0);
        // Verify the exact parameters passed to the repository
        verify(repo).findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR);
    }

    @Test
    void getMyBalance_returnsEmpty_whenOnlyPreviousYearBalancesExist() {
        // This is the root cause of the original bug: balances seeded for 2025
        // are invisible when the service queries for 2026.
        when(repo.findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR))
                .thenReturn(List.of()); // no 2026 rows
        // 2025 rows exist but are never queried
        when(repo.findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR - 1))
                .thenReturn(List.of(balance(TENANT_A, THIS_YEAR - 1, "Annual Leave", 21.0)));

        List<LeaveBalanceDto> result = service.getMyBalance(EMP);

        assertThat(result).isEmpty();
        // Confirm only the current year was queried
        verify(repo, never()).findByEmployeeIdAndCompanyIdAndYear(eq(EMP), eq(TENANT_A), eq(THIS_YEAR - 1));
    }

    // ── Tenant isolation ─────────────────────────────────────────────────────

    @Test
    void getMyBalance_neverReturnsTenantBBalances() {
        // TenantContext is set to TENANT_A; TENANT_B balances must never appear
        when(repo.findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR))
                .thenReturn(List.of(balance(TENANT_A, THIS_YEAR, "Annual Leave", 21.0)));

        List<LeaveBalanceDto> result = service.getMyBalance(EMP);

        assertThat(result).hasSize(1);
        // TENANT_B was never queried
        verify(repo, never()).findByEmployeeIdAndCompanyIdAndYear(eq(EMP), eq(TENANT_B), anyInt());
    }

    @Test
    void getMyBalance_usesCompanyIdFromTenantContext_notFromParameter() {
        // Even if an employee somehow exists in two tenants, only the JWT tenant is queried
        when(repo.findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR))
                .thenReturn(List.of());

        service.getMyBalance(EMP);

        verify(repo).findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR);
        verify(repo, never()).findByEmployeeIdAndCompanyIdAndYear(eq(EMP), eq(TENANT_B), anyInt());
    }

    // ── remainingDays calculation ─────────────────────────────────────────────

    @Test
    void getMyBalance_remainingDays_isTotal_minus_used_minus_pending() {
        LeaveBalance b = balance(TENANT_A, THIS_YEAR, "Annual Leave", 21.0);
        b.setUsedDays(5.0);
        b.setPendingDays(3.0);
        when(repo.findByEmployeeIdAndCompanyIdAndYear(EMP, TENANT_A, THIS_YEAR))
                .thenReturn(List.of(b));

        List<LeaveBalanceDto> result = service.getMyBalance(EMP);

        assertThat(result.get(0).getRemainingDays()).isEqualTo(13.0); // 21 - 5 - 3
    }
}
