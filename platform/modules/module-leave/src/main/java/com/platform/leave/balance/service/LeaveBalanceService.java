package com.platform.leave.balance.service;

import com.platform.leave.balance.dto.LeaveBalanceDto;
import com.platform.leave.balance.entity.LeaveBalance;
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

    public List<LeaveBalanceDto> getMyBalance(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        int year = LocalDate.now().getYear();
        return repo.findByEmployeeIdAndCompanyIdAndYear(employeeId, companyId, year)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /** Called when a new employee joins — seeds their leave balances for the year */
    @Transactional
    public void initializeForEmployee(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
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
