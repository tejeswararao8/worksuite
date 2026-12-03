package com.platform.leave.encashment.repository;

import com.platform.leave.encashment.entity.LeaveEncashment;
import com.platform.leave.encashment.entity.LeaveEncashment.EncashmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveEncashmentRepository extends JpaRepository<LeaveEncashment, UUID> {
    List<LeaveEncashment> findByEmployeeIdAndCompanyId(UUID employeeId, UUID companyId);
    List<LeaveEncashment> findByCompanyIdAndStatus(UUID companyId, EncashmentStatus status);
    Optional<LeaveEncashment> findByIdAndCompanyId(UUID id, UUID companyId);
    boolean existsByEmployeeIdAndLeaveTypeIdAndYearAndCompanyId(UUID employeeId, UUID leaveTypeId, int year, UUID companyId);
}
