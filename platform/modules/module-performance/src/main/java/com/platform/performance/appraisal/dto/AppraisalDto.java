package com.platform.performance.appraisal.dto;

import com.platform.performance.appraisal.entity.Appraisal.CycleType;
import com.platform.performance.appraisal.entity.Appraisal.AppraisalStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class AppraisalDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID employeeId;
        @NotNull private UUID reviewerId;
        @NotBlank private String cycleName;
        @NotNull private Integer cycleYear;
        @NotNull private CycleType cycleType;
        @NotNull private LocalDate reviewStartDate;
        @NotNull private LocalDate reviewEndDate;
    }

    @Data
    public static class SelfReviewRequest {
        @NotNull private Double selfRating;
        private String selfComments;
    }

    @Data
    public static class ManagerReviewRequest {
        @NotNull private Double managerRating;
        private String managerComments;
        private Double incrementPercent;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private UUID reviewerId;
        private String cycleName;
        private Integer cycleYear;
        private CycleType cycleType;
        private LocalDate reviewStartDate;
        private LocalDate reviewEndDate;
        private Double selfRating;
        private Double managerRating;
        private Double finalRating;
        private String selfComments;
        private String managerComments;
        private AppraisalStatus status;
        private Double incrementPercent;
        private LocalDateTime createdAt;
    }
}
