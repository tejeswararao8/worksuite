package com.platform.leave.leavetype.repository;

import com.platform.leave.leavetype.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, UUID> {
    List<LeaveType> findByCompanyId(UUID companyId);
    Optional<LeaveType> findByIdAndCompanyId(UUID id, UUID companyId);
    boolean existsByCodeAndCompanyId(String code, UUID companyId);
}
