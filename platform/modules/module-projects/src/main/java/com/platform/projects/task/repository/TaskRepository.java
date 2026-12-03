package com.platform.projects.task.repository;

import com.platform.projects.task.entity.Task;
import com.platform.projects.task.entity.Task.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    Page<Task> findByProjectIdAndCompanyIdAndIsActiveTrue(UUID projectId, UUID companyId, Pageable pageable);
    List<Task> findByProjectIdAndCompanyIdAndStatusAndIsActiveTrue(UUID projectId, UUID companyId, TaskStatus status);
    Page<Task> findByAssigneeIdAndCompanyIdAndIsActiveTrue(UUID assigneeId, UUID companyId, Pageable pageable);
    Optional<Task> findByIdAndCompanyIdAndIsActiveTrue(UUID id, UUID companyId);
}
