package com.platform.hr.position.repository;

import com.platform.hr.position.entity.Position;
import com.platform.hr.position.entity.Position.PositionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionRepository extends JpaRepository<Position, UUID> {
    Page<Position> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    List<Position> findByDepartmentIdAndCompanyIdAndIsActiveTrue(UUID departmentId, UUID companyId);
    List<Position> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, PositionStatus status);
    Optional<Position> findByIdAndCompanyId(UUID id, UUID companyId);
    long countByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, PositionStatus status);
}
