package com.platform.timesheet.log.service;

import com.platform.api.PlatformException;
import com.platform.timesheet.log.dto.TimesheetLogDto;
import com.platform.timesheet.log.entity.TimesheetLog;
import com.platform.timesheet.log.entity.TimesheetLog.LogStatus;
import com.platform.timesheet.log.repository.TimesheetLogRepository;
import com.platform.tenancy.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TimesheetLogServiceTest {

    static final UUID COMPANY  = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID OWNER    = UUID.randomUUID();
    static final UUID STRANGER = UUID.randomUUID();

    TimesheetLogRepository repository = mock(TimesheetLogRepository.class);
    TimesheetLogService    service    = new TimesheetLogService(repository);

    TimesheetLog draftLog;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(COMPANY.toString());
        draftLog = TimesheetLog.builder()
                .employeeId(OWNER)
                .logDate(LocalDate.of(2026, 6, 1))
                .hoursLogged(8.0)
                .workType(TimesheetLog.WorkType.REGULAR)
                .status(LogStatus.DRAFT)
                .build();
        draftLog.setId(UUID.randomUUID());
        draftLog.setCompanyId(COMPANY);
        when(repository.findByIdAndCompanyId(draftLog.getId(), COMPANY)).thenReturn(Optional.of(draftLog));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    // ── log() — employeeId comes from JWT, not body ───────────────────────────

    @Test
    void log_setsEmployeeIdFromParameter_notFromBody() {
        TimesheetLogDto.CreateRequest req = new TimesheetLogDto.CreateRequest();
        req.setLogDate(LocalDate.of(2026, 6, 2));
        req.setHoursLogged(7.5);

        service.log(OWNER, req);

        verify(repository).save(argThat(t -> OWNER.equals(t.getEmployeeId())));
    }

    // ── submit() ownership ────────────────────────────────────────────────────

    @Test
    void submit_byOwner_succeeds() {
        TimesheetLogDto.Response r = service.submit(draftLog.getId(), OWNER);
        assertThat(r.getStatus()).isEqualTo(LogStatus.SUBMITTED);
    }

    @Test
    void submit_byStranger_isForbidden() {
        assertThatThrownBy(() -> service.submit(draftLog.getId(), STRANGER))
                .isInstanceOf(PlatformException.class)
                .extracting(e -> ((PlatformException) e).getStatus())
                .isEqualTo(HttpStatus.FORBIDDEN);
        verify(repository, never()).save(any());
    }

    @Test
    void submit_alreadySubmitted_isBadRequest() {
        draftLog.setStatus(LogStatus.SUBMITTED);
        assertThatThrownBy(() -> service.submit(draftLog.getId(), OWNER))
                .isInstanceOf(PlatformException.class)
                .extracting(e -> ((PlatformException) e).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ── delete() ownership ────────────────────────────────────────────────────

    @Test
    void delete_byOwner_softDeletesLog() {
        service.delete(draftLog.getId(), OWNER);
        verify(repository).save(argThat(t -> Boolean.FALSE.equals(t.getIsActive())));
    }

    @Test
    void delete_byStranger_isForbidden() {
        assertThatThrownBy(() -> service.delete(draftLog.getId(), STRANGER))
                .isInstanceOf(PlatformException.class)
                .extracting(e -> ((PlatformException) e).getStatus())
                .isEqualTo(HttpStatus.FORBIDDEN);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_submittedLog_isBadRequest() {
        draftLog.setStatus(LogStatus.SUBMITTED);
        assertThatThrownBy(() -> service.delete(draftLog.getId(), OWNER))
                .isInstanceOf(PlatformException.class)
                .extracting(e -> ((PlatformException) e).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ── Cross-employee submission via log() is impossible ────────────────────

    @Test
    void log_cannotBeCalledWithAnotherEmployeeId_becauseControllerInjectsFromJwt() {
        // This test documents the contract: the service accepts employeeId as a parameter
        // that the controller always resolves from @CurrentEmployee (JWT), never from the body.
        // If a caller passes STRANGER here, the log is created for STRANGER — but the
        // controller layer prevents that by injecting the authenticated employee's ID.
        // The service itself trusts the parameter; the controller is the enforcement point.
        TimesheetLogDto.CreateRequest req = new TimesheetLogDto.CreateRequest();
        req.setLogDate(LocalDate.of(2026, 6, 3));
        req.setHoursLogged(4.0);

        service.log(STRANGER, req);

        verify(repository).save(argThat(t -> STRANGER.equals(t.getEmployeeId())));
        // The controller test (integration) would verify the JWT injection prevents this.
    }
}
