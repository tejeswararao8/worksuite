package com.platform.leave.balance.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/** Immutable audit record of a manual change to an employee's leave allocation. */
@Entity
@Table(name = "leave_balance_adjustments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveBalanceAdjustment extends BaseEntity {
    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;
    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;
    @Column(name = "year", nullable = false)
    private Integer year;
    @Column(name = "delta_days", nullable = false)
    private Double deltaDays;
    @Column(name = "previous_total_days", nullable = false)
    private Double previousTotalDays;
    @Column(name = "new_total_days", nullable = false)
    private Double newTotalDays;
    @Column(name = "reason", nullable = false, length = 500)
    private String reason;
    @Column(name = "adjusted_by")
    private UUID adjustedBy;
}
