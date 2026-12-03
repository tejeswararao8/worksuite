package com.platform.projects.project.repository;

import com.platform.projects.project.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    Page<Project> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    Page<Project> findByOwnerIdAndCompanyIdAndIsActiveTrue(UUID ownerId, UUID companyId, Pageable pageable);
    Optional<Project> findByIdAndCompanyIdAndIsActiveTrue(UUID id, UUID companyId);
}
