package com.platform.leave.balance.service;

import com.platform.api.PlatformException;
import com.platform.leave.balance.dto.LeaveBalanceAdjustmentRequest;
import com.platform.leave.balance.dto.LeaveBalanceDto;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.entity.LeaveBalanceAdjustment;
import com.platform.leave.balance.repository.LeaveBalanceAdjustmentRepository;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveBalanceService {

    private final LeaveBalanceRepository repo;
    private final LeaveTypeRepository leaveTypeRepo;
    private final LeaveBalanceAdjustmentRepository adjustmentRepo;

    public List<LeaveBalanceDto> getMyBalance(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        int year = LocalDate.now().getYear();
        return repo.findByEmployeeIdAndCompanyIdAndYear(employeeId, companyId, year)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /**
     * Changes an employee's allocation for one leave type and year, and writes an audit row.
     * The caller must already have checked that the employee belongs to the current tenant.
     */
    @Transactional
    public LeaveBalanceDto adjust(UUID employeeId, UUID adjustedBy, LeaveBalanceAdjustmentRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (req.getLeaveTypeId() == null || req.getDeltaDays() == null || req.getDeltaDays() == 0)
            throw PlatformException.badRequest("Leave type and a non-zero adjustment are required");
        if (req.getReason() == null || req.getReason().isBlank())
            throw PlatformException.badRequest("A reason is required for an adjustment");
        int year = req.getYear() != null ? req.getYear() : LocalDate.now().getYear();
        LeaveBalance b = repo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(employeeId, req.getLeaveTypeId(), companyId, year)
                .orElseThrow(() -> PlatformException.notFound("Leave balance"));
        double previous = b.getTotalDays();
        double updated = previous + req.getDeltaDays();
        if (updated - b.getUsedDays() - b.getPendingDays() < 0)
            throw PlatformException.badRequest("Adjustment would make the remaining balance negative");
        b.setTotalDays(updated);
        repo.save(b);
        adjustmentRepo.save(LeaveBalanceAdjustment.builder()
                .employeeId(employeeId).leaveTypeId(req.getLeaveTypeId()).year(year)
                .deltaDays(req.getDeltaDays()).previousTotalDays(previous).newTotalDays(updated)
                .reason(req.getReason().trim()).adjustedBy(adjustedBy).build());
        return toDto(b);
    }

    /** Called when a new employee joins — seeds their leave balances for the year */
    @Transactional
    public void initializeForEmployee(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        int year = LocalDate.now().getYear();
        List<LeaveType> types = leaveTypeRepo.findByCompanyId(companyId);

        for (LeaveType lt : types) {
            boolean exists = repo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(employeeId, lt.getId(), companyId, year).isPresent();
            if (!exists) {
                LeaveBalance balance = LeaveBalance.builder()
                        .employeeId(employeeId)
                        .leaveTypeId(lt.getId())
                        .leaveTypeName(lt.getName())
                        .year(year)
                        .totalDays(lt.getDefaultDaysPerYear().doubleValue())
                        .usedDays(0.0)
                        .pendingDays(0.0)
                        .carriedForwardDays(0.0)
                        .build();
                repo.save(balance);
            }
        }
    }

    private LeaveBalanceDto toDto(LeaveBalance b) {
        return LeaveBalanceDto.builder()
                .id(b.getId()).employeeId(b.getEmployeeId())
                .leaveTypeId(b.getLeaveTypeId()).leaveTypeName(b.getLeaveTypeName())
                .year(b.getYear()).totalDays(b.getTotalDays())
                .usedDays(b.getUsedDays()).pendingDays(b.getPendingDays())
                .carriedForwardDays(b.getCarriedForwardDays())
                .remainingDays(b.getRemainingDays())
                .build();
    }
}
