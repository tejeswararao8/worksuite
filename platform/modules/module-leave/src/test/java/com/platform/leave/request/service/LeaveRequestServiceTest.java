package com.platform.leave.request.service;

import com.platform.api.PlatformException;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.leave.request.dto.LeaveRequestDto;
import com.platform.leave.request.entity.LeaveRequest;
import com.platform.leave.request.repository.LeaveRequestRepository;
import com.platform.notification.NotificationService;
import com.platform.security.EmployeeIdentityService;
import com.platform.tenancy.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LeaveRequestServiceTest {

    static final UUID COMPANY = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID EMP = UUID.randomUUID();
    static final UUID MANAGER = UUID.randomUUID();
    static final UUID TYPE = UUID.randomUUID();

    LeaveRequestRepository requests = mock(LeaveRequestRepository.class);
    LeaveBalanceRepository balances = mock(LeaveBalanceRepository.class);
    LeaveTypeRepository types = mock(LeaveTypeRepository.class);
    EmployeeIdentityService identity = mock(EmployeeIdentityService.class);
    NotificationService notifications = mock(NotificationService.class);
    LeaveRequestService service = new LeaveRequestService(requests, balances, types, identity, notifications);

    LeaveBalance balance;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(COMPANY.toString());
        LeaveType type = LeaveType.builder().name("Annual Leave").code("AL").defaultDaysPerYear(30).build();
        type.setId(TYPE);
        when(types.findByIdAndCompanyId(TYPE, COMPANY)).thenReturn(Optional.of(type));
        balance = LeaveBalance.builder().employeeId(EMP).leaveTypeId(TYPE).year(2026)
                .totalDays(10.0).usedDays(0.0).pendingDays(0.0).carriedForwardDays(0.0).build();
        when(balances.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(eq(EMP), eq(TYPE), eq(COMPANY), anyInt()))
                .thenReturn(Optional.of(balance));
        when(requests.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    private static LeaveRequestDto dto(String start, String end, LeaveRequest.Session session) {
        return LeaveRequestDto.builder().leaveTypeId(TYPE)
                .startDate(LocalDate.parse(start)).endDate(LocalDate.parse(end)).session(session).reason("r").build();
    }

    private static LeaveRequest pending(UUID employee) {
        LeaveRequest r = LeaveRequest.builder().employeeId(employee).leaveTypeId(TYPE).leaveTypeName("Annual Leave")
                .startDate(LocalDate.parse("2026-12-14")).endDate(LocalDate.parse("2026-12-16"))
                .numberOfDays(3.0).status(LeaveRequest.LeaveStatus.PENDING).build();
        r.setId(UUID.randomUUID());
        return r;
    }

    // ---- existing business rule: inclusive calendar days, weekends and holidays counted

    @Test
    void calculateDays_countsInclusiveCalendarDaysIncludingWeekends() {
        // Fri 2026-12-11 .. Mon 2026-12-14 = 4 calendar days (Sat/Sun included)
        assertThat(LeaveRequestService.calculateDays(LocalDate.parse("2026-12-11"), LocalDate.parse("2026-12-14"),
                LeaveRequest.Session.FULL_DAY)).isEqualTo(4.0);
        assertThat(LeaveRequestService.calculateDays(LocalDate.parse("2026-12-11"), LocalDate.parse("2026-12-11"), null))
                .isEqualTo(1.0);
    }

    @Test
    void calculateDays_halfDayIsHalf() {
        assertThat(LeaveRequestService.calculateDays(LocalDate.parse("2026-12-11"), LocalDate.parse("2026-12-11"),
                LeaveRequest.Session.FIRST_HALF)).isEqualTo(0.5);
    }

    // ---- apply

    @Test
    void apply_reservesPendingDays() {
        LeaveRequestDto out = service.apply(EMP, dto("2026-12-14", "2026-12-16", null));
        assertThat(out.getNumberOfDays()).isEqualTo(3.0);
        assertThat(out.getStatus()).isEqualTo(LeaveRequest.LeaveStatus.PENDING);
        assertThat(balance.getPendingDays()).isEqualTo(3.0);
    }

    @Test
    void apply_rejectsOverlapWith409() {
        when(requests.countOverlapping(eq(COMPANY), eq(EMP), any(), any(), any())).thenReturn(1L);
        assertThatThrownBy(() -> service.apply(EMP, dto("2026-12-14", "2026-12-16", null)))
                .isInstanceOf(PlatformException.class)
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.CONFLICT);
        verify(balances, never()).save(any());
    }

    @Test
    void apply_rejectsEndBeforeStart() {
        assertThatThrownBy(() -> service.apply(EMP, dto("2026-12-16", "2026-12-14", null)))
                .hasMessageContaining("End date cannot be before start date");
    }

    @Test
    void apply_rejectsInsufficientBalance() {
        assertThatThrownBy(() -> service.apply(EMP, dto("2026-12-01", "2026-12-20", null)))
                .hasMessageContaining("Insufficient leave balance");
        assertThat(balance.getPendingDays()).isZero();
    }

    @Test
    void apply_rejectsInactiveType() {
        LeaveType inactive = LeaveType.builder().name("Old").code("OLD").defaultDaysPerYear(1).build();
        inactive.setId(TYPE);
        inactive.setIsActive(false);
        when(types.findByIdAndCompanyId(TYPE, COMPANY)).thenReturn(Optional.of(inactive));
        assertThatThrownBy(() -> service.apply(EMP, dto("2026-12-14", "2026-12-14", null)))
                .hasMessageContaining("no longer available");
    }

    // ---- approval authorization (critical security fix)

    @Test
    void approve_byUnauthorisedUser_isForbidden_andBalanceUntouched() {
        LeaveRequest req = pending(EMP);
        when(requests.findByIdAndCompanyId(req.getId(), COMPANY)).thenReturn(Optional.of(req));
        doThrow(PlatformException.forbidden("no")).when(identity).requireApproverFor(EMP);

        assertThatThrownBy(() -> service.approve(req.getId(), UUID.randomUUID()))
                .isInstanceOf(PlatformException.class)
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(req.getStatus()).isEqualTo(LeaveRequest.LeaveStatus.PENDING);
        verify(balances, never()).save(any());
        verify(requests, never()).save(any());
    }

    @Test
    void approve_byManager_movesPendingToUsed() {
        LeaveRequest req = pending(EMP);
        balance.setPendingDays(3.0);
        when(requests.findByIdAndCompanyId(req.getId(), COMPANY)).thenReturn(Optional.of(req));

        LeaveRequestDto out = service.approve(req.getId(), MANAGER);

        assertThat(out.getStatus()).isEqualTo(LeaveRequest.LeaveStatus.APPROVED);
        assertThat(out.getApprovedBy()).isEqualTo(MANAGER);
        assertThat(balance.getPendingDays()).isZero();
        assertThat(balance.getUsedDays()).isEqualTo(3.0);
        verify(identity).requireApproverFor(EMP);
    }

    @Test
    void reject_requiresReason() {
        LeaveRequest req = pending(EMP);
        when(requests.findByIdAndCompanyId(req.getId(), COMPANY)).thenReturn(Optional.of(req));
        assertThatThrownBy(() -> service.reject(req.getId(), MANAGER, " "))
                .hasMessageContaining("rejection reason is required");
    }

    @Test
    void pendingApprovals_nonHr_onlySeesDirectReports() {
        Page<LeaveRequest> page = new PageImpl<>(List.of(pending(EMP)));
        when(identity.isHrAdmin()).thenReturn(false);
        when(requests.findPendingForManager(eq(COMPANY), eq(MANAGER), any())).thenReturn(page);

        assertThat(service.getPendingApprovals(MANAGER, PageRequest.of(0, 20)).getContent()).hasSize(1);
        verify(requests, never()).findByCompanyIdAndStatus(any(), any(), any());
    }

    @Test
    void pendingApprovals_hr_seesTenant() {
        when(identity.isHrAdmin()).thenReturn(true);
        when(requests.findByCompanyIdAndStatus(eq(COMPANY), eq(LeaveRequest.LeaveStatus.PENDING), any()))
                .thenReturn(new PageImpl<>(List.of()));
        service.getPendingApprovals(MANAGER, PageRequest.of(0, 20));
        verify(requests, never()).findPendingForManager(any(), any(), any());
    }

    // ---- ownership

    @Test
    void cancel_otherEmployeesRequest_isForbidden() {
        LeaveRequest req = pending(EMP);
        when(requests.findByIdAndCompanyId(req.getId(), COMPANY)).thenReturn(Optional.of(req));
        assertThatThrownBy(() -> service.cancel(req.getId(), UUID.randomUUID()))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void update_releasesOldReservationAndReservesNew() {
        LeaveRequest req = pending(EMP);
        balance.setPendingDays(3.0);
        when(requests.findByIdAndCompanyId(req.getId(), COMPANY)).thenReturn(Optional.of(req));

        LeaveRequestDto out = service.update(req.getId(), EMP, dto("2026-12-14", "2026-12-18", null));

        assertThat(out.getNumberOfDays()).isEqualTo(5.0);
        assertThat(balance.getPendingDays()).isEqualTo(5.0);
    }

    @Test
    void getById_otherEmployee_checksApproverRights() {
        LeaveRequest req = pending(EMP);
        when(requests.findByIdAndCompanyId(req.getId(), COMPANY)).thenReturn(Optional.of(req));
        UUID stranger = UUID.randomUUID();
        doThrow(PlatformException.forbidden("no")).when(identity).requireApproverFor(EMP);
        assertThatThrownBy(() -> service.getById(req.getId(), stranger)).isInstanceOf(PlatformException.class);
        // the owner is never checked
        reset(identity);
        assertThat(service.getById(req.getId(), EMP).getId()).isEqualTo(req.getId());
        verifyNoInteractions(identity);
    }
}
