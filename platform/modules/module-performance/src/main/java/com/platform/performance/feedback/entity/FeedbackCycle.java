package com.platform.performance.feedback.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "feedback_cycles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeedbackCycle extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "cycle_year", nullable = false)
    private Integer cycleYear;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CycleStatus status = CycleStatus.ACTIVE;

    public enum CycleStatus { ACTIVE, CLOSED }
}
