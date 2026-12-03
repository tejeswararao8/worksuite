package com.platform.attendance.regularization.service;

import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.attendance.regularization.dto.RegularizationDto;
import com.platform.attendance.regularization.entity.Regularization;
import com.platform.attendance.regularization.repository.RegularizationRepository;
import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegularizationService {

    private final RegularizationRepository repo;
    private final AttendanceLogRepository attendanceRepo;

    @Transactional
    public RegularizationDto apply(UUID employeeId, RegularizationDto dto) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Regularization reg = Regularization.builder()
                .employeeId(employeeId)
                .date(dto.getDate())
                .requestedClockIn(dto.getRequestedClockIn())
                .requestedClockOut(dto.getRequestedClockOut())
                .reason(dto.getReason())
                .status(Regularization.RegularizationStatus.PENDING)
                .build();
        return toDto(repo.save(reg));
    }

    public PagedResponse<RegularizationDto> getPending(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(repo.findByCompanyIdAndStatus(companyId, Regularization.RegularizationStatus.PENDING, pageable).map(this::toDto));
    }

    @Transactional
    public RegularizationDto approve(UUID id, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Regularization reg = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Regularization"));

        reg.setStatus(Regularization.RegularizationStatus.APPROVED);
        reg.setApprovedBy(approverId);

        // Apply correction to attendance log
        attendanceRepo.findByEmployeeIdAndDateAndCompanyId(reg.getEmployeeId(), reg.getDate(), companyId)
                .ifPresent(log -> {
                    log.setClockIn(reg.getRequestedClockIn());
                    log.setClockOut(reg.getRequestedClockOut());
                    log.setStatus(AttendanceLog.AttendanceStatus.PRESENT);
                    if (reg.getRequestedClockIn() != null && reg.getRequestedClockOut() != null) {
                        long mins = ChronoUnit.MINUTES.between(reg.getRequestedClockIn(), reg.getRequestedClockOut());
                        log.setWorkingHours(BigDecimal.valueOf(mins).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
                    }
                    attendanceRepo.save(log);
                });

        return toDto(repo.save(reg));
    }

    @Transactional
    public RegularizationDto reject(UUID id, String remarks) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Regularization reg = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Regularization"));
        reg.setStatus(Regularization.RegularizationStatus.REJECTED);
        reg.setRemarks(remarks);
        return toDto(repo.save(reg));
    }

    private RegularizationDto toDto(Regularization r) {
        return RegularizationDto.builder()
                .id(r.getId()).employeeId(r.getEmployeeId()).date(r.getDate())
                .requestedClockIn(r.getRequestedClockIn()).requestedClockOut(r.getRequestedClockOut())
                .reason(r.getReason()).status(r.getStatus())
                .approvedBy(r.getApprovedBy()).remarks(r.getRemarks())
                .build();
    }
}
