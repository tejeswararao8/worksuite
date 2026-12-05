package com.platform.leave.balance.repository;

import com.platform.leave.balance.entity.LeaveBalanceAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeaveBalanceAdjustmentRepository extends JpaRepository<LeaveBalanceAdjustment, UUID> {
    List<LeaveBalanceAdjustment> findByEmployeeIdAndCompanyIdOrderByCreatedAtDesc(UUID employeeId, UUID companyId);
}
