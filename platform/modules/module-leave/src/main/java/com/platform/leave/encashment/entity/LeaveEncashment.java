package com.platform.leave.encashment.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "leave_encashments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveEncashment extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "leave_type_name")
    private String leaveTypeName;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "days_encashed", nullable = false)
    private Double daysEncashed;

    @Column(name = "amount_per_day", nullable = false)
    private Double amountPerDay;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount;

    @Column(name = "currency", nullable = false)
    private String currency = "AED";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EncashmentStatus status = EncashmentStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    public enum EncashmentStatus { PENDING, APPROVED, REJECTED, PROCESSED }
}
