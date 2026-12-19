package com.platform.leave.carryforward.service;

import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CarryForwardServiceTest {

    static final UUID TENANT_A = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID TENANT_B = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID EMP_A    = UUID.randomUUID();
    static final UUID EMP_B    = UUID.randomUUID();
    static final UUID TYPE_A   = UUID.randomUUID();
    static final UUID TYPE_B   = UUID.randomUUID();

    LeaveBalanceRepository balanceRepo  = mock(LeaveBalanceRepository.class);
    LeaveTypeRepository    leaveTypeRepo = mock(LeaveTypeRepository.class);
    JdbcTemplate           jdbc         = mock(JdbcTemplate.class);

    CarryForwardService service = new CarryForwardService(balanceRepo, leaveTypeRepo, jdbc);

    LeaveBalance balanceA;
    LeaveBalance balanceB;
    LeaveType    typeA;
    LeaveType    typeB;

    @BeforeEach
    void setUp() {
        typeA = LeaveType.builder().name("Annual").code("AL").defaultDaysPerYear(21)
                .isCarryForwardAllowed(true).maxCarryForwardDays(5).build();
        typeA.setId(TYPE_A);
        typeA.setCompanyId(TENANT_A);

        typeB = LeaveType.builder().name("Annual").code("AL").defaultDaysPerYear(21)
                .isCarryForwardAllowed(true).maxCarryForwardDays(5).build();
        typeB.setId(TYPE_B);
        typeB.setCompanyId(TENANT_B);

        balanceA = LeaveBalance.builder()
                .employeeId(EMP_A).leaveTypeId(TYPE_A).leaveTypeName("Annual")
                .year(2025).totalDays(21.0).usedDays(16.0).pendingDays(0.0).carriedForwardDays(0.0)
                .build();
        balanceA.setCompanyId(TENANT_A);

        balanceB = LeaveBalance.builder()
                .employeeId(EMP_B).leaveTypeId(TYPE_B).leaveTypeName("Annual")
                .year(2025).totalDays(21.0).usedDays(10.0).pendingDays(0.0).carriedForwardDays(0.0)
                .build();
        balanceB.setCompanyId(TENANT_B);

        when(balanceRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    // ── Tenant isolation ─────────────────────────────────────────────────────

    @Test
    void runForCompany_onlyQueriesBalancesForThatTenant() {
        when(balanceRepo.findByCompanyIdAndYear(TENANT_A, 2025)).thenReturn(List.of(balanceA));
        when(leaveTypeRepo.findByIdAndCompanyId(TYPE_A, TENANT_A)).thenReturn(Optional.of(typeA));
        when(balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(EMP_A, TYPE_A, TENANT_A, 2026))
                .thenReturn(Optional.empty());

        service.runForCompany(TENANT_A, 2025);

        // Must never query tenant B's balances
        verify(balanceRepo, never()).findByCompanyIdAndYear(eq(TENANT_B), anyInt());
        // Must never call findAll()
        verify(balanceRepo, never()).findAll();
    }

    @Test
    void runForCompany_tenantBDoesNotSeeOrModifyTenantABalances() {
        when(balanceRepo.findByCompanyIdAndYear(TENANT_B, 2025)).thenReturn(List.of(balanceB));
        when(leaveTypeRepo.findByIdAndCompanyId(TYPE_B, TENANT_B)).thenReturn(Optional.of(typeB));
        when(balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(EMP_B, TYPE_B, TENANT_B, 2026))
                .thenReturn(Optional.empty());

        service.runForCompany(TENANT_B, 2025);

        // Tenant A's employee must never be touched
        verify(balanceRepo, never()).findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                eq(EMP_A), any(), any(), anyInt());
    }

    // ── Carry-forward business logic ─────────────────────────────────────────

    @Test
    void runForCompany_carriesForwardRemainingUpToMax() {
        // remaining = 21 - 16 = 5, max = 5 → carry 5
        when(balanceRepo.findByCompanyIdAndYear(TENANT_A, 2025)).thenReturn(List.of(balanceA));
        when(leaveTypeRepo.findByIdAndCompanyId(TYPE_A, TENANT_A)).thenReturn(Optional.of(typeA));
        when(balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(EMP_A, TYPE_A, TENANT_A, 2026))
                .thenReturn(Optional.empty());

        service.runForCompany(TENANT_A, 2025);

        verify(balanceRepo).save(argThat(b ->
                b.getCarriedForwardDays() == 5.0 &&
                b.getTotalDays() == 26.0 &&   // 21 default + 5 carried
                b.getYear() == 2026 &&
                TENANT_A.equals(b.getCompanyId())));
    }

    @Test
    void runForCompany_doesNotCarryForwardWhenRemainingIsZero() {
        balanceA.setUsedDays(21.0); // remaining = 0
        when(balanceRepo.findByCompanyIdAndYear(TENANT_A, 2025)).thenReturn(List.of(balanceA));
        when(leaveTypeRepo.findByIdAndCompanyId(TYPE_A, TENANT_A)).thenReturn(Optional.of(typeA));

        service.runForCompany(TENANT_A, 2025);

        verify(balanceRepo, never()).save(any());
    }

    @Test
    void runForCompany_skipsTypeWithCarryForwardDisabled() {
        typeA.setIsCarryForwardAllowed(false);
        when(balanceRepo.findByCompanyIdAndYear(TENANT_A, 2025)).thenReturn(List.of(balanceA));
        when(leaveTypeRepo.findByIdAndCompanyId(TYPE_A, TENANT_A)).thenReturn(Optional.of(typeA));

        service.runForCompany(TENANT_A, 2025);

        verify(balanceRepo, never()).save(any());
    }

    @Test
    void runForCompany_capsCarryForwardAtMax() {
        // remaining = 21 - 10 = 11, max = 5 → carry only 5
        balanceA.setUsedDays(10.0);
        when(balanceRepo.findByCompanyIdAndYear(TENANT_A, 2025)).thenReturn(List.of(balanceA));
        when(leaveTypeRepo.findByIdAndCompanyId(TYPE_A, TENANT_A)).thenReturn(Optional.of(typeA));
        when(balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(EMP_A, TYPE_A, TENANT_A, 2026))
                .thenReturn(Optional.empty());

        service.runForCompany(TENANT_A, 2025);

        verify(balanceRepo).save(argThat(b -> b.getCarriedForwardDays() == 5.0));
    }

    @Test
    void runForCompany_addsCarryForwardToExistingNewYearBalance() {
        balanceA.setUsedDays(16.0); // remaining = 5
        LeaveBalance existing2026 = LeaveBalance.builder()
                .employeeId(EMP_A).leaveTypeId(TYPE_A).leaveTypeName("Annual")
                .year(2026).totalDays(21.0).usedDays(0.0).pendingDays(0.0).carriedForwardDays(0.0)
                .build();
        existing2026.setCompanyId(TENANT_A);

        when(balanceRepo.findByCompanyIdAndYear(TENANT_A, 2025)).thenReturn(List.of(balanceA));
        when(leaveTypeRepo.findByIdAndCompanyId(TYPE_A, TENANT_A)).thenReturn(Optional.of(typeA));
        when(balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(EMP_A, TYPE_A, TENANT_A, 2026))
                .thenReturn(Optional.of(existing2026));

        service.runForCompany(TENANT_A, 2025);

        verify(balanceRepo).save(argThat(b ->
                b.getCarriedForwardDays() == 5.0 &&
                b.getTotalDays() == 26.0));
    }

    // ── Scheduler uses per-tenant iteration ──────────────────────────────────

    @Test
    void scheduler_iteratesEachTenantIndependently_neverCallsFindAll() {
        when(jdbc.queryForList(anyString(), eq(UUID.class)))
                .thenReturn(List.of(TENANT_A, TENANT_B));
        when(balanceRepo.findByCompanyIdAndYear(eq(TENANT_A), anyInt())).thenReturn(List.of());
        when(balanceRepo.findByCompanyIdAndYear(eq(TENANT_B), anyInt())).thenReturn(List.of());

        service.runYearEndCarryForward();

        verify(balanceRepo, never()).findAll();
        verify(balanceRepo).findByCompanyIdAndYear(eq(TENANT_A), anyInt());
        verify(balanceRepo).findByCompanyIdAndYear(eq(TENANT_B), anyInt());
    }
}
