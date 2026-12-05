package com.platform.leave.holiday.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "holidays")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Holiday extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(name = "holiday_type", nullable = false)
    private HolidayType holidayType = HolidayType.NATIONAL;

    @Column(name = "description")
    private String description;

    /** Null = applies to every branch. */
    @Column(name = "branch_id")
    private java.util.UUID branchId;

    @Column(name = "year", nullable = false)
    private Integer year;

    public enum HolidayType { NATIONAL, COMPANY, OPTIONAL }
}

