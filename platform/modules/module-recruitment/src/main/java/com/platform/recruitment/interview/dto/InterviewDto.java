package com.platform.recruitment.interview.dto;

import com.platform.recruitment.interview.entity.Interview.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

public class InterviewDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID applicationId;
        @NotNull private UUID interviewerId;
        @NotNull private LocalDateTime scheduledAt;
        private Integer durationMinutes = 60;
        @NotNull private InterviewMode mode;
        private String meetingLink;
        private String location;
        @NotNull private InterviewRound round;
    }

    @Data
    public static class FeedbackRequest {
        private String feedback;
        private Double rating;
        private Recommendation recommendation;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID applicationId;
        private UUID interviewerId;
        private LocalDateTime scheduledAt;
        private Integer durationMinutes;
        private InterviewMode mode;
        private String meetingLink;
        private String location;
        private InterviewRound round;
        private InterviewStatus status;
        private String feedback;
        private Double rating;
        private Recommendation recommendation;
        private LocalDateTime createdAt;
    }
}
