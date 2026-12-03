package com.platform.leave.policy.dto;

import com.platform.leave.policy.entity.LeavePolicy.AccrualType;
import com.platform.leave.policy.entity.LeavePolicy.ProRataBasis;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

public class LeavePolicyDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String name;
        private Boolean isDefault;
        private AccrualType accrualType;
        private Integer accrualDayOfMonth;
        private Boolean proRataEnabled;
        private ProRataBasis proRataBasis;
        private Boolean carryForwardEnabled;
        private Integer maxCarryForwardDays;
        private Integer carryForwardExpiryMonths;
        private Boolean encashmentEnabled;
        private Integer maxEncashmentDaysPerYear;
        private Boolean allowNegativeBalance;
        private Integer maxNegativeDays;
        private Boolean sandwichRuleEnabled;
    }

    @Data
    public static class Response {
        private UUID id;
        private String name;
        private Boolean isDefault;
        private AccrualType accrualType;
        private Integer accrualDayOfMonth;
        private Boolean proRataEnabled;
        private ProRataBasis proRataBasis;
        private Boolean carryForwardEnabled;
        private Integer maxCarryForwardDays;
        private Integer carryForwardExpiryMonths;
        private Boolean encashmentEnabled;
        private Integer maxEncashmentDaysPerYear;
        private Boolean allowNegativeBalance;
        private Integer maxNegativeDays;
        private Boolean sandwichRuleEnabled;
        private LocalDateTime createdAt;
    }
}
