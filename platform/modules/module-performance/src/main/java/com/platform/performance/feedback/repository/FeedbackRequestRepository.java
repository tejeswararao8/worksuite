package com.platform.performance.feedback.repository;

import com.platform.performance.feedback.entity.FeedbackRequest;
import com.platform.performance.feedback.entity.FeedbackRequest.FeedbackStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeedbackRequestRepository extends JpaRepository<FeedbackRequest, UUID> {
    List<FeedbackRequest> findByCycleIdAndSubjectIdAndCompanyId(UUID cycleId, UUID subjectId, UUID companyId);
    List<FeedbackRequest> findByReviewerIdAndCompanyIdAndIsActiveTrue(UUID reviewerId, UUID companyId);
    Optional<FeedbackRequest> findByIdAndCompanyId(UUID id, UUID companyId);
    boolean existsByCycleIdAndSubjectIdAndReviewerIdAndCompanyId(UUID cycleId, UUID subjectId, UUID reviewerId, UUID companyId);

    @Query("SELECT AVG(f.rating) FROM FeedbackRequest f WHERE f.cycleId = :cycleId AND f.subjectId = :subjectId AND f.status = 'SUBMITTED'")
    Double avgRatingByCycleAndSubject(UUID cycleId, UUID subjectId);

    long countByCycleIdAndSubjectIdAndCompanyId(UUID cycleId, UUID subjectId, UUID companyId);
    long countByCycleIdAndSubjectIdAndStatusAndCompanyId(UUID cycleId, UUID subjectId, FeedbackStatus status, UUID companyId);
}
