package com.platform.leave.leavetype.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "leave_types")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveType extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "description")
    private String description;

    @Column(name = "default_days_per_year", nullable = false)
    private Integer defaultDaysPerYear;

    @Column(name = "is_carry_forward_allowed")
    private Boolean isCarryForwardAllowed = false;

    @Column(name = "max_carry_forward_days")
    private Integer maxCarryForwardDays = 0;

    @Column(name = "is_encashment_allowed")
    private Boolean isEncashmentAllowed = false;

    @Column(name = "is_paid")
    private Boolean isPaid = true;

    @Column(name = "requires_document")
    private Boolean requiresDocument = false;

    @Column(name = "min_notice_days")
    private Integer minNoticeDays = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "applicable_gender")
    private ApplicableGender applicableGender = ApplicableGender.ALL;

    public enum ApplicableGender { ALL, MALE, FEMALE }
}
