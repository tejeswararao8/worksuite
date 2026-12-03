package com.platform.performance.feedback.dto;

import com.platform.performance.feedback.entity.FeedbackCycle.CycleStatus;
import com.platform.performance.feedback.entity.FeedbackRequest.FeedbackStatus;
import com.platform.performance.feedback.entity.FeedbackRequest.ReviewerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class FeedbackDto {

    @Data
    public static class CreateCycleRequest {
        @NotBlank private String name;
        @NotNull private Integer cycleYear;
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate endDate;
    }

    @Data
    public static class AssignReviewersRequest {
        @NotNull private UUID cycleId;
        @NotNull private UUID subjectId;
        @NotNull private List<ReviewerAssignment> reviewers;
    }

    @Data
    public static class ReviewerAssignment {
        @NotNull private UUID reviewerId;
        @NotNull private ReviewerType reviewerType;
    }

    @Data
    public static class SubmitFeedbackRequest {
        @NotNull private Double rating;
        private String strengths;
        private String improvements;
        private String comments;
    }

    @Data
    public static class CycleResponse {
        private UUID id;
        private String name;
        private Integer cycleYear;
        private LocalDate startDate;
        private LocalDate endDate;
        private CycleStatus status;
        private LocalDateTime createdAt;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID cycleId;
        private String cycleName;
        private UUID subjectId;
        private UUID reviewerId;
        private ReviewerType reviewerType;
        private Double rating;
        private String strengths;
        private String improvements;
        private String comments;
        private FeedbackStatus status;
        private LocalDateTime createdAt;
    }

    @Data
    public static class SummaryResponse {
        private UUID subjectId;
        private UUID cycleId;
        private String cycleName;
        private Double averageRating;
        private long totalReviewers;
        private long submittedCount;
        private List<Response> feedbacks;
    }
}
