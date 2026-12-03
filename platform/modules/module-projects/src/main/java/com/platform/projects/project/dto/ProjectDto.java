package com.platform.projects.project.dto;

import com.platform.projects.project.entity.Project.ProjectStatus;
import com.platform.projects.project.entity.Project.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class ProjectDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String name;
        private String description;
        @NotNull private UUID ownerId;
        private LocalDate startDate;
        private LocalDate endDate;
        private Priority priority;
        private String color;
    }

    @Data
    public static class Response {
        private UUID id;
        private String name;
        private String description;
        private UUID ownerId;
        private LocalDate startDate;
        private LocalDate endDate;
        private ProjectStatus status;
        private Priority priority;
        private String color;
        private LocalDateTime createdAt;
    }
}
