package com.platform.leave.balance.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "leave_balances",
    uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "leave_type_id", "year", "company_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveBalance extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "leave_type_name")
    private String leaveTypeName;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "total_days", nullable = false)
    private Double totalDays = 0.0;

    @Column(name = "used_days", nullable = false)
    private Double usedDays = 0.0;

    @Column(name = "pending_days")
    private Double pendingDays = 0.0;

    @Column(name = "carried_forward_days")
    private Double carriedForwardDays = 0.0;

    public Double getRemainingDays() {
        return totalDays - usedDays - pendingDays;
    }
}
