package com.platform.leave.request.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "leave_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveRequest extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "leave_type_name")
    private String leaveTypeName;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "number_of_days", nullable = false)
    private Double numberOfDays;

    @Enumerated(EnumType.STRING)
    @Column(name = "session")
    private Session session = Session.FULL_DAY;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LeaveStatus status = LeaveStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private LocalDate approvedAt;

    @Column(name = "rejection_remarks")
    private String rejectionRemarks;

    @Column(name = "cancelled_at")
    private LocalDate cancelledAt;

    public enum LeaveStatus  { PENDING, APPROVED, REJECTED, CANCELLED }
    public enum Session      { FULL_DAY, FIRST_HALF, SECOND_HALF }
}
