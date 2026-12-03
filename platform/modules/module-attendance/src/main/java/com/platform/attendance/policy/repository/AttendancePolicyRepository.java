package com.platform.attendance.policy.repository;

import com.platform.attendance.policy.entity.AttendancePolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendancePolicyRepository extends JpaRepository<AttendancePolicy, UUID> {
    List<AttendancePolicy> findByCompanyIdAndIsActiveTrue(UUID companyId);
    Optional<AttendancePolicy> findByCompanyIdAndIsDefaultTrue(UUID companyId);
    Optional<AttendancePolicy> findByIdAndCompanyId(UUID id, UUID companyId);
}
