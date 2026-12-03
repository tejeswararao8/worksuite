package com.platform.leave.carryforward.service;

import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarryForwardService {

    private final LeaveBalanceRepository balanceRepo;
    private final LeaveTypeRepository leaveTypeRepo;

    /**
     * Runs on Jan 1 at 00:30 — carries forward eligible leave balances to the new year.
     */
    @Scheduled(cron = "0 30 0 1 1 *")
    @Transactional
    public void runYearEndCarryForward() {
        int fromYear = LocalDate.now().getYear() - 1;
        int toYear   = LocalDate.now().getYear();
        log.info("Running year-end carry-forward from {} to {}", fromYear, toYear);

        // Get all balances from the previous year
        List<LeaveBalance> oldBalances = balanceRepo.findAll().stream()
                .filter(b -> b.getYear() == fromYear)
                .toList();

        for (LeaveBalance old : oldBalances) {
            LeaveType lt = leaveTypeRepo.findByIdAndCompanyId(old.getLeaveTypeId(), old.getCompanyId())
                    .orElse(null);
            if (lt == null || !Boolean.TRUE.equals(lt.getIsCarryForwardAllowed())) continue;

            double remaining = old.getRemainingDays();
            if (remaining <= 0) continue;

            double carryDays = lt.getMaxCarryForwardDays() != null
                    ? Math.min(remaining, lt.getMaxCarryForwardDays())
                    : remaining;

            // Find or create new year balance
            LeaveBalance newBalance = balanceRepo
                    .findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                            old.getEmployeeId(), old.getLeaveTypeId(), old.getCompanyId(), toYear)
                    .orElseGet(() -> {
                        LeaveBalance b = new LeaveBalance();
                        b.setEmployeeId(old.getEmployeeId());
                        b.setLeaveTypeId(old.getLeaveTypeId());
                        b.setLeaveTypeName(old.getLeaveTypeName());
                        b.setYear(toYear);
                        b.setTotalDays(lt.getDefaultDaysPerYear().doubleValue());
                        b.setUsedDays(0.0);
                        b.setPendingDays(0.0);
                        b.setCarriedForwardDays(0.0);
                        b.setCompanyId(old.getCompanyId());
                        return b;
                    });

            newBalance.setCarriedForwardDays(newBalance.getCarriedForwardDays() + carryDays);
            newBalance.setTotalDays(newBalance.getTotalDays() + carryDays);
            balanceRepo.save(newBalance);
            log.info("Carried forward {} days for employee {} leave type {}", carryDays, old.getEmployeeId(), lt.getName());
        }
    }

    /** Manual trigger for a specific company (admin use) */
    @Transactional
    public void runForCompany(UUID companyId, int fromYear) {
        int toYear = fromYear + 1;
        List<LeaveBalance> oldBalances = balanceRepo.findAll().stream()
                .filter(b -> b.getYear() == fromYear && b.getCompanyId().equals(companyId))
                .toList();

        for (LeaveBalance old : oldBalances) {
            LeaveType lt = leaveTypeRepo.findByIdAndCompanyId(old.getLeaveTypeId(), companyId).orElse(null);
            if (lt == null || !Boolean.TRUE.equals(lt.getIsCarryForwardAllowed())) continue;

            double remaining = old.getRemainingDays();
            if (remaining <= 0) continue;

            double carryDays = lt.getMaxCarryForwardDays() != null
                    ? Math.min(remaining, lt.getMaxCarryForwardDays()) : remaining;

            LeaveBalance newBalance = balanceRepo
                    .findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                            old.getEmployeeId(), old.getLeaveTypeId(), companyId, toYear)
                    .orElseGet(() -> {
                        LeaveBalance b = new LeaveBalance();
                        b.setEmployeeId(old.getEmployeeId());
                        b.setLeaveTypeId(old.getLeaveTypeId());
                        b.setLeaveTypeName(old.getLeaveTypeName());
                        b.setYear(toYear);
                        b.setTotalDays(lt.getDefaultDaysPerYear().doubleValue());
                        b.setUsedDays(0.0);
                        b.setPendingDays(0.0);
                        b.setCarriedForwardDays(0.0);
                        b.setCompanyId(companyId);
                        return b;
                    });

            newBalance.setCarriedForwardDays(newBalance.getCarriedForwardDays() + carryDays);
            newBalance.setTotalDays(newBalance.getTotalDays() + carryDays);
            balanceRepo.save(newBalance);
        }
    }
}
