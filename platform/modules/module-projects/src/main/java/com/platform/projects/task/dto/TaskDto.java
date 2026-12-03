package com.platform.projects.task.dto;

import com.platform.projects.task.entity.Task.TaskStatus;
import com.platform.projects.task.entity.Task.Priority;
import com.platform.projects.task.entity.Task.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class TaskDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID projectId;
        private UUID parentTaskId;
        @NotBlank private String title;
        private String description;
        private UUID assigneeId;
        @NotNull private UUID reporterId;
        private Priority priority;
        private TaskType type;
        private LocalDate dueDate;
        private Double estimatedHours;
        private Integer storyPoints;
        private UUID sprintId;
    }

    @Data
    public static class UpdateStatusRequest {
        @NotNull private TaskStatus status;
    }

    @Data
    public static class LogHoursRequest {
        @NotNull private Double hours;
        private String description;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID projectId;
        private UUID parentTaskId;
        private String title;
        private String description;
        private UUID assigneeId;
        private UUID reporterId;
        private TaskStatus status;
        private Priority priority;
        private TaskType type;
        private LocalDate dueDate;
        private Double estimatedHours;
        private Double loggedHours;
        private Integer storyPoints;
        private UUID sprintId;
        private LocalDateTime createdAt;
    }
}
