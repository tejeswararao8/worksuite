package com.platform.recruitment.application.dto;

import com.platform.recruitment.application.entity.Application.ApplicationStage;
import com.platform.recruitment.application.entity.Application.ApplicationStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class ApplicationDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID jobPostingId;
        @NotBlank private String candidateName;
        @Email @NotBlank private String candidateEmail;
        private String candidatePhone;
        private String resumeUrl;
        private String coverLetter;
        private Integer experienceYears;
        private String currentCompany;
        private Double currentCtc;
        private Double expectedCtc;
        private Integer noticePeriodDays;
        private String source;
    }

    @Data
    public static class StageUpdateRequest {
        @NotNull private ApplicationStage stage;
        private String remarks;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID jobPostingId;
        private String candidateName;
        private String candidateEmail;
        private String candidatePhone;
        private String resumeUrl;
        private Integer experienceYears;
        private String currentCompany;
        private Double currentCtc;
        private Double expectedCtc;
        private Integer noticePeriodDays;
        private ApplicationStage stage;
        private ApplicationStatus status;
        private LocalDate appliedDate;
        private String source;
        private LocalDateTime createdAt;
    }
}
