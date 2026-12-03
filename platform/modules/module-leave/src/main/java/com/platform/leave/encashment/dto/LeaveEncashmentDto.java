package com.platform.leave.encashment.dto;

import com.platform.leave.encashment.entity.LeaveEncashment.EncashmentStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveEncashmentDto {
    private UUID id;
    private UUID employeeId;
    private UUID leaveTypeId;
    private String leaveTypeName;
    private Integer year;
    private Double daysEncashed;
    private Double amountPerDay;
    private Double totalAmount;
    private String currency;
    private EncashmentStatus status;
    private UUID approvedBy;
    private LocalDateTime approvedAt;
    private LocalDateTime processedAt;
    private String remarks;
}
