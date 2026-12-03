package com.platform.attendance.roster.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "shift_swap_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShiftSwapRequest extends BaseEntity {

    @Column(name = "requester_id", nullable = false)
    private UUID requesterId;

    @Column(name = "target_employee_id", nullable = false)
    private UUID targetEmployeeId;

    @Column(name = "requester_date", nullable = false)
    private LocalDate requesterDate;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SwapStatus status = SwapStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    public enum SwapStatus { PENDING, ACCEPTED, REJECTED, CANCELLED }
}
