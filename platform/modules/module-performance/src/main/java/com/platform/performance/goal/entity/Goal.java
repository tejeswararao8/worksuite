package com.platform.performance.goal.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "performance_goals")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Goal extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "target_value")
    private Double targetValue;

    @Column(name = "achieved_value")
    private Double achievedValue;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GoalStatus status = GoalStatus.IN_PROGRESS;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private GoalCategory category;

    @Column(name = "cycle_year", nullable = false)
    private Integer cycleYear;

    @Column(name = "cycle_quarter")
    private Integer cycleQuarter;

    public enum GoalStatus { IN_PROGRESS, COMPLETED, MISSED, CANCELLED }
    public enum GoalCategory { PERFORMANCE, LEARNING, BEHAVIOUR, BUSINESS }
}
