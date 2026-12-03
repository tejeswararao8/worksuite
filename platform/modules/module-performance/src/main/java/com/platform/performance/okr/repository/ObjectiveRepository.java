package com.platform.performance.okr.repository;

import com.platform.performance.okr.entity.Objective;
import com.platform.performance.okr.entity.Objective.ObjectiveLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ObjectiveRepository extends JpaRepository<Objective, UUID> {
    Page<Objective> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    List<Objective> findByOwnerIdAndCompanyIdAndIsActiveTrue(UUID ownerId, UUID companyId);
    List<Objective> findByCompanyIdAndCycleYearAndCycleQuarterAndLevelAndIsActiveTrue(UUID companyId, Integer year, Integer quarter, ObjectiveLevel level);
    Optional<Objective> findByIdAndCompanyId(UUID id, UUID companyId);
}
