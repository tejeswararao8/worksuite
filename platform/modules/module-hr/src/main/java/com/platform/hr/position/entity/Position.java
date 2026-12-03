package com.platform.hr.position.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "positions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Position extends BaseEntity {

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "designation_id")
    private UUID designationId;

    @Column(name = "reports_to_position_id")
    private UUID reportsToPositionId;

    @Column(name = "filled_by_employee_id")
    private UUID filledByEmployeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PositionStatus status = PositionStatus.OPEN;

    @Column(name = "headcount")
    private Integer headcount = 1;

    @Column(name = "filled_count")
    private Integer filledCount = 0;

    @Column(name = "target_fill_date")
    private LocalDate targetFillDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type")
    private EmploymentType employmentType = EmploymentType.FULL_TIME;

    public enum PositionStatus { OPEN, FILLED, ON_HOLD, CLOSED }
    public enum EmploymentType { FULL_TIME, PART_TIME, CONTRACT, INTERN }
}
