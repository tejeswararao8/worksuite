package com.platform.hr.position.dto;

import com.platform.hr.position.entity.Position.EmploymentType;
import com.platform.hr.position.entity.Position.PositionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class PositionDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String title;
        @NotNull private UUID departmentId;
        private UUID designationId;
        private UUID reportsToPositionId;
        private Integer headcount;
        private LocalDate targetFillDate;
        private String description;
        private EmploymentType employmentType;
    }

    @Data
    public static class UpdateRequest {
        private String title;
        private UUID designationId;
        private UUID reportsToPositionId;
        private Integer headcount;
        private LocalDate targetFillDate;
        private String description;
        private PositionStatus status;
        private EmploymentType employmentType;
    }

    @Data
    public static class FillRequest {
        @NotNull private UUID employeeId;
    }

    @Data
    public static class Response {
        private UUID id;
        private String title;
        private UUID departmentId;
        private String departmentName;
        private UUID designationId;
        private String designationTitle;
        private UUID reportsToPositionId;
        private UUID filledByEmployeeId;
        private String filledByEmployeeName;
        private PositionStatus status;
        private Integer headcount;
        private Integer filledCount;
        private Integer openCount;
        private LocalDate targetFillDate;
        private String description;
        private EmploymentType employmentType;
        private LocalDateTime createdAt;
    }
}
