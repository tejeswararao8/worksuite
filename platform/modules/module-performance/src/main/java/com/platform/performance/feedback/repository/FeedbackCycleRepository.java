package com.platform.performance.feedback.repository;

import com.platform.performance.feedback.entity.FeedbackCycle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FeedbackCycleRepository extends JpaRepository<FeedbackCycle, UUID> {
    Page<FeedbackCycle> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    Optional<FeedbackCycle> findByIdAndCompanyId(UUID id, UUID companyId);
}
