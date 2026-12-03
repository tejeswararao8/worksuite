package com.platform.leave.compoff.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "comp_off_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompOffRequest extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "hours_worked", nullable = false)
    private Double hoursWorked;

    @Column(name = "days_credited", nullable = false)
    private Double daysCredited = 1.0;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CompOffStatus status = CompOffStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    public enum CompOffStatus { PENDING, APPROVED, REJECTED, EXPIRED, USED }
}
