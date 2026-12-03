package com.platform.recruitment.job.repository;

import com.platform.recruitment.job.entity.JobPosting;
import com.platform.recruitment.job.entity.JobPosting.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {
    Page<JobPosting> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    Page<JobPosting> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, JobStatus status, Pageable pageable);
    Optional<JobPosting> findByIdAndCompanyIdAndIsActiveTrue(UUID id, UUID companyId);
}
