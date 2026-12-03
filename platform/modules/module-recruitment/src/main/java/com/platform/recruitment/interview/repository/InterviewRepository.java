package com.platform.recruitment.interview.repository;

import com.platform.recruitment.interview.entity.Interview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewRepository extends JpaRepository<Interview, UUID> {
    List<Interview> findByApplicationIdAndCompanyId(UUID applicationId, UUID companyId);
    Page<Interview> findByInterviewerIdAndCompanyIdAndIsActiveTrue(UUID interviewerId, UUID companyId, Pageable pageable);
    Optional<Interview> findByIdAndCompanyId(UUID id, UUID companyId);
}
