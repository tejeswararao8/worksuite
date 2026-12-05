package com.platform.leave.request.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.leave.request.dto.LeaveRequestDto;
import com.platform.leave.request.entity.LeaveRequest;
import com.platform.leave.request.repository.LeaveRequestRepository;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.security.EmployeeIdentityService;
import com.platform.tenancy.TenantContext;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    /** Placeholder id used when no request should be excluded from the overlap check. */
    private static final UUID NO_ID = new UUID(0L, 0L);

    private final LeaveRequestRepository requestRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveTypeRepository leaveTypeRepo;
    private final EmployeeIdentityService identity;
    private final NotificationService notificationService;

    @Transactional
    public LeaveRequestDto apply(UUID employeeId, LeaveRequestDto dto) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        validate(dto);

        LeaveType leaveType = requireActiveType(dto.getLeaveTypeId(), companyId);
        double days = calculateDays(dto.getStartDate(), dto.getEndDate(), dto.getSession());

        if (requestRepo.countOverlapping(companyId, employeeId, dto.getStartDate(), dto.getEndDate(), NO_ID) > 0)
            throw PlatformException.conflict("You already have a pending or approved leave overlapping these dates");

        reserve(employeeId, dto.getLeaveTypeId(), companyId, dto.getStartDate().getYear(), days);

        LeaveRequest request = LeaveRequest.builder()
                .employeeId(employeeId)
                .leaveTypeId(dto.getLeaveTypeId())
                .leaveTypeName(leaveType.getName())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .numberOfDays(days)
                .session(dto.getSession() != null ? dto.getSession() : LeaveRequest.Session.FULL_DAY)
                .reason(dto.getReason())
                .status(LeaveRequest.LeaveStatus.PENDING)
                .build();

        LeaveRequest saved = requestRepo.save(request);
        identity.findManagerOf(employeeId).ifPresent(manager -> notify(companyId, manager,
                "Leave request awaiting your approval",
                leaveType.getName() + " from " + saved.getStartDate() + " to " + saved.getEndDate()
                        + " (" + days + " day(s))", saved.getId()));
        return toDto(saved);
    }

    public PagedResponse<LeaveRequestDto> getMyRequests(UUID employeeId, LeaveRequest.LeaveStatus status, UUID leaveTypeId,
                                                        LocalDate from, LocalDate to, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Specification<LeaveRequest> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("companyId"), companyId));
            p.add(cb.equal(root.get("employeeId"), employeeId));
            if (status != null) p.add(cb.equal(root.get("status"), status));
            if (leaveTypeId != null) p.add(cb.equal(root.get("leaveTypeId"), leaveTypeId));
            if (from != null) p.add(cb.greaterThanOrEqualTo(root.get("endDate"), from));
            if (to != null) p.add(cb.lessThanOrEqualTo(root.get("startDate"), to));
            return cb.and(p.toArray(new Predicate[0]));
        };
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "startDate"));
        return PagedResponse.of(requestRepo.findAll(spec, sorted).map(this::toDto));
    }

    /**
     * HR admins see every pending request in their tenant. Anyone else sees only the pending
     * requests of their direct reports (employees.manager_id = caller's employee id).
     */
    public PagedResponse<LeaveRequestDto> getPendingApprovals(UUID approverEmployeeId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        var page = identity.isHrAdmin()
                ? requestRepo.findByCompanyIdAndStatus(companyId, LeaveRequest.LeaveStatus.PENDING, pageable)
                : requestRepo.findPendingForManager(companyId, approverEmployeeId, pageable);
        var names = identity.namesOf(page.getContent().stream().map(LeaveRequest::getEmployeeId).toList());
        return PagedResponse.of(page.map(r -> {
            LeaveRequestDto d = toDto(r);
            d.setEmployeeName(names.get(r.getEmployeeId()));
            return d;
        }));
    }

    public LeaveRequestDto getById(UUID id, UUID viewerEmployeeId) {
        LeaveRequest req = find(id);
        if (!req.getEmployeeId().equals(viewerEmployeeId)) identity.requireApproverFor(req.getEmployeeId());
        return toDto(req);
    }

    @Transactional
    public LeaveRequestDto update(UUID id, UUID employeeId, LeaveRequestDto dto) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveRequest req = find(id);
        if (!req.getEmployeeId().equals(employeeId))
            throw PlatformException.forbidden("Cannot edit another employee's leave");
        if (req.getStatus() != LeaveRequest.LeaveStatus.PENDING)
            throw PlatformException.badRequest("Only pending requests can be edited");
        validate(dto);
        LeaveType type = requireActiveType(dto.getLeaveTypeId(), companyId);
        if (requestRepo.countOverlapping(companyId, employeeId, dto.getStartDate(), dto.getEndDate(), id) > 0)
            throw PlatformException.conflict("You already have a pending or approved leave overlapping these dates");

        double newDays = calculateDays(dto.getStartDate(), dto.getEndDate(), dto.getSession());
        // Release the old reservation, then reserve the new one. The transaction rolls back if the new one fails.
        release(req, companyId, true, false);
        reserve(employeeId, type.getId(), companyId, dto.getStartDate().getYear(), newDays);

        req.setLeaveTypeId(type.getId());
        req.setLeaveTypeName(type.getName());
        req.setStartDate(dto.getStartDate());
        req.setEndDate(dto.getEndDate());
        req.setNumberOfDays(newDays);
        req.setSession(dto.getSession() != null ? dto.getSession() : LeaveRequest.Session.FULL_DAY);
        req.setReason(dto.getReason());
        return toDto(requestRepo.save(req));
    }

    @Transactional
    public LeaveRequestDto approve(UUID id, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveRequest req = find(id);
        identity.requireApproverFor(req.getEmployeeId());

        if (req.getStatus() != LeaveRequest.LeaveStatus.PENDING)
            throw PlatformException.badRequest("Only pending requests can be approved");

        req.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        req.setApprovedBy(approverId);
        req.setApprovedAt(LocalDate.now());

        // Move from pending to used
        balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                req.getEmployeeId(), req.getLeaveTypeId(), companyId, req.getStartDate().getYear())
                .ifPresent(b -> {
                    b.setPendingDays(Math.max(0, b.getPendingDays() - req.getNumberOfDays()));
                    b.setUsedDays(b.getUsedDays() + req.getNumberOfDays());
                    balanceRepo.save(b);
                });

        notify(companyId, req.getEmployeeId(), "Leave request approved",
                "Your " + req.getLeaveTypeName() + " from " + req.getStartDate() + " to " + req.getEndDate()
                        + " was approved", req.getId());
        return toDto(requestRepo.save(req));
    }

    @Transactional
    public LeaveRequestDto reject(UUID id, UUID approverId, String remarks) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveRequest req = find(id);
        identity.requireApproverFor(req.getEmployeeId());

        if (req.getStatus() != LeaveRequest.LeaveStatus.PENDING)
            throw PlatformException.badRequest("Only pending requests can be rejected");
        if (remarks == null || remarks.isBlank())
            throw PlatformException.badRequest("A rejection reason is required");

        req.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        req.setRejectionRemarks(remarks.trim());
        req.setApprovedBy(approverId);
        req.setApprovedAt(LocalDate.now());

        release(req, companyId, true, false);
        notify(companyId, req.getEmployeeId(), "Leave request rejected",
                "Your " + req.getLeaveTypeName() + " from " + req.getStartDate() + " to " + req.getEndDate()
                        + " was rejected: " + req.getRejectionRemarks(), req.getId());
        return toDto(requestRepo.save(req));
    }

    @Transactional
    public LeaveRequestDto cancel(UUID id, UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveRequest req = find(id);

        if (!req.getEmployeeId().equals(employeeId))
            throw PlatformException.forbidden("Cannot cancel another employee's leave");

        if (req.getStatus() == LeaveRequest.LeaveStatus.CANCELLED || req.getStatus() == LeaveRequest.LeaveStatus.REJECTED)
            throw PlatformException.badRequest("Request is already " + req.getStatus().name().toLowerCase());

        boolean wasPending  = req.getStatus() == LeaveRequest.LeaveStatus.PENDING;
        boolean wasApproved = req.getStatus() == LeaveRequest.LeaveStatus.APPROVED;

        req.setStatus(LeaveRequest.LeaveStatus.CANCELLED);
        req.setCancelledAt(LocalDate.now());

        release(req, companyId, wasPending, wasApproved);
        return toDto(requestRepo.save(req));
    }

    // ---------------------------------------------------------------- helpers

    private void notify(UUID companyId, UUID recipientEmployeeId, String title, String message, UUID requestId) {
        notificationService.send(NotificationRequest.builder()
                .companyId(companyId).recipientId(recipientEmployeeId)
                .title(title).message(message)
                .type(Notification.NotificationType.WORKFLOW_APPROVAL)
                .referenceId(requestId.toString()).referenceType("LEAVE_REQUEST")
                .build());
    }

    private LeaveRequest find(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return requestRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave request"));
    }

    private LeaveType requireActiveType(UUID leaveTypeId, UUID companyId) {
        LeaveType type = leaveTypeRepo.findByIdAndCompanyId(leaveTypeId, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave type"));
        if (Boolean.FALSE.equals(type.getIsActive()))
            throw PlatformException.badRequest("This leave type is no longer available");
        return type;
    }

    private void reserve(UUID employeeId, UUID leaveTypeId, UUID companyId, int year, double days) {
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(employeeId, leaveTypeId, companyId, year)
                .orElseThrow(() -> PlatformException.badRequest("No leave balance found for this leave type"));
        if (balance.getRemainingDays() < days)
            throw PlatformException.badRequest("Insufficient leave balance. Available: " + balance.getRemainingDays());
        balance.setPendingDays(balance.getPendingDays() + days);
        balanceRepo.save(balance);
    }

    private void release(LeaveRequest req, UUID companyId, boolean fromPending, boolean fromUsed) {
        balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                req.getEmployeeId(), req.getLeaveTypeId(), companyId, req.getStartDate().getYear())
                .ifPresent(b -> {
                    if (fromPending) b.setPendingDays(Math.max(0, b.getPendingDays() - req.getNumberOfDays()));
                    if (fromUsed)    b.setUsedDays(Math.max(0, b.getUsedDays() - req.getNumberOfDays()));
                    balanceRepo.save(b);
                });
    }

    private void validate(LeaveRequestDto dto) {
        if (dto.getLeaveTypeId() == null) throw PlatformException.badRequest("Leave type is required");
        if (dto.getStartDate() == null || dto.getEndDate() == null)
            throw PlatformException.badRequest("Start date and end date are required");
        if (dto.getEndDate().isBefore(dto.getStartDate()))
            throw PlatformException.badRequest("End date cannot be before start date");
        if (dto.getStartDate().getYear() != dto.getEndDate().getYear())
            throw PlatformException.badRequest("A leave request cannot span two calendar years; submit one request per year");
        boolean half = dto.getSession() == LeaveRequest.Session.FIRST_HALF || dto.getSession() == LeaveRequest.Session.SECOND_HALF;
        if (half && !dto.getStartDate().equals(dto.getEndDate()))
            throw PlatformException.badRequest("A half-day request must start and end on the same date");
    }

    /**
     * Existing business rule, unchanged: inclusive calendar days (weekends and holidays are counted),
     * or 0.5 for a half-day session.
     */
    static double calculateDays(LocalDate start, LocalDate end, LeaveRequest.Session session) {
        if (session == LeaveRequest.Session.FIRST_HALF || session == LeaveRequest.Session.SECOND_HALF) return 0.5;
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    private LeaveRequestDto toDto(LeaveRequest r) {
        return LeaveRequestDto.builder()
                .id(r.getId()).employeeId(r.getEmployeeId())
                .leaveTypeId(r.getLeaveTypeId()).leaveTypeName(r.getLeaveTypeName())
                .startDate(r.getStartDate()).endDate(r.getEndDate())
                .numberOfDays(r.getNumberOfDays()).session(r.getSession())
                .reason(r.getReason()).status(r.getStatus())
                .approvedBy(r.getApprovedBy()).approvedAt(r.getApprovedAt())
                .rejectionRemarks(r.getRejectionRemarks())
                .build();
    }
}
