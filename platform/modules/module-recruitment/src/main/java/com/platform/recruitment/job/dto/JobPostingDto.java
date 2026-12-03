package com.platform.recruitment.job.dto;

import com.platform.recruitment.job.entity.JobPosting.JobStatus;
import com.platform.recruitment.job.entity.JobPosting.EmploymentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class JobPostingDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String title;
        private String description;
        private UUID departmentId;
        private UUID branchId;
        private UUID designationId;
        private UUID hiringManagerId;
        @NotNull private Integer openings;
        private EmploymentType employmentType;
        private LocalDate closingDate;
        private Integer minExperienceYears;
        private Integer maxExperienceYears;
        private Double minSalary;
        private Double maxSalary;
    }

    @Data
    public static class Response {
        private UUID id;
        private String title;
        private String description;
        private UUID departmentId;
        private UUID branchId;
        private UUID designationId;
        private UUID hiringManagerId;
        private Integer openings;
        private EmploymentType employmentType;
        private JobStatus status;
        private LocalDate postedDate;
        private LocalDate closingDate;
        private Integer minExperienceYears;
        private Integer maxExperienceYears;
        private Double minSalary;
        private Double maxSalary;
        private LocalDateTime createdAt;
    }
}
