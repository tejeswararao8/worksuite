package com.platform.performance.goal.repository;

import com.platform.performance.goal.entity.Goal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoalRepository extends JpaRepository<Goal, UUID> {
    Page<Goal> findByEmployeeIdAndCompanyIdAndIsActiveTrue(UUID employeeId, UUID companyId, Pageable pageable);
    List<Goal> findByEmployeeIdAndCompanyIdAndCycleYearAndIsActiveTrue(UUID employeeId, UUID companyId, Integer year);
    Optional<Goal> findByIdAndCompanyId(UUID id, UUID companyId);
}
