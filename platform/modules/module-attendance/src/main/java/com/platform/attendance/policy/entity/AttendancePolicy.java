package com.platform.attendance.policy.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "attendance_policies")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendancePolicy extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    // Late mark rules
    @Column(name = "grace_period_minutes", nullable = false)
    private Integer gracePeriodMinutes = 15;

    @Column(name = "late_mark_after_minutes", nullable = false)
    private Integer lateMarkAfterMinutes = 30;

    @Column(name = "late_marks_before_lop")
    private Integer lateMarksBeforeLop = 3;

    // Half-day rules
    @Column(name = "half_day_threshold_hours")
    private Double halfDayThresholdHours = 4.0;

    @Column(name = "full_day_threshold_hours")
    private Double fullDayThresholdHours = 8.0;

    // Overtime rules
    @Column(name = "overtime_eligible_after_hours")
    private Double overtimeEligibleAfterHours = 9.0;

    @Column(name = "weekend_overtime_multiplier")
    private Double weekendOvertimeMultiplier = 1.5;

    @Column(name = "holiday_overtime_multiplier")
    private Double holidayOvertimeMultiplier = 2.0;

    // Regularization rules
    @Column(name = "max_regularization_per_month")
    private Integer maxRegularizationPerMonth = 3;

    @Column(name = "regularization_window_days")
    private Integer regularizationWindowDays = 7;

    // Work week
    @Column(name = "work_days_per_week")
    private Integer workDaysPerWeek = 5;

    @Column(name = "weekly_off_days")
    private String weeklyOffDays = "SATURDAY,SUNDAY";
}
