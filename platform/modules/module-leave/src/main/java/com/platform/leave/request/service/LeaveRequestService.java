package com.platform.leave.request.service;

import com.platform.api.exception.PlatformException;
import com.platform.api.response.PagedResponse;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.leave.request.dto.LeaveRequestDto;
import com.platform.leave.request.entity.LeaveRequest;
import com.platform.leave.request.repository.LeaveRequestRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository requestRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveTypeRepository leaveTypeRepo;

    @Transactional
    public LeaveRequestDto apply(UUID employeeId, LeaveRequestDto dto) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());

        LeaveType leaveType = leaveTypeRepo.findByIdAndCompanyId(dto.getLeaveTypeId(), companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave type"));

        double days = calculateDays(dto.getStartDate(), dto.getEndDate(), dto.getSession());

        // Check balance
        int year = dto.getStartDate().getYear();
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(employeeId, dto.getLeaveTypeId(), companyId, year)
                .orElseThrow(() -> PlatformException.badRequest("No leave balance found for this leave type"));

        if (balance.getRemainingDays() < days)
            throw PlatformException.badRequest("Insufficient leave balance. Available: " + balance.getRemainingDays());

        // Reserve pending days
        balance.setPendingDays(balance.getPendingDays() + days);
        balanceRepo.save(balance);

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

        return toDto(requestRepo.save(request));
    }

    public PagedResponse<LeaveRequestDto> getMyRequests(UUID employeeId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(requestRepo.findByEmployeeIdAndCompanyId(employeeId, companyId, pageable).map(this::toDto));
    }

    public PagedResponse<LeaveRequestDto> getPendingApprovals(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return PagedResponse.of(requestRepo.findByCompanyIdAndStatus(companyId, LeaveRequest.LeaveStatus.PENDING, pageable).map(this::toDto));
    }

    @Transactional
    public LeaveRequestDto approve(UUID id, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveRequest req = requestRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave request"));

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

        return toDto(requestRepo.save(req));
    }

    @Transactional
    public LeaveRequestDto reject(UUID id, String remarks) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveRequest req = requestRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave request"));

        req.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        req.setRejectionRemarks(remarks);

        // Release pending days
        balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                req.getEmployeeId(), req.getLeaveTypeId(), companyId, req.getStartDate().getYear())
                .ifPresent(b -> {
                    b.setPendingDays(Math.max(0, b.getPendingDays() - req.getNumberOfDays()));
                    balanceRepo.save(b);
                });

        return toDto(requestRepo.save(req));
    }

    @Transactional
    public LeaveRequestDto cancel(UUID id, UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveRequest req = requestRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave request"));

        if (!req.getEmployeeId().equals(employeeId))
            throw PlatformException.forbidden("Cannot cancel another employee's leave");

        if (req.getStatus() == LeaveRequest.LeaveStatus.CANCELLED)
            throw PlatformException.badRequest("Already cancelled");

        boolean wasPending  = req.getStatus() == LeaveRequest.LeaveStatus.PENDING;
        boolean wasApproved = req.getStatus() == LeaveRequest.LeaveStatus.APPROVED;

        req.setStatus(LeaveRequest.LeaveStatus.CANCELLED);
        req.setCancelledAt(LocalDate.now());

        // Restore balance
        balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                req.getEmployeeId(), req.getLeaveTypeId(), companyId, req.getStartDate().getYear())
                .ifPresent(b -> {
                    if (wasPending)  b.setPendingDays(Math.max(0, b.getPendingDays() - req.getNumberOfDays()));
                    if (wasApproved) b.setUsedDays(Math.max(0, b.getUsedDays() - req.getNumberOfDays()));
                    balanceRepo.save(b);
                });

        return toDto(requestRepo.save(req));
    }

    private double calculateDays(LocalDate start, LocalDate end, LeaveRequest.Session session) {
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
