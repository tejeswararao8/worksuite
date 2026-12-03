package com.platform.leave.policy.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "leave_policies")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeavePolicy extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    // Accrual
    @Enumerated(EnumType.STRING)
    @Column(name = "accrual_type", nullable = false)
    private AccrualType accrualType = AccrualType.ANNUAL;

    @Column(name = "accrual_day_of_month")
    private Integer accrualDayOfMonth = 1;

    // Pro-rata for new joiners
    @Column(name = "pro_rata_enabled", nullable = false)
    private Boolean proRataEnabled = true;

    @Column(name = "pro_rata_basis")
    @Enumerated(EnumType.STRING)
    private ProRataBasis proRataBasis = ProRataBasis.MONTHLY;

    // Carry-forward
    @Column(name = "carry_forward_enabled", nullable = false)
    private Boolean carryForwardEnabled = false;

    @Column(name = "max_carry_forward_days")
    private Integer maxCarryForwardDays = 0;

    @Column(name = "carry_forward_expiry_months")
    private Integer carryForwardExpiryMonths = 3;

    // Encashment
    @Column(name = "encashment_enabled", nullable = false)
    private Boolean encashmentEnabled = false;

    @Column(name = "max_encashment_days_per_year")
    private Integer maxEncashmentDaysPerYear = 0;

    // Negative balance
    @Column(name = "allow_negative_balance", nullable = false)
    private Boolean allowNegativeBalance = false;

    @Column(name = "max_negative_days")
    private Integer maxNegativeDays = 0;

    // Sandwich rule
    @Column(name = "sandwich_rule_enabled", nullable = false)
    private Boolean sandwichRuleEnabled = false;

    public enum AccrualType { ANNUAL, MONTHLY, QUARTERLY }
    public enum ProRataBasis { MONTHLY, DAILY }
}
