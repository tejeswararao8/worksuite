package com.platform.attendance.regularization.repository;

import com.platform.attendance.regularization.entity.Regularization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegularizationRepository extends JpaRepository<Regularization, UUID> {
    Page<Regularization> findByCompanyId(UUID companyId, Pageable pageable);
    List<Regularization> findByEmployeeIdAndCompanyId(UUID employeeId, UUID companyId);
    Optional<Regularization> findByIdAndCompanyId(UUID id, UUID companyId);
    Page<Regularization> findByCompanyIdAndStatus(UUID companyId, Regularization.RegularizationStatus status, Pageable pageable);
}
