package com.platform.leave.request.dto;

import com.platform.leave.request.entity.LeaveRequest;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveRequestDto {
    private UUID id;
    private UUID employeeId;
    private UUID leaveTypeId;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double numberOfDays;
    private LeaveRequest.Session session;
    private String reason;
    private LeaveRequest.LeaveStatus status;
    private UUID approvedBy;
    private LocalDate approvedAt;
    private String rejectionRemarks;
    /** Filled for approver views (pending approvals); null elsewhere. */
    private String employeeName;
}
