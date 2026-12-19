package com.platform.leave.carryforward.service;

import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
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
     * Used only to enumerate active tenant IDs for the scheduler.
     * All balance queries remain scoped to one companyId at a time.
     */
    private final JdbcTemplate jdbc;

    /**
     * Runs on Jan 1 at 00:30 — carries forward eligible leave balances to the new year.
     * Iterates each tenant independently so no tenant can ever read or write another
     * tenant's balances.
     */
    @Scheduled(cron = "0 30 0 1 1 *")
    @Transactional
    public void runYearEndCarryForward() {
        int fromYear = LocalDate.now().getYear() - 1;
        int toYear   = LocalDate.now().getYear();
        log.info("Running year-end carry-forward from {} to {}", fromYear, toYear);

        List<UUID> tenantIds = jdbc.queryForList(
                "SELECT id FROM tenants WHERE is_active = true", UUID.class);

        for (UUID companyId : tenantIds) {
            try {
                runForCompany(companyId, fromYear);
            } catch (Exception e) {
                // Log and continue — one tenant failure must not block others
                log.error("Carry-forward failed for tenant {}: {}", companyId, e.getMessage(), e);
            }
        }
    }

    /** Manual trigger for a specific company (admin use). Also called by the scheduler. */
    @Transactional
    public void runForCompany(UUID companyId, int fromYear) {
        int toYear = fromYear + 1;
        // Scoped to one tenant — never touches another tenant's rows
        List<LeaveBalance> oldBalances = balanceRepo.findByCompanyIdAndYear(companyId, fromYear);

        for (LeaveBalance old : oldBalances) {
            LeaveType lt = leaveTypeRepo.findByIdAndCompanyId(old.getLeaveTypeId(), companyId)
                    .orElse(null);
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
            log.info("Carried forward {} days for employee {} leave type {} tenant {}",
                    carryDays, old.getEmployeeId(), lt.getName(), companyId);
        }
    }
}
