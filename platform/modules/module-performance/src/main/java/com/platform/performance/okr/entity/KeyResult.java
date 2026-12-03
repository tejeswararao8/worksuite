package com.platform.performance.okr.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "okr_key_results")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KeyResult extends BaseEntity {

    @Column(name = "objective_id", nullable = false)
    private UUID objectiveId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    private MetricType metricType;

    @Column(name = "start_value")
    private Double startValue = 0.0;

    @Column(name = "target_value", nullable = false)
    private Double targetValue;

    @Column(name = "current_value")
    private Double currentValue = 0.0;

    @Column(name = "unit")
    private String unit;

    @Column(name = "progress")
    private Double progress = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private KeyResultStatus status = KeyResultStatus.IN_PROGRESS;

    public enum MetricType { NUMERIC, PERCENTAGE, BOOLEAN, CURRENCY }
    public enum KeyResultStatus { IN_PROGRESS, COMPLETED, MISSED, CANCELLED }
}
