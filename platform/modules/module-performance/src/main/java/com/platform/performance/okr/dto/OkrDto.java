package com.platform.performance.okr.dto;

import com.platform.performance.okr.entity.KeyResult.KeyResultStatus;
import com.platform.performance.okr.entity.KeyResult.MetricType;
import com.platform.performance.okr.entity.Objective.ObjectiveLevel;
import com.platform.performance.okr.entity.Objective.ObjectiveStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class OkrDto {

    @Data
    public static class CreateObjectiveRequest {
        @NotNull private UUID ownerId;
        @NotBlank private String title;
        private String description;
        @NotNull private ObjectiveLevel level;
        @NotNull private Integer cycleYear;
        @NotNull private Integer cycleQuarter;
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate endDate;
        private UUID parentObjectiveId;
    }

    @Data
    public static class CreateKeyResultRequest {
        @NotBlank private String title;
        private String description;
        @NotNull private MetricType metricType;
        private Double startValue;
        @NotNull private Double targetValue;
        private String unit;
    }

    @Data
    public static class UpdateProgressRequest {
        @NotNull private Double currentValue;
        private KeyResultStatus status;
    }

    @Data
    public static class CheckInRequest {
        @NotNull private UUID keyResultId;
        @NotNull private Double currentValue;
        private String note;
    }

    @Data
    public static class KeyResultResponse {
        private UUID id;
        private UUID objectiveId;
        private String title;
        private String description;
        private MetricType metricType;
        private Double startValue;
        private Double targetValue;
        private Double currentValue;
        private String unit;
        private Double progress;
        private KeyResultStatus status;
        private LocalDateTime createdAt;
    }

    @Data
    public static class ObjectiveResponse {
        private UUID id;
        private UUID ownerId;
        private String title;
        private String description;
        private ObjectiveLevel level;
        private Integer cycleYear;
        private Integer cycleQuarter;
        private LocalDate startDate;
        private LocalDate endDate;
        private Double progress;
        private ObjectiveStatus status;
        private UUID parentObjectiveId;
        private List<KeyResultResponse> keyResults;
        private LocalDateTime createdAt;
    }
}
