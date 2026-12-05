package com.platform.attendance;

import com.platform.api.PlatformException;
import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.attendance.attendance.service.AttendanceService;
import com.platform.attendance.regularization.dto.RegularizationDto;
import com.platform.attendance.regularization.entity.Regularization;
import com.platform.attendance.regularization.repository.RegularizationRepository;
import com.platform.attendance.regularization.service.RegularizationService;
import com.platform.notification.NotificationService;
import com.platform.security.EmployeeIdentityService;
import com.platform.tenancy.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AttendanceWorkflowTest {

    static final UUID COMPANY = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID EMP = UUID.randomUUID();
    static final UUID MANAGER = UUID.randomUUID();

    AttendanceLogRepository logs = mock(AttendanceLogRepository.class);
    RegularizationRepository regs = mock(RegularizationRepository.class);
    EmployeeIdentityService identity = mock(EmployeeIdentityService.class);
    NotificationService notifications = mock(NotificationService.class);

    AttendanceService attendance = new AttendanceService(logs);
    RegularizationService corrections = new RegularizationService(regs, logs, identity, notifications);

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(COMPANY.toString());
        when(logs.save(any())).thenAnswer(i -> i.getArgument(0));
        when(logs.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        when(regs.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    // ---- clock in / out

    @Test
    void clockIn_twice_is409() {
        AttendanceLog existing = AttendanceLog.builder().employeeId(EMP).date(LocalDate.now()).clockIn(LocalTime.of(9, 0)).build();
        when(logs.findByEmployeeIdAndDateAndCompanyId(eq(EMP), any(), eq(COMPANY))).thenReturn(Optional.of(existing));
        assertThatThrownBy(() -> attendance.clockIn(EMP))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void clockIn_reusesExistingRowWithoutClockIn() {
        AttendanceLog marked = AttendanceLog.builder().employeeId(EMP).date(LocalDate.now())
                .status(AttendanceLog.AttendanceStatus.ABSENT).build();
        marked.setId(UUID.randomUUID());
        when(logs.findByEmployeeIdAndDateAndCompanyId(eq(EMP), any(), eq(COMPANY))).thenReturn(Optional.of(marked));
        var out = attendance.clockIn(EMP);
        assertThat(out.getId()).isEqualTo(marked.getId());
        assertThat(out.getStatus()).isEqualTo(AttendanceLog.AttendanceStatus.PRESENT);
        assertThat(out.getClockIn()).isNotNull();
    }

    @Test
    void clockOut_withoutClockIn_is400() {
        when(logs.findByEmployeeIdAndDateAndCompanyId(eq(EMP), any(), eq(COMPANY))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> attendance.clockOut(EMP)).hasMessageContaining("not clocked in");
    }

    @Test
    void monthly_rejectsInvalidMonth() {
        assertThatThrownBy(() -> attendance.getMonthly(EMP, 2026, 13)).hasMessageContaining("Month");
    }

    @Test
    void hoursBetween_roundsToTwoDecimals() {
        assertThat(AttendanceService.hoursBetween(LocalTime.of(9, 0), LocalTime.of(17, 20))).isEqualByComparingTo(new BigDecimal("8.33"));
    }

    // ---- corrections

    private static RegularizationDto request(LocalDate date, LocalTime in, LocalTime out) {
        return RegularizationDto.builder().date(date).requestedClockIn(in).requestedClockOut(out).reason("forgot").build();
    }

    @Test
    void correction_futureDate_is400() {
        assertThatThrownBy(() -> corrections.apply(EMP, request(LocalDate.now().plusDays(1), LocalTime.of(9, 0), null)))
                .hasMessageContaining("future");
    }

    @Test
    void correction_duplicatePending_is409() {
        when(regs.existsByEmployeeIdAndCompanyIdAndDateAndStatus(eq(EMP), eq(COMPANY), any(), eq(Regularization.RegularizationStatus.PENDING)))
                .thenReturn(true);
        assertThatThrownBy(() -> corrections.apply(EMP, request(LocalDate.now().minusDays(1), LocalTime.of(9, 0), null)))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void correction_approveByUnauthorised_isForbidden_andAttendanceUntouched() {
        Regularization reg = Regularization.builder().employeeId(EMP).date(LocalDate.now().minusDays(1))
                .requestedClockIn(LocalTime.of(9, 0)).reason("x").status(Regularization.RegularizationStatus.PENDING).build();
        reg.setId(UUID.randomUUID());
        when(regs.findByIdAndCompanyId(reg.getId(), COMPANY)).thenReturn(Optional.of(reg));
        doThrow(PlatformException.forbidden("no")).when(identity).requireApproverFor(EMP);

        assertThatThrownBy(() -> corrections.approve(reg.getId(), UUID.randomUUID(), null)).isInstanceOf(PlatformException.class);
        verify(logs, never()).save(any());
        assertThat(reg.getStatus()).isEqualTo(Regularization.RegularizationStatus.PENDING);
    }

    @Test
    void correction_approve_createsMissingAttendanceRow_andKeepsAudit() {
        LocalDate day = LocalDate.now().minusDays(2);
        Regularization reg = Regularization.builder().employeeId(EMP).date(day)
                .requestedClockIn(LocalTime.of(9, 0)).requestedClockOut(LocalTime.of(18, 0))
                .reason("x").status(Regularization.RegularizationStatus.PENDING).build();
        reg.setId(UUID.randomUUID());
        when(regs.findByIdAndCompanyId(reg.getId(), COMPANY)).thenReturn(Optional.of(reg));
        when(logs.findByEmployeeIdAndDateAndCompanyId(EMP, day, COMPANY)).thenReturn(Optional.empty());

        var out = corrections.approve(reg.getId(), MANAGER, "ok");

        assertThat(out.getStatus()).isEqualTo(Regularization.RegularizationStatus.APPROVED);
        assertThat(out.getApprovedBy()).isEqualTo(MANAGER);
        assertThat(out.getReviewedAt()).isNotNull();
        verify(logs).save(argThat(l -> l.getDate().equals(day) && l.getWorkingHours().compareTo(new BigDecimal("9.00")) == 0
                && l.getSource() == AttendanceLog.AttendanceSource.MANUAL));
    }

    @Test
    void correction_decidedTwice_is409() {
        Regularization reg = Regularization.builder().employeeId(EMP).date(LocalDate.now().minusDays(1))
                .reason("x").status(Regularization.RegularizationStatus.APPROVED).build();
        reg.setId(UUID.randomUUID());
        when(regs.findByIdAndCompanyId(reg.getId(), COMPANY)).thenReturn(Optional.of(reg));
        assertThatThrownBy(() -> corrections.reject(reg.getId(), MANAGER, "late"))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.CONFLICT);
    }
}
