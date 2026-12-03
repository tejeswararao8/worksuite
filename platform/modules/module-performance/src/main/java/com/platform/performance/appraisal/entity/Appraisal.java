package com.platform.performance.appraisal.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "appraisals")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Appraisal extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "reviewer_id", nullable = false)
    private UUID reviewerId;

    @Column(name = "cycle_name", nullable = false)
    private String cycleName;

    @Column(name = "cycle_year", nullable = false)
    private Integer cycleYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "cycle_type", nullable = false)
    private CycleType cycleType;

    @Column(name = "review_start_date", nullable = false)
    private LocalDate reviewStartDate;

    @Column(name = "review_end_date", nullable = false)
    private LocalDate reviewEndDate;

    @Column(name = "self_rating")
    private Double selfRating;

    @Column(name = "manager_rating")
    private Double managerRating;

    @Column(name = "final_rating")
    private Double finalRating;

    @Column(name = "self_comments", columnDefinition = "TEXT")
    private String selfComments;

    @Column(name = "manager_comments", columnDefinition = "TEXT")
    private String managerComments;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AppraisalStatus status = AppraisalStatus.PENDING;

    @Column(name = "increment_percent")
    private Double incrementPercent;

    public enum CycleType { ANNUAL, HALF_YEARLY, QUARTERLY }
    public enum AppraisalStatus { PENDING, SELF_REVIEW, MANAGER_REVIEW, COMPLETED, CANCELLED }
}
