package com.platform.attendance.attendance.service;

import com.platform.attendance.attendance.dto.AttendanceLogDto;
import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.api.exception.PlatformException;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceLogRepository repo;

    @Transactional
    public AttendanceLogDto clockIn(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LocalDate today = LocalDate.now();

        repo.findByEmployeeIdAndDateAndCompanyId(employeeId, today, companyId).ifPresent(a -> {
            if (a.getClockIn() != null) throw PlatformException.conflict("Already clocked in today");
        });

        AttendanceLog log = AttendanceLog.builder()
                .employeeId(employeeId)
                .date(today)
                .clockIn(LocalTime.now())
                .status(AttendanceLog.AttendanceStatus.PRESENT)
                .source(AttendanceLog.AttendanceSource.WEB)
                .build();

        return toDto(repo.save(log));
    }

    @Transactional
    public AttendanceLogDto clockOut(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LocalDate today = LocalDate.now();

        AttendanceLog log = repo.findByEmployeeIdAndDateAndCompanyId(employeeId, today, companyId)
                .orElseThrow(() -> PlatformException.notFound("Attendance record — clock in first"));

        if (log.getClockIn() == null)  throw PlatformException.badRequest("Clock in first");
        if (log.getClockOut() != null) throw PlatformException.conflict("Already clocked out today");

        LocalTime clockOut = LocalTime.now();
        long minutes = ChronoUnit.MINUTES.between(log.getClockIn(), clockOut);
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        log.setClockOut(clockOut);
        log.setWorkingHours(hours);

        return toDto(repo.save(log));
    }

    public AttendanceLogDto getToday(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return repo.findByEmployeeIdAndDateAndCompanyId(employeeId, LocalDate.now(), companyId)
                .map(this::toDto)
                .orElse(null);
    }

    public List<AttendanceLogDto> getMonthly(UUID employeeId, int year, int month) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());
        return repo.findByEmployeeIdAndCompanyIdAndDateBetween(employeeId, companyId, from, to)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public AttendanceLogDto markManual(UUID employeeId, AttendanceLogDto dto) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());

        AttendanceLog log = repo.findByEmployeeIdAndDateAndCompanyId(employeeId, dto.getDate(), companyId)
                .orElse(AttendanceLog.builder().employeeId(employeeId).date(dto.getDate()).build());

        log.setClockIn(dto.getClockIn());
        log.setClockOut(dto.getClockOut());
        log.setStatus(dto.getStatus());
        log.setRemarks(dto.getRemarks());
        log.setSource(AttendanceLog.AttendanceSource.MANUAL);

        if (dto.getClockIn() != null && dto.getClockOut() != null) {
            long minutes = ChronoUnit.MINUTES.between(dto.getClockIn(), dto.getClockOut());
            log.setWorkingHours(BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
        }

        return toDto(repo.save(log));
    }

    private AttendanceLogDto toDto(AttendanceLog a) {
        return AttendanceLogDto.builder()
                .id(a.getId())
                .employeeId(a.getEmployeeId())
                .date(a.getDate())
                .clockIn(a.getClockIn())
                .clockOut(a.getClockOut())
                .workingHours(a.getWorkingHours())
                .status(a.getStatus())
                .isLate(a.getIsLate())
                .lateMinutes(a.getLateMinutes())
                .shiftId(a.getShiftId())
                .remarks(a.getRemarks())
                .source(a.getSource())
                .build();
    }
}
