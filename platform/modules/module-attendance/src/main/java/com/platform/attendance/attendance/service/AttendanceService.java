package com.platform.attendance.attendance.service;

import com.platform.api.PagedResponse;
import com.platform.attendance.attendance.dto.AttendanceLogDto;
import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.api.PlatformException;
import com.platform.tenancy.TenantContext;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private static final int MAX_HISTORY_DAYS = 366;

    private final AttendanceLogRepository repo;

    @Transactional
    public AttendanceLogDto clockIn(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LocalDate today = LocalDate.now();

        // Reuse a row that already exists for today (for example one marked by HR without a clock-in time)
        // instead of inserting a second row, which would violate the (employee_id, date, company_id) unique key.
        AttendanceLog log = repo.findByEmployeeIdAndDateAndCompanyId(employeeId, today, companyId)
                .orElseGet(() -> AttendanceLog.builder().employeeId(employeeId).date(today).build());
        if (log.getClockIn() != null) throw PlatformException.conflict("Already clocked in today");

        log.setClockIn(LocalTime.now().truncatedTo(ChronoUnit.SECONDS));
        log.setStatus(AttendanceLog.AttendanceStatus.PRESENT);
        log.setSource(AttendanceLog.AttendanceSource.WEB);
        try {
            return toDto(repo.saveAndFlush(log));
        } catch (DataIntegrityViolationException e) {
            // Two clock-in requests raced; the unique key rejected the second one.
            throw PlatformException.conflict("Already clocked in today");
        }
    }

    @Transactional
    public AttendanceLogDto clockOut(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LocalDate today = LocalDate.now();
        AttendanceLog log = repo.findByEmployeeIdAndDateAndCompanyId(employeeId, today, companyId)
                .orElseThrow(() -> PlatformException.badRequest("You have not clocked in today"));
        if (log.getClockIn() == null)  throw PlatformException.badRequest("You have not clocked in today");
        if (log.getClockOut() != null) throw PlatformException.conflict("Already clocked out today");

        LocalTime clockOut = LocalTime.now().truncatedTo(ChronoUnit.SECONDS);
        if (clockOut.isBefore(log.getClockIn()))
            throw PlatformException.badRequest("Clock-out time cannot be earlier than clock-in time");
        log.setClockOut(clockOut);
        log.setWorkingHours(hoursBetween(log.getClockIn(), clockOut));
        return toDto(repo.save(log));
    }

    public AttendanceLogDto getToday(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repo.findByEmployeeIdAndDateAndCompanyId(employeeId, LocalDate.now(), companyId)
                .map(this::toDto)
                .orElse(null);
    }

    public List<AttendanceLogDto> getMonthly(UUID employeeId, int year, int month) {
        if (month < 1 || month > 12) throw PlatformException.badRequest("Month must be between 1 and 12");
        if (year < 2000 || year > 2100) throw PlatformException.badRequest("Year is out of range");
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());
        return repo.findByEmployeeIdAndCompanyIdAndDateBetween(employeeId, companyId, from, to)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /** Paged history for one employee, newest first, with optional date range and status filters. */
    public PagedResponse<AttendanceLogDto> getHistory(UUID employeeId, LocalDate from, LocalDate to,
                                                      AttendanceLog.AttendanceStatus status, int page, int size) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (from != null && to != null) {
            if (to.isBefore(from)) throw PlatformException.badRequest("'to' date cannot be before 'from' date");
            if (ChronoUnit.DAYS.between(from, to) > MAX_HISTORY_DAYS)
                throw PlatformException.badRequest("Date range cannot exceed one year");
        }
        Specification<AttendanceLog> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("companyId"), companyId));
            p.add(cb.equal(root.get("employeeId"), employeeId));
            if (from != null) p.add(cb.greaterThanOrEqualTo(root.get("date"), from));
            if (to != null) p.add(cb.lessThanOrEqualTo(root.get("date"), to));
            if (status != null) p.add(cb.equal(root.get("status"), status));
            return cb.and(p.toArray(new Predicate[0]));
        };
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "date"));
        return PagedResponse.of(repo.findAll(spec, pr).map(this::toDto));
    }

    /** HR-only manual mark for any employee in the tenant (the controller enforces the role). */
    @Transactional
    public AttendanceLogDto markManual(UUID employeeId, AttendanceLogDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (dto.getDate() == null) throw PlatformException.badRequest("Date is required");
        if (dto.getStatus() == null) throw PlatformException.badRequest("Status is required");
        if (dto.getClockIn() != null && dto.getClockOut() != null && dto.getClockOut().isBefore(dto.getClockIn()))
            throw PlatformException.badRequest("Clock-out time cannot be earlier than clock-in time");
        AttendanceLog log = repo.findByEmployeeIdAndDateAndCompanyId(employeeId, dto.getDate(), companyId)
                .orElse(AttendanceLog.builder().employeeId(employeeId).date(dto.getDate()).build());
        log.setClockIn(dto.getClockIn());
        log.setClockOut(dto.getClockOut());
        log.setStatus(dto.getStatus());
        log.setRemarks(dto.getRemarks());
        log.setSource(AttendanceLog.AttendanceSource.MANUAL);
        log.setWorkingHours(dto.getClockIn() != null && dto.getClockOut() != null
                ? hoursBetween(dto.getClockIn(), dto.getClockOut()) : null);
        return toDto(repo.save(log));
    }

    public static BigDecimal hoursBetween(LocalTime in, LocalTime out) {
        long minutes = ChronoUnit.MINUTES.between(in, out);
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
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
