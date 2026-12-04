package com.platform.hr.separation.dto;

import com.platform.hr.separation.entity.SeparationRequest.FnFStatus;
import com.platform.hr.separation.entity.SeparationRequest.NoticeBuyoutStatus;
import com.platform.hr.separation.entity.SeparationRequest.SeparationStatus;
import com.platform.hr.separation.entity.SeparationRequest.SeparationType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class SeparationDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID employeeId;
        @NotNull private SeparationType separationType;
        @NotNull private LocalDate resignationDate;
        @NotNull private LocalDate lastWorkingDay;
        private String reason;
    }

    @Data
    public static class ApprovalRequest {
        @NotNull private SeparationStatus status;
        private String hrRemarks;
    }

    @Data
    public static class ExitInterviewRequest {
        @NotNull private UUID exitInterviewerId;
        @NotNull private LocalDate exitInterviewDate;
        @NotNull private Integer overallExperienceRating;
        @NotNull private Boolean wouldRecommendCompany;
        private String exitFeedback;
    }

    @Data
    public static class FnFRequest {
        @NotNull private UUID fnfProcessedBy;
        @NotNull private LocalDate fnfProcessedDate;
    }

    @Data
    public static class NoticeBuyoutRequest {
        @NotNull private Integer buyoutDays;
        @NotNull private Double buyoutAmount;
    }

    @Data
    public static class NoticeBuyoutApprovalRequest {
        @NotNull private NoticeBuyoutStatus status;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private String employeeName;
        private SeparationType separationType;
        private LocalDate resignationDate;
        private LocalDate lastWorkingDay;
        private Integer noticePeriodDays;
        private String reason;
        private SeparationStatus status;
        private UUID approvedBy;
        private String hrRemarks;
        private Boolean exitInterviewDone;
        private UUID exitInterviewerId;
        private LocalDate exitInterviewDate;
        private Integer overallExperienceRating;
        private Boolean wouldRecommendCompany;
        private String exitFeedback;
        private FnFStatus fnfStatus;
        private UUID fnfProcessedBy;
        private LocalDate fnfProcessedDate;
        private Boolean noticeBuyoutRequested;
        private Integer noticeBuyoutDays;
        private Double noticeBuyoutAmount;
        private NoticeBuyoutStatus noticeBuyoutStatus;
        private UUID noticeBuyoutApprovedBy;
        private LocalDateTime createdAt;
    }
}
