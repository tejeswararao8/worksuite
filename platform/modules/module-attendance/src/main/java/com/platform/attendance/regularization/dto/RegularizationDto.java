package com.platform.attendance.regularization.dto;

import com.platform.attendance.regularization.entity.Regularization;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegularizationDto {
    private UUID id;
    private UUID employeeId;
    private LocalDate date;
    private LocalTime requestedClockIn;
    private LocalTime requestedClockOut;
    private String reason;
    private Regularization.RegularizationStatus status;
    private UUID approvedBy;
    private String remarks;
    private LocalDateTime reviewedAt;
    private LocalTime previousClockIn;
    private LocalTime previousClockOut;
    private LocalDateTime createdAt;
}
