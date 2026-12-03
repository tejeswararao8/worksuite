package com.platform.hr.asset.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "asset_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssetHistory extends BaseEntity {

    @Column(name = "asset_id", nullable = false)
    private UUID assetId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;

    @Column(name = "employee_id")
    private UUID employeeId;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "performed_by")
    private UUID performedBy;

    @Column(name = "event_at", nullable = false)
    private LocalDateTime eventAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // repair-specific
    @Column(name = "vendor")
    private String vendor;

    @Column(name = "repair_cost")
    private Double repairCost;

    public enum EventType { CREATED, ASSIGNED, RETURNED, SENT_TO_REPAIR, REPAIRED, RETIRED, UPDATED }
}
