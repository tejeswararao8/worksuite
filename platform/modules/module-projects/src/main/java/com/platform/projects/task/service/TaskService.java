package com.platform.projects.task.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.projects.task.dto.TaskDto;
import com.platform.projects.task.entity.Task;
import com.platform.projects.task.repository.TaskRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository repository;
    private final NotificationService notificationService;

    @Auditable(entity = "Task", action = AuditLog.AuditAction.CREATE)
    public TaskDto.Response create(TaskDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Task task = Task.builder()
            .projectId(req.getProjectId()).parentTaskId(req.getParentTaskId())
            .title(req.getTitle()).description(req.getDescription())
            .assigneeId(req.getAssigneeId()).reporterId(req.getReporterId())
            .status(Task.TaskStatus.TODO)
            .priority(req.getPriority() != null ? req.getPriority() : Task.Priority.MEDIUM)
            .type(req.getType() != null ? req.getType() : Task.TaskType.TASK)
            .dueDate(req.getDueDate()).estimatedHours(req.getEstimatedHours())
            .loggedHours(0.0).storyPoints(req.getStoryPoints()).sprintId(req.getSprintId())
            .build();
        task.setCompanyId(companyId);
        Task saved = repository.save(task);
        if (req.getAssigneeId() != null) {
            notificationService.send(NotificationRequest.builder()
                .companyId(companyId).recipientId(req.getAssigneeId())
                .title("Task Assigned").message("You have been assigned: " + req.getTitle())
                .type(Notification.NotificationType.GENERAL)
                .referenceId(saved.getId().toString()).referenceType("TASK").build());
        }
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TaskDto.Response> listByProject(UUID projectId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByProjectIdAndCompanyIdAndIsActiveTrue(projectId, companyId, pageable).map(this::toResponse));
    }

    @Auditable(entity = "Task", action = AuditLog.AuditAction.UPDATE)
    public TaskDto.Response updateStatus(UUID id, TaskDto.UpdateStatusRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Task task = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Task"));
        task.setStatus(req.getStatus());
        return toResponse(repository.save(task));
    }

    @Auditable(entity = "Task", action = AuditLog.AuditAction.UPDATE)
    public TaskDto.Response logHours(UUID id, TaskDto.LogHoursRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Task task = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Task"));
        task.setLoggedHours((task.getLoggedHours() != null ? task.getLoggedHours() : 0) + req.getHours());
        return toResponse(repository.save(task));
    }

    @Auditable(entity = "Task", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Task task = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Task"));
        task.setIsActive(false);
        repository.save(task);
    }

    private TaskDto.Response toResponse(Task t) {
        TaskDto.Response r = new TaskDto.Response();
        r.setId(t.getId()); r.setProjectId(t.getProjectId()); r.setParentTaskId(t.getParentTaskId());
        r.setTitle(t.getTitle()); r.setDescription(t.getDescription());
        r.setAssigneeId(t.getAssigneeId()); r.setReporterId(t.getReporterId());
        r.setStatus(t.getStatus()); r.setPriority(t.getPriority()); r.setType(t.getType());
        r.setDueDate(t.getDueDate()); r.setEstimatedHours(t.getEstimatedHours());
        r.setLoggedHours(t.getLoggedHours()); r.setStoryPoints(t.getStoryPoints());
        r.setSprintId(t.getSprintId()); r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
