package com.platform.timesheet.log.dto;

import com.platform.timesheet.log.entity.TimesheetLog.WorkType;
import com.platform.timesheet.log.entity.TimesheetLog.LogStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class TimesheetLogDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID employeeId;
        private UUID projectId;
        private UUID taskId;
        @NotNull private LocalDate logDate;
        @NotNull private Double hoursLogged;
        private String description;
        private WorkType workType = WorkType.REGULAR;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private UUID projectId;
        private UUID taskId;
        private LocalDate logDate;
        private Double hoursLogged;
        private String description;
        private WorkType workType;
        private LogStatus status;
        private LocalDateTime createdAt;
    }
}
