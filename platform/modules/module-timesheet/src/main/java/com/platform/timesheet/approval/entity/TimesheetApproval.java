package com.platform.timesheet.approval.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "timesheet_approvals")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TimesheetApproval extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Column(name = "week_end_date", nullable = false)
    private LocalDate weekEndDate;

    @Column(name = "total_hours", nullable = false)
    private Double totalHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApprovalStatus status = ApprovalStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private LocalDate approvedAt;

    @Column(name = "remarks")
    private String remarks;

    public enum ApprovalStatus { PENDING, APPROVED, REJECTED }
}
