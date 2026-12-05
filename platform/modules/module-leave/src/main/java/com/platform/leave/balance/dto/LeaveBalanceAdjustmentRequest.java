package com.platform.leave.balance.dto;

import lombok.*;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveBalanceAdjustmentRequest {
    private UUID leaveTypeId;
    private Integer year;
    private Double deltaDays;
    private String reason;
}
