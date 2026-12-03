package com.platform.timesheet.approval.dto;

import com.platform.timesheet.approval.entity.TimesheetApproval.ApprovalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class TimesheetApprovalDto {

    @Data
    public static class SubmitRequest {
        @NotNull private UUID employeeId;
        @NotNull private LocalDate weekStartDate;
        @NotNull private LocalDate weekEndDate;
    }

    @Data
    public static class ReviewRequest {
        @NotNull private ApprovalStatus status;
        private String remarks;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private LocalDate weekStartDate;
        private LocalDate weekEndDate;
        private Double totalHours;
        private ApprovalStatus status;
        private UUID approvedBy;
        private LocalDate approvedAt;
        private String remarks;
        private LocalDateTime createdAt;
    }
}
