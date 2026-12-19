package com.platform.attendance.regularization.service;

import com.platform.api.PagedResponse;
import com.platform.api.PlatformException;
import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.attendance.attendance.service.AttendanceService;
import com.platform.attendance.regularization.dto.RegularizationDto;
import com.platform.attendance.regularization.entity.Regularization;
import com.platform.attendance.regularization.repository.RegularizationRepository;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.security.EmployeeIdentityService;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/** Attendance correction workflow: the employee submits, the direct manager or HR approves or rejects. */
@Service
@RequiredArgsConstructor
public class RegularizationService {

    private final RegularizationRepository repo;
    private final AttendanceLogRepository attendanceRepo;
    private final EmployeeIdentityService identity;
    private final NotificationService notificationService;

    @Transactional
    public RegularizationDto apply(UUID employeeId, RegularizationDto dto) {
        UUID companyId = companyId();
        if (dto.getDate() == null) throw PlatformException.badRequest("Date is required");
        if (dto.getDate().isAfter(LocalDate.now()))
            throw PlatformException.badRequest("You cannot request a correction for a future date");
        if (dto.getRequestedClockIn() == null && dto.getRequestedClockOut() == null)
            throw PlatformException.badRequest("Provide a corrected clock-in or clock-out time");
        if (dto.getRequestedClockIn() != null && dto.getRequestedClockOut() != null
                && !dto.getRequestedClockOut().isAfter(dto.getRequestedClockIn()))
            throw PlatformException.badRequest("Clock-out time must be after clock-in time");
        if (dto.getReason() == null || dto.getReason().isBlank())
            throw PlatformException.badRequest("A reason is required");
        if (dto.getReason().length() > 255)
            throw PlatformException.badRequest("Reason must be 255 characters or fewer");
        if (repo.existsByEmployeeIdAndCompanyIdAndDateAndStatus(employeeId, companyId, dto.getDate(),
                Regularization.RegularizationStatus.PENDING))
            throw PlatformException.conflict("A pending correction already exists for this date");

        Regularization reg = Regularization.builder()
                .employeeId(employeeId)
                .date(dto.getDate())
                .requestedClockIn(dto.getRequestedClockIn())
                .requestedClockOut(dto.getRequestedClockOut())
                .reason(dto.getReason().trim())
                .status(Regularization.RegularizationStatus.PENDING)
                .build();
        Regularization saved = repo.save(reg);
        identity.findManagerOf(employeeId).ifPresent(manager -> notify(companyId, manager,
                "Attendance correction awaiting your approval",
                "Correction requested for " + saved.getDate() + ": " + saved.getReason(), saved.getId()));
        return toDto(saved);
    }

