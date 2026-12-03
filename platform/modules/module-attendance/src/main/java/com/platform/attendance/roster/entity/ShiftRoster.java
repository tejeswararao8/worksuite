package com.platform.attendance.roster.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "shift_rosters",
    uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "roster_date", "company_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShiftRoster extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "shift_id", nullable = false)
    private UUID shiftId;

    @Column(name = "roster_date", nullable = false)
    private LocalDate rosterDate;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RosterStatus status = RosterStatus.SCHEDULED;

    @Column(name = "is_week_off")
    private Boolean isWeekOff = false;

    @Column(name = "notes")
    private String notes;

    public enum RosterStatus { SCHEDULED, CONFIRMED, SWAPPED, CANCELLED }
}
