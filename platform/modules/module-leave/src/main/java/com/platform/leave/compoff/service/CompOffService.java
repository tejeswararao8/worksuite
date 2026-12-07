package com.platform.leave.compoff.service;

import com.platform.api.PlatformException;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.compoff.dto.CompOffDto;
import com.platform.leave.compoff.entity.CompOffRequest;
import com.platform.leave.compoff.entity.CompOffRequest.CompOffStatus;
import com.platform.leave.compoff.repository.CompOffRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompOffService {

    private final CompOffRepository compOffRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveTypeRepository leaveTypeRepo;

    // Overtime threshold: >9 hours worked on a weekend/holiday triggers comp-off eligibility
    private static final double OVERTIME_THRESHOLD_HOURS = 9.0;
    // Comp-off expires in 90 days
    private static final int EXPIRY_DAYS = 90;

    @Transactional
    public CompOffDto request(UUID employeeId, CompOffDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());

        double days = dto.getHoursWorked() >= OVERTIME_THRESHOLD_HOURS ? 1.0 : 0.5;

        CompOffRequest req = CompOffRequest.builder()
                .employeeId(employeeId)
                .workDate(dto.getWorkDate())
                .hoursWorked(dto.getHoursWorked())
                .daysCredited(days)
                .reason(dto.getReason())
                .status(CompOffStatus.PENDING)
                .expiryDate(LocalDate.now().plusDays(EXPIRY_DAYS))
                .build();
        req.setCompanyId(companyId);
        return toDto(compOffRepo.save(req));
    }

    @Transactional
    public CompOffDto approve(UUID id, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        CompOffRequest req = compOffRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Comp-off request"));

        if (req.getStatus() != CompOffStatus.PENDING)
            throw PlatformException.badRequest("Only pending requests can be approved");

        req.setStatus(CompOffStatus.APPROVED);
        req.setApprovedBy(approverId);
        req.setApprovedAt(LocalDateTime.now());

        // Credit to comp-off leave balance
        creditToBalance(req.getEmployeeId(), companyId, req.getDaysCredited(), req.getWorkDate().getYear());

        return toDto(compOffRepo.save(req));
    }

    @Transactional
    public CompOffDto reject(UUID id, String remarks) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        CompOffRequest req = compOffRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Comp-off request"));

        if (req.getStatus() != CompOffStatus.PENDING)
            throw PlatformException.badRequest("Only pending requests can be rejected");

        req.setStatus(CompOffStatus.REJECTED);
        req.setReason(remarks);
        return toDto(compOffRepo.save(req));
    }

    public List<CompOffDto> getMyRequests(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return compOffRepo.findByEmployeeIdAndCompanyId(employeeId, companyId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<CompOffDto> getPending() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return compOffRepo.findByCompanyIdAndStatus(companyId, CompOffStatus.PENDING)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /** Scheduled: expire approved comp-offs past their expiry date */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void expireCompOffs() {
        // Runs across all companies — no tenant context here, handled per record
        compOffRepo.findAll().stream()
                .filter(r -> r.getStatus() == CompOffStatus.APPROVED
                        && r.getExpiryDate() != null
                        && r.getExpiryDate().isBefore(LocalDate.now()))
                .forEach(r -> r.setStatus(CompOffStatus.EXPIRED));
    }

    private void creditToBalance(UUID employeeId, UUID companyId, double days, int year) {
        // Find the "Comp Off" leave type for this company
        leaveTypeRepo.findByCompanyId(companyId).stream()
                .filter(lt -> lt.getCode().equalsIgnoreCase("COMP_OFF") || lt.getName().equalsIgnoreCase("Comp Off"))
                .findFirst()
                .ifPresent(lt -> {
                    LeaveBalance balance = balanceRepo
                            .findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(employeeId, lt.getId(), companyId, year)
                            .orElseGet(() -> {
                                LeaveBalance b = new LeaveBalance();
                                b.setEmployeeId(employeeId);
                                b.setLeaveTypeId(lt.getId());
                                b.setLeaveTypeName(lt.getName());
                                b.setYear(year);
                                b.setTotalDays(0.0);
                                b.setUsedDays(0.0);
                                b.setPendingDays(0.0);
                                b.setCarriedForwardDays(0.0);
                                b.setCompanyId(companyId);
                                return b;
                            });
                    balance.setTotalDays(balance.getTotalDays() + days);
                    balanceRepo.save(balance);
                });
    }

    private CompOffDto toDto(CompOffRequest r) {
        return CompOffDto.builder()
                .id(r.getId()).employeeId(r.getEmployeeId())
                .workDate(r.getWorkDate()).hoursWorked(r.getHoursWorked())
                .daysCredited(r.getDaysCredited()).reason(r.getReason())
                .status(r.getStatus()).approvedBy(r.getApprovedBy())
                .approvedAt(r.getApprovedAt()).expiryDate(r.getExpiryDate())
                .build();
    }
}
