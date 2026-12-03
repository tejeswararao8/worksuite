package com.platform.performance.okr.repository;

import com.platform.performance.okr.entity.KeyResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface KeyResultRepository extends JpaRepository<KeyResult, UUID> {
    List<KeyResult> findByObjectiveIdAndIsActiveTrue(UUID objectiveId);
    Optional<KeyResult> findByIdAndCompanyId(UUID id, UUID companyId);
}
