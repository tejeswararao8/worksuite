package com.platform.attendance.policy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

public class AttendancePolicyDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String name;
        private Boolean isDefault;
        private Integer gracePeriodMinutes;
        private Integer lateMarkAfterMinutes;
        private Integer lateMarksBeforeLop;
        private Double halfDayThresholdHours;
        private Double fullDayThresholdHours;
        private Double overtimeEligibleAfterHours;
        private Double weekendOvertimeMultiplier;
        private Double holidayOvertimeMultiplier;
        private Integer maxRegularizationPerMonth;
        private Integer regularizationWindowDays;
        private Integer workDaysPerWeek;
        private String weeklyOffDays;
    }

    @Data
    public static class Response {
        private UUID id;
        private String name;
        private Boolean isDefault;
        private Integer gracePeriodMinutes;
        private Integer lateMarkAfterMinutes;
        private Integer lateMarksBeforeLop;
        private Double halfDayThresholdHours;
        private Double fullDayThresholdHours;
        private Double overtimeEligibleAfterHours;
        private Double weekendOvertimeMultiplier;
        private Double holidayOvertimeMultiplier;
        private Integer maxRegularizationPerMonth;
        private Integer regularizationWindowDays;
        private Integer workDaysPerWeek;
        private String weeklyOffDays;
        private LocalDateTime createdAt;
    }
}
