package com.platform.attendance.overtime.dto;

import com.platform.attendance.overtime.entity.OvertimeRequest.OvertimeStatus;
import com.platform.attendance.overtime.entity.OvertimeRequest.OvertimeType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class OvertimeDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID employeeId;
        @NotNull private LocalDate date;
        @NotNull private LocalTime startTime;
        @NotNull private LocalTime endTime;
        @NotNull private OvertimeType type;
        private String reason;
    }

    @Data
    public static class ApprovalRequest {
        @NotNull private OvertimeStatus status;
        private String approverRemarks;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;
        private BigDecimal overtimeHours;
        private OvertimeType type;
        private String reason;
        private OvertimeStatus status;
        private UUID approvedBy;
        private String approverRemarks;
        private LocalDateTime createdAt;
    }
}
