package com.platform.attendance.shift.dto;

import com.platform.attendance.shift.entity.Shift;
import lombok.*;

import java.time.LocalTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShiftDto {
    private UUID id;
    private String name;
    private String code;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer graceMinutes;
    private Integer workingHoursPerDay;
    private Shift.ShiftType shiftType;
    private String description;
}
