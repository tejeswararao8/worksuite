package com.platform.attendance.regularization.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "attendance_regularizations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Regularization extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "requested_clock_in")
    private LocalTime requestedClockIn;

    @Column(name = "requested_clock_out")
    private LocalTime requestedClockOut;

    @Column(name = "reason", nullable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RegularizationStatus status = RegularizationStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "remarks")
    private String remarks;

    public enum RegularizationStatus { PENDING, APPROVED, REJECTED }
}
