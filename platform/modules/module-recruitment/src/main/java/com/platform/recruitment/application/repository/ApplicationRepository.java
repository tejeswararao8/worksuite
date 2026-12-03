package com.platform.recruitment.application.repository;

import com.platform.recruitment.application.entity.Application;
import com.platform.recruitment.application.entity.Application.ApplicationStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    Page<Application> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    Page<Application> findByJobPostingIdAndCompanyIdAndIsActiveTrue(UUID jobPostingId, UUID companyId, Pageable pageable);
    Page<Application> findByCompanyIdAndStageAndIsActiveTrue(UUID companyId, ApplicationStage stage, Pageable pageable);
    Optional<Application> findByIdAndCompanyId(UUID id, UUID companyId);
    boolean existsByCandidateEmailAndJobPostingIdAndCompanyId(String email, UUID jobPostingId, UUID companyId);
}
