package com.platform.performance.appraisal.repository;

import com.platform.performance.appraisal.entity.Appraisal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppraisalRepository extends JpaRepository<Appraisal, UUID> {
    Page<Appraisal> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    List<Appraisal> findByEmployeeIdAndCompanyIdAndIsActiveTrue(UUID employeeId, UUID companyId);
    Optional<Appraisal> findByIdAndCompanyId(UUID id, UUID companyId);
    boolean existsByEmployeeIdAndCompanyIdAndCycleYearAndCycleType(UUID employeeId, UUID companyId, Integer year, Appraisal.CycleType type);
}
