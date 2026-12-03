package com.platform.attendance.attendance.dto;

import com.platform.attendance.attendance.entity.AttendanceLog;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceLogDto {
    private UUID id;
    private UUID employeeId;
    private LocalDate date;
    private LocalTime clockIn;
    private LocalTime clockOut;
    private BigDecimal workingHours;
    private AttendanceLog.AttendanceStatus status;
    private Boolean isLate;
    private Integer lateMinutes;
    private UUID shiftId;
    private String remarks;
    private AttendanceLog.AttendanceSource source;
}
