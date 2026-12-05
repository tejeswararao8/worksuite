package com.platform.leave.leavetype.dto;

import com.platform.leave.leavetype.entity.LeaveType;
import lombok.*;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveTypeDto {
    private UUID id;
    private String name;
    private String code;
    private String description;
    private Integer defaultDaysPerYear;
    private Boolean isCarryForwardAllowed;
    private Integer maxCarryForwardDays;
    private Boolean isEncashmentAllowed;
    private Boolean isPaid;
    private Boolean requiresDocument;
    private Integer minNoticeDays;
    private LeaveType.ApplicableGender applicableGender;
    private Boolean active;
}
