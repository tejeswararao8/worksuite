package com.platform.performance.okr.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "okr_objectives")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Objective extends BaseEntity {

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false)
    private ObjectiveLevel level;

    @Column(name = "cycle_year", nullable = false)
    private Integer cycleYear;

    @Column(name = "cycle_quarter", nullable = false)
    private Integer cycleQuarter;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "progress")
    private Double progress = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ObjectiveStatus status = ObjectiveStatus.ON_TRACK;

    @Column(name = "parent_objective_id")
    private UUID parentObjectiveId;

    public enum ObjectiveLevel { COMPANY, DEPARTMENT, TEAM, INDIVIDUAL }
    public enum ObjectiveStatus { ON_TRACK, AT_RISK, BEHIND, COMPLETED, CANCELLED }
}
