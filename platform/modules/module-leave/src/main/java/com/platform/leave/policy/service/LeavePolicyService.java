package com.platform.leave.policy.service;

import com.platform.api.PlatformException;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.leave.policy.dto.LeavePolicyDto;
import com.platform.leave.policy.entity.LeavePolicy;
import com.platform.leave.policy.repository.LeavePolicyRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class LeavePolicyService {

    private final LeavePolicyRepository repository;

    @Auditable(entity = "LeavePolicy", action = AuditLog.AuditAction.CREATE)
    public LeavePolicyDto.Response create(LeavePolicyDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (Boolean.TRUE.equals(req.getIsDefault())) clearDefault(companyId);

        LeavePolicy policy = LeavePolicy.builder()
            .name(req.getName())
            .isDefault(Boolean.TRUE.equals(req.getIsDefault()))
            .accrualType(req.getAccrualType() != null ? req.getAccrualType() : LeavePolicy.AccrualType.ANNUAL)
            .accrualDayOfMonth(req.getAccrualDayOfMonth() != null ? req.getAccrualDayOfMonth() : 1)
            .proRataEnabled(req.getProRataEnabled() != null ? req.getProRataEnabled() : true)
            .proRataBasis(req.getProRataBasis() != null ? req.getProRataBasis() : LeavePolicy.ProRataBasis.MONTHLY)
            .carryForwardEnabled(req.getCarryForwardEnabled() != null ? req.getCarryForwardEnabled() : false)
            .maxCarryForwardDays(req.getMaxCarryForwardDays() != null ? req.getMaxCarryForwardDays() : 0)
            .carryForwardExpiryMonths(req.getCarryForwardExpiryMonths() != null ? req.getCarryForwardExpiryMonths() : 3)
            .encashmentEnabled(req.getEncashmentEnabled() != null ? req.getEncashmentEnabled() : false)
            .maxEncashmentDaysPerYear(req.getMaxEncashmentDaysPerYear() != null ? req.getMaxEncashmentDaysPerYear() : 0)
            .allowNegativeBalance(req.getAllowNegativeBalance() != null ? req.getAllowNegativeBalance() : false)
            .maxNegativeDays(req.getMaxNegativeDays() != null ? req.getMaxNegativeDays() : 0)
            .sandwichRuleEnabled(req.getSandwichRuleEnabled() != null ? req.getSandwichRuleEnabled() : false)
            .build();
        policy.setCompanyId(companyId);
        return toResponse(repository.save(policy));
    }

    @Transactional(readOnly = true)
    public List<LeavePolicyDto.Response> list() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndIsActiveTrue(companyId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LeavePolicyDto.Response getDefault() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndIsDefaultTrue(companyId)
            .map(this::toResponse)
            .orElseThrow(() -> PlatformException.notFound("Default leave policy"));
    }

    @Auditable(entity = "LeavePolicy", action = AuditLog.AuditAction.UPDATE)
    public LeavePolicyDto.Response update(UUID id, LeavePolicyDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LeavePolicy policy = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("LeavePolicy"));
        if (Boolean.TRUE.equals(req.getIsDefault())) clearDefault(companyId);
        if (req.getName() != null)                      policy.setName(req.getName());
        if (req.getIsDefault() != null)                 policy.setIsDefault(req.getIsDefault());
        if (req.getAccrualType() != null)               policy.setAccrualType(req.getAccrualType());
        if (req.getAccrualDayOfMonth() != null)         policy.setAccrualDayOfMonth(req.getAccrualDayOfMonth());
        if (req.getProRataEnabled() != null)            policy.setProRataEnabled(req.getProRataEnabled());
        if (req.getProRataBasis() != null)              policy.setProRataBasis(req.getProRataBasis());
        if (req.getCarryForwardEnabled() != null)       policy.setCarryForwardEnabled(req.getCarryForwardEnabled());
        if (req.getMaxCarryForwardDays() != null)       policy.setMaxCarryForwardDays(req.getMaxCarryForwardDays());
        if (req.getCarryForwardExpiryMonths() != null)  policy.setCarryForwardExpiryMonths(req.getCarryForwardExpiryMonths());
        if (req.getEncashmentEnabled() != null)         policy.setEncashmentEnabled(req.getEncashmentEnabled());
        if (req.getMaxEncashmentDaysPerYear() != null)  policy.setMaxEncashmentDaysPerYear(req.getMaxEncashmentDaysPerYear());
        if (req.getAllowNegativeBalance() != null)       policy.setAllowNegativeBalance(req.getAllowNegativeBalance());
        if (req.getMaxNegativeDays() != null)           policy.setMaxNegativeDays(req.getMaxNegativeDays());
        if (req.getSandwichRuleEnabled() != null)       policy.setSandwichRuleEnabled(req.getSandwichRuleEnabled());
        return toResponse(repository.save(policy));
    }

    private void clearDefault(UUID companyId) {
        repository.findByCompanyIdAndIsDefaultTrue(companyId)
            .ifPresent(p -> { p.setIsDefault(false); repository.save(p); });
    }

    private LeavePolicyDto.Response toResponse(LeavePolicy p) {
        LeavePolicyDto.Response r = new LeavePolicyDto.Response();
        r.setId(p.getId()); r.setName(p.getName()); r.setIsDefault(p.getIsDefault());
        r.setAccrualType(p.getAccrualType()); r.setAccrualDayOfMonth(p.getAccrualDayOfMonth());
        r.setProRataEnabled(p.getProRataEnabled()); r.setProRataBasis(p.getProRataBasis());
        r.setCarryForwardEnabled(p.getCarryForwardEnabled()); r.setMaxCarryForwardDays(p.getMaxCarryForwardDays());
        r.setCarryForwardExpiryMonths(p.getCarryForwardExpiryMonths()); r.setEncashmentEnabled(p.getEncashmentEnabled());
        r.setMaxEncashmentDaysPerYear(p.getMaxEncashmentDaysPerYear()); r.setAllowNegativeBalance(p.getAllowNegativeBalance());
        r.setMaxNegativeDays(p.getMaxNegativeDays()); r.setSandwichRuleEnabled(p.getSandwichRuleEnabled());
        r.setCreatedAt(p.getCreatedAt());
        return r;
    }
}
