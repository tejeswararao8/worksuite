package com.platform.performance.goal.dto;

import com.platform.performance.goal.entity.Goal.GoalStatus;
import com.platform.performance.goal.entity.Goal.GoalCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class GoalDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID employeeId;
        @NotBlank private String title;
        private String description;
        private Double targetValue;
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate dueDate;
        private GoalCategory category;
        @NotNull private Integer cycleYear;
        private Integer cycleQuarter;
    }

    @Data
    public static class UpdateProgressRequest {
        @NotNull private Double achievedValue;
        private GoalStatus status;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private String title;
        private String description;
        private Double targetValue;
        private Double achievedValue;
        private LocalDate startDate;
        private LocalDate dueDate;
        private GoalStatus status;
        private GoalCategory category;
        private Integer cycleYear;
        private Integer cycleQuarter;
        private LocalDateTime createdAt;
    }
}
