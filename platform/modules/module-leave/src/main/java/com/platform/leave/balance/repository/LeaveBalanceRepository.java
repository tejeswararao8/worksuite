package com.platform.leave.balance.repository;

import com.platform.leave.balance.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, UUID> {
    List<LeaveBalance> findByEmployeeIdAndCompanyIdAndYear(UUID employeeId, UUID companyId, int year);
    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(UUID employeeId, UUID leaveTypeId, UUID companyId, int year);
    /** Used by the year-end carry-forward scheduler — scoped to one tenant and year. */
    List<LeaveBalance> findByCompanyIdAndYear(UUID companyId, int year);
}