    public PagedResponse<RegularizationDto> getMine(UUID employeeId, Regularization.RegularizationStatus status, int page, int size) {
        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "date"));
        var result = status == null
                ? repo.findByEmployeeIdAndCompanyId(employeeId, companyId(), p)
                : repo.findByEmployeeIdAndCompanyIdAndStatus(employeeId, companyId(), status, p);
        return PagedResponse.of(result.map(this::toDto));
    }

    public RegularizationDto getById(UUID id, UUID viewerEmployeeId) {
        Regularization reg = find(id);
        if (!reg.getEmployeeId().equals(viewerEmployeeId)) identity.requireApproverFor(reg.getEmployeeId());
        return toDto(reg);
    }

    /** HR: all pending in the tenant. HR_MANAGER: all pending in the tenant. Others: pending requests of their direct reports. */
    public PagedResponse<RegularizationDto> getPending(UUID approverEmployeeId, int page, int size) {
        int s = Math.min(Math.max(size, 1), 100);
        if (identity.isHrAdmin() || identity.isHrManager()) {
            return PagedResponse.of(repo.findByCompanyIdAndStatus(companyId(), Regularization.RegularizationStatus.PENDING,
                    PageRequest.of(Math.max(page, 0), s, Sort.by(Sort.Direction.DESC, "date"))).map(this::toDto));
        }
        return PagedResponse.of(repo.findPendingForManager(companyId(), approverEmployeeId,
                PageRequest.of(Math.max(page, 0), s)).map(this::toDto));
    }

    @Transactional
    public RegularizationDto approve(UUID id, UUID approverId, String remarks) {
        UUID companyId = companyId();
        Regularization reg = find(id);
        identity.requireApproverFor(reg.getEmployeeId());
        requirePending(reg);

        AttendanceLog log = attendanceRepo.findByEmployeeIdAndDateAndCompanyId(reg.getEmployeeId(), reg.getDate(), companyId)
                .orElseGet(() -> AttendanceLog.builder().employeeId(reg.getEmployeeId()).date(reg.getDate()).build());
        reg.setPreviousClockIn(log.getClockIn());
        reg.setPreviousClockOut(log.getClockOut());

        if (reg.getRequestedClockIn() != null) log.setClockIn(reg.getRequestedClockIn());
        if (reg.getRequestedClockOut() != null) log.setClockOut(reg.getRequestedClockOut());
        if (log.getClockIn() != null && log.getClockOut() != null && log.getClockOut().isBefore(log.getClockIn()))
            throw PlatformException.badRequest("The corrected times would put clock-out before clock-in");
        log.setStatus(AttendanceLog.AttendanceStatus.PRESENT);
        log.setSource(AttendanceLog.AttendanceSource.MANUAL);
        log.setWorkingHours(log.getClockIn() != null && log.getClockOut() != null
                ? AttendanceService.hoursBetween(log.getClockIn(), log.getClockOut()) : null);
        attendanceRepo.save(log);

        reg.setStatus(Regularization.RegularizationStatus.APPROVED);
        reg.setApprovedBy(approverId);
        reg.setReviewedAt(LocalDateTime.now());
        if (remarks != null && !remarks.isBlank()) reg.setRemarks(remarks.trim());
        notify(companyId, reg.getEmployeeId(), "Attendance correction approved",
                "Your attendance for " + reg.getDate() + " was corrected", reg.getId());
        return toDto(repo.save(reg));
    }

    @Transactional
    public RegularizationDto reject(UUID id, UUID approverId, String remarks) {
        Regularization reg = find(id);
        identity.requireApproverFor(reg.getEmployeeId());
        requirePending(reg);
        if (remarks == null || remarks.isBlank()) throw PlatformException.badRequest("A rejection reason is required");
        reg.setStatus(Regularization.RegularizationStatus.REJECTED);
        reg.setApprovedBy(approverId);
        reg.setReviewedAt(LocalDateTime.now());
        reg.setRemarks(remarks.trim());
        notify(companyId(), reg.getEmployeeId(), "Attendance correction rejected",
                "Your correction for " + reg.getDate() + " was rejected: " + reg.getRemarks(), reg.getId());
        return toDto(repo.save(reg));
    }

    private void notify(UUID companyId, UUID recipientEmployeeId, String title, String message, UUID id) {
        notificationService.send(NotificationRequest.builder()
                .companyId(companyId).recipientId(recipientEmployeeId)
                .title(title).message(message)
                .type(Notification.NotificationType.WORKFLOW_APPROVAL)
                .referenceId(id.toString()).referenceType("ATTENDANCE_CORRECTION")
                .build());
    }

    private void requirePending(Regularization reg) {
        if (reg.getStatus() != Regularization.RegularizationStatus.PENDING)
            throw PlatformException.conflict("This correction has already been " + reg.getStatus().name().toLowerCase());
    }

    private Regularization find(UUID id) {
        return repo.findByIdAndCompanyId(id, companyId())
                .orElseThrow(() -> PlatformException.notFound("Attendance correction"));
    }

    private static UUID companyId() {
        return UUID.fromString(TenantContext.requireTenantId());
    }

    private RegularizationDto toDto(Regularization r) {
        return RegularizationDto.builder()
                .id(r.getId()).employeeId(r.getEmployeeId()).date(r.getDate())
                .requestedClockIn(r.getRequestedClockIn()).requestedClockOut(r.getRequestedClockOut())
                .reason(r.getReason()).status(r.getStatus())
                .approvedBy(r.getApprovedBy()).remarks(r.getRemarks())
                .reviewedAt(r.getReviewedAt())
                .previousClockIn(r.getPreviousClockIn()).previousClockOut(r.getPreviousClockOut())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
