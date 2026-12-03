package com.platform.attendance.overtime.repository;

import com.platform.attendance.overtime.entity.OvertimeRequest;
import com.platform.attendance.overtime.entity.OvertimeRequest.OvertimeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OvertimeRepository extends JpaRepository<OvertimeRequest, UUID> {
    Page<OvertimeRequest> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    List<OvertimeRequest> findByEmployeeIdAndCompanyIdAndIsActiveTrue(UUID employeeId, UUID companyId);
    Optional<OvertimeRequest> findByIdAndCompanyId(UUID id, UUID companyId);
    List<OvertimeRequest> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, OvertimeStatus status);
}
