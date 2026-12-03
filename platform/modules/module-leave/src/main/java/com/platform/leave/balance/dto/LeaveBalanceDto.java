package com.platform.leave.balance.dto;

import lombok.*;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveBalanceDto {
    private UUID id;
    private UUID employeeId;
    private UUID leaveTypeId;
    private String leaveTypeName;
    private Integer year;
    private Double totalDays;
    private Double usedDays;
    private Double pendingDays;
    private Double carriedForwardDays;
    private Double remainingDays;
}
