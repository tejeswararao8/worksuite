package com.platform.leave.compoff.dto;

import com.platform.leave.compoff.entity.CompOffRequest.CompOffStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompOffDto {
    private UUID id;
    private UUID employeeId;
    private LocalDate workDate;
    private Double hoursWorked;
    private Double daysCredited;
    private String reason;
    private CompOffStatus status;
    private UUID approvedBy;
    private LocalDateTime approvedAt;
    private LocalDate expiryDate;
}
