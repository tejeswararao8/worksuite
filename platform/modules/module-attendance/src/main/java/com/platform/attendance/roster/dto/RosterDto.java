package com.platform.attendance.roster.dto;

import com.platform.attendance.roster.entity.ShiftRoster.RosterStatus;
import com.platform.attendance.roster.entity.ShiftSwapRequest.SwapStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class RosterDto {

    @Data
    public static class AssignRequest {
        @NotNull private UUID employeeId;
        @NotNull private UUID shiftId;
        @NotNull private LocalDate rosterDate;
        private Boolean isWeekOff;
        private String notes;
    }

    @Data
    public static class BulkAssignRequest {
        @NotNull private List<UUID> employeeIds;
        @NotNull private UUID shiftId;
        @NotNull private LocalDate weekStartDate;
        private List<LocalDate> weekOffDates;
    }

    @Data
    public static class SwapRequest {
        @NotNull private UUID targetEmployeeId;
        @NotNull private LocalDate requesterDate;
        @NotNull private LocalDate targetDate;
        private String reason;
    }

    @Data
    public static class SwapApprovalRequest {
        @NotNull private SwapStatus status;
    }

    @Data
    public static class RosterResponse {
        private UUID id;
        private UUID employeeId;
        private UUID shiftId;
        private String shiftName;
        private LocalDate rosterDate;
        private LocalDate weekStartDate;
        private RosterStatus status;
        private Boolean isWeekOff;
        private String notes;
        private LocalDateTime createdAt;
    }

    @Data
    public static class SwapResponse {
        private UUID id;
        private UUID requesterId;
        private UUID targetEmployeeId;
        private LocalDate requesterDate;
        private LocalDate targetDate;
        private String reason;
        private SwapStatus status;
        private UUID approvedBy;
        private LocalDateTime createdAt;
    }
}
