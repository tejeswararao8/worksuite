package com.platform.attendance.attendance.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "attendance_logs",
    uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "date", "company_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceLog extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "clock_in")
    private LocalTime clockIn;

    @Column(name = "clock_out")
    private LocalTime clockOut;

    @Column(name = "working_hours", precision = 4, scale = 2)
    private BigDecimal workingHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AttendanceStatus status = AttendanceStatus.ABSENT;

    @Column(name = "is_late")
    private Boolean isLate = false;

    @Column(name = "late_minutes")
    private Integer lateMinutes;

    @Column(name = "shift_id")
    private UUID shiftId;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "source")
    @Enumerated(EnumType.STRING)
    private AttendanceSource source = AttendanceSource.WEB;

    public enum AttendanceStatus { PRESENT, ABSENT, WFH, HALF_DAY, HOLIDAY, LEAVE, WEEKEND }
    public enum AttendanceSource { WEB, MOBILE, BIOMETRIC, MANUAL }
}
