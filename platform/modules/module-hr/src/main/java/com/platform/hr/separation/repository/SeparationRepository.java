package com.platform.hr.separation.repository;

import com.platform.hr.separation.entity.SeparationRequest;
import com.platform.hr.separation.entity.SeparationRequest.SeparationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SeparationRepository extends JpaRepository<SeparationRequest, UUID> {
    Page<SeparationRequest> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    Optional<SeparationRequest> findByIdAndCompanyId(UUID id, UUID companyId);
    Optional<SeparationRequest> findByEmployeeIdAndCompanyIdAndStatusNotIn(UUID employeeId, UUID companyId, List<SeparationStatus> statuses);
    List<SeparationRequest> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, SeparationStatus status);
}
