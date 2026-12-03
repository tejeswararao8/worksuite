package com.platform.leave.request.repository;

import com.platform.leave.request.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {
    Page<LeaveRequest> findByEmployeeIdAndCompanyId(UUID employeeId, UUID companyId, Pageable pageable);
    Page<LeaveRequest> findByCompanyIdAndStatus(UUID companyId, LeaveRequest.LeaveStatus status, Pageable pageable);
    Optional<LeaveRequest> findByIdAndCompanyId(UUID id, UUID companyId);
    Page<LeaveRequest> findByCompanyId(UUID companyId, Pageable pageable);
}
