package com.platform.attendance.roster.service;

import com.platform.api.PlatformException;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.attendance.roster.dto.RosterDto;
import com.platform.attendance.roster.entity.ShiftRoster;
import com.platform.attendance.roster.entity.ShiftSwapRequest;
import com.platform.attendance.roster.entity.ShiftSwapRequest.SwapStatus;
import com.platform.attendance.roster.repository.ShiftRosterRepository;
import com.platform.attendance.roster.repository.ShiftSwapRepository;
import com.platform.attendance.shift.repository.ShiftRepository;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.security.user.UserPrincipal;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RosterService {

    private final ShiftRosterRepository rosterRepository;
    private final ShiftSwapRepository swapRepository;
    private final ShiftRepository shiftRepository;
    private final NotificationService notificationService;

    @Auditable(entity = "ShiftRoster", action = AuditLog.AuditAction.CREATE)
    public RosterDto.RosterResponse assign(RosterDto.AssignRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        ShiftRoster roster = rosterRepository
            .findByEmployeeIdAndRosterDateAndCompanyId(req.getEmployeeId(), req.getRosterDate(), companyId)
            .orElse(ShiftRoster.builder().employeeId(req.getEmployeeId()).rosterDate(req.getRosterDate()).build());

        roster.setShiftId(req.getShiftId());
        roster.setWeekStartDate(req.getRosterDate().with(java.time.DayOfWeek.MONDAY));
        roster.setIsWeekOff(Boolean.TRUE.equals(req.getIsWeekOff()));
        roster.setNotes(req.getNotes());
        roster.setStatus(ShiftRoster.RosterStatus.SCHEDULED);
        roster.setCompanyId(companyId);
        return toRosterResponse(rosterRepository.save(roster));
    }

    @Auditable(entity = "ShiftRoster", action = AuditLog.AuditAction.CREATE)
    public List<RosterDto.RosterResponse> bulkAssign(RosterDto.BulkAssignRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        List<RosterDto.RosterResponse> results = new ArrayList<>();
        LocalDate weekStart = req.getWeekStartDate().with(java.time.DayOfWeek.MONDAY);

        for (UUID empId : req.getEmployeeIds()) {
            for (int i = 0; i < 7; i++) {
                LocalDate date = weekStart.plusDays(i);
                boolean isWeekOff = req.getWeekOffDates() != null && req.getWeekOffDates().contains(date);

                ShiftRoster roster = rosterRepository
                    .findByEmployeeIdAndRosterDateAndCompanyId(empId, date, companyId)
                    .orElse(ShiftRoster.builder().employeeId(empId).rosterDate(date).build());

                roster.setShiftId(req.getShiftId());
                roster.setWeekStartDate(weekStart);
                roster.setIsWeekOff(isWeekOff);
                roster.setStatus(ShiftRoster.RosterStatus.SCHEDULED);
                roster.setCompanyId(companyId);
                results.add(toRosterResponse(rosterRepository.save(roster)));
            }
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<RosterDto.RosterResponse> getWeekRoster(LocalDate weekStartDate) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LocalDate weekStart = weekStartDate.with(java.time.DayOfWeek.MONDAY);
        return rosterRepository.findByCompanyIdAndWeekStartDate(companyId, weekStart)
            .stream().map(this::toRosterResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RosterDto.RosterResponse> getEmployeeRoster(UUID employeeId, LocalDate from, LocalDate to) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return rosterRepository.findByEmployeeIdAndCompanyIdAndRosterDateBetween(employeeId, companyId, from, to)
            .stream().map(this::toRosterResponse).toList();
    }

    @Auditable(entity = "ShiftSwapRequest", action = AuditLog.AuditAction.CREATE)
    public RosterDto.SwapResponse requestSwap(RosterDto.SwapRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        UUID requesterId = UserPrincipal.currentUserId();

        ShiftSwapRequest swap = ShiftSwapRequest.builder()
            .requesterId(requesterId).targetEmployeeId(req.getTargetEmployeeId())
            .requesterDate(req.getRequesterDate()).targetDate(req.getTargetDate())
            .reason(req.getReason()).status(SwapStatus.PENDING)
            .build();
        swap.setCompanyId(companyId);
        ShiftSwapRequest saved = swapRepository.save(swap);

        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(req.getTargetEmployeeId())
            .title("Shift Swap Request").message("You have a shift swap request for " + req.getTargetDate())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(saved.getId().toString()).referenceType("SHIFT_SWAP").build());

        return toSwapResponse(saved);
    }

    @Auditable(entity = "ShiftSwapRequest", action = AuditLog.AuditAction.UPDATE)
    public RosterDto.SwapResponse approveSwap(UUID swapId, RosterDto.SwapApprovalRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        ShiftSwapRequest swap = swapRepository.findByIdAndCompanyId(swapId, companyId)
            .orElseThrow(() -> PlatformException.notFound("ShiftSwapRequest"));
        swap.setStatus(req.getStatus());
        swap.setApprovedBy(UserPrincipal.currentUserId());

        if (req.getStatus() == SwapStatus.ACCEPTED) {
            // Swap the shifts between the two employees
            rosterRepository.findByEmployeeIdAndRosterDateAndCompanyId(swap.getRequesterId(), swap.getRequesterDate(), companyId)
                .ifPresent(r1 -> rosterRepository.findByEmployeeIdAndRosterDateAndCompanyId(swap.getTargetEmployeeId(), swap.getTargetDate(), companyId)
                    .ifPresent(r2 -> {
                        UUID tempShift = r1.getShiftId();
                        r1.setShiftId(r2.getShiftId()); r1.setStatus(ShiftRoster.RosterStatus.SWAPPED);
                        r2.setShiftId(tempShift);       r2.setStatus(ShiftRoster.RosterStatus.SWAPPED);
                        rosterRepository.save(r1); rosterRepository.save(r2);
                    }));
        }
        return toSwapResponse(swapRepository.save(swap));
    }

    private RosterDto.RosterResponse toRosterResponse(ShiftRoster r) {
        RosterDto.RosterResponse res = new RosterDto.RosterResponse();
        res.setId(r.getId()); res.setEmployeeId(r.getEmployeeId()); res.setShiftId(r.getShiftId());
        res.setRosterDate(r.getRosterDate()); res.setWeekStartDate(r.getWeekStartDate());
        res.setStatus(r.getStatus()); res.setIsWeekOff(r.getIsWeekOff()); res.setNotes(r.getNotes());
        res.setCreatedAt(r.getCreatedAt());
        shiftRepository.findById(r.getShiftId()).ifPresent(s -> res.setShiftName(s.getName()));
        return res;
    }

    private RosterDto.SwapResponse toSwapResponse(ShiftSwapRequest s) {
        RosterDto.SwapResponse r = new RosterDto.SwapResponse();
        r.setId(s.getId()); r.setRequesterId(s.getRequesterId()); r.setTargetEmployeeId(s.getTargetEmployeeId());
        r.setRequesterDate(s.getRequesterDate()); r.setTargetDate(s.getTargetDate());
        r.setReason(s.getReason()); r.setStatus(s.getStatus()); r.setApprovedBy(s.getApprovedBy());
        r.setCreatedAt(s.getCreatedAt());
        return r;
    }
}
