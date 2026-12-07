package com.platform.attendance.policy.service;

import com.platform.api.PlatformException;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.attendance.policy.dto.AttendancePolicyDto;
import com.platform.attendance.policy.entity.AttendancePolicy;
import com.platform.attendance.policy.repository.AttendancePolicyRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendancePolicyService {

    private final AttendancePolicyRepository repository;

    @Auditable(entity = "AttendancePolicy", action = AuditLog.AuditAction.CREATE)
    public AttendancePolicyDto.Response create(AttendancePolicyDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (Boolean.TRUE.equals(req.getIsDefault())) clearDefault(companyId);

        AttendancePolicy policy = AttendancePolicy.builder()
            .name(req.getName())
            .isDefault(Boolean.TRUE.equals(req.getIsDefault()))
            .gracePeriodMinutes(req.getGracePeriodMinutes() != null ? req.getGracePeriodMinutes() : 15)
            .lateMarkAfterMinutes(req.getLateMarkAfterMinutes() != null ? req.getLateMarkAfterMinutes() : 30)
            .lateMarksBeforeLop(req.getLateMarksBeforeLop() != null ? req.getLateMarksBeforeLop() : 3)
            .halfDayThresholdHours(req.getHalfDayThresholdHours() != null ? req.getHalfDayThresholdHours() : 4.0)
            .fullDayThresholdHours(req.getFullDayThresholdHours() != null ? req.getFullDayThresholdHours() : 8.0)
            .overtimeEligibleAfterHours(req.getOvertimeEligibleAfterHours() != null ? req.getOvertimeEligibleAfterHours() : 9.0)
            .weekendOvertimeMultiplier(req.getWeekendOvertimeMultiplier() != null ? req.getWeekendOvertimeMultiplier() : 1.5)
            .holidayOvertimeMultiplier(req.getHolidayOvertimeMultiplier() != null ? req.getHolidayOvertimeMultiplier() : 2.0)
            .maxRegularizationPerMonth(req.getMaxRegularizationPerMonth() != null ? req.getMaxRegularizationPerMonth() : 3)
            .regularizationWindowDays(req.getRegularizationWindowDays() != null ? req.getRegularizationWindowDays() : 7)
            .workDaysPerWeek(req.getWorkDaysPerWeek() != null ? req.getWorkDaysPerWeek() : 5)
            .weeklyOffDays(req.getWeeklyOffDays() != null ? req.getWeeklyOffDays() : "SATURDAY,SUNDAY")
            .build();
        policy.setCompanyId(companyId);
        return toResponse(repository.save(policy));
    }

    @Transactional(readOnly = true)
    public List<AttendancePolicyDto.Response> list() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndIsActiveTrue(companyId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AttendancePolicyDto.Response getDefault() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndIsDefaultTrue(companyId)
            .map(this::toResponse)
            .orElseThrow(() -> PlatformException.notFound("Default attendance policy"));
    }

    @Auditable(entity = "AttendancePolicy", action = AuditLog.AuditAction.UPDATE)
    public AttendancePolicyDto.Response update(UUID id, AttendancePolicyDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        AttendancePolicy policy = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("AttendancePolicy"));
        if (Boolean.TRUE.equals(req.getIsDefault())) clearDefault(companyId);
        if (req.getName() != null)                        policy.setName(req.getName());
        if (req.getIsDefault() != null)                   policy.setIsDefault(req.getIsDefault());
        if (req.getGracePeriodMinutes() != null)          policy.setGracePeriodMinutes(req.getGracePeriodMinutes());
        if (req.getLateMarkAfterMinutes() != null)        policy.setLateMarkAfterMinutes(req.getLateMarkAfterMinutes());
        if (req.getLateMarksBeforeLop() != null)          policy.setLateMarksBeforeLop(req.getLateMarksBeforeLop());
        if (req.getHalfDayThresholdHours() != null)       policy.setHalfDayThresholdHours(req.getHalfDayThresholdHours());
        if (req.getFullDayThresholdHours() != null)       policy.setFullDayThresholdHours(req.getFullDayThresholdHours());
        if (req.getOvertimeEligibleAfterHours() != null)  policy.setOvertimeEligibleAfterHours(req.getOvertimeEligibleAfterHours());
        if (req.getMaxRegularizationPerMonth() != null)   policy.setMaxRegularizationPerMonth(req.getMaxRegularizationPerMonth());
        if (req.getRegularizationWindowDays() != null)    policy.setRegularizationWindowDays(req.getRegularizationWindowDays());
        if (req.getWorkDaysPerWeek() != null)             policy.setWorkDaysPerWeek(req.getWorkDaysPerWeek());
        if (req.getWeeklyOffDays() != null)               policy.setWeeklyOffDays(req.getWeeklyOffDays());
        return toResponse(repository.save(policy));
    }

    private void clearDefault(UUID companyId) {
        repository.findByCompanyIdAndIsDefaultTrue(companyId)
            .ifPresent(p -> { p.setIsDefault(false); repository.save(p); });
    }

    private AttendancePolicyDto.Response toResponse(AttendancePolicy p) {
        AttendancePolicyDto.Response r = new AttendancePolicyDto.Response();
        r.setId(p.getId()); r.setName(p.getName()); r.setIsDefault(p.getIsDefault());
        r.setGracePeriodMinutes(p.getGracePeriodMinutes()); r.setLateMarkAfterMinutes(p.getLateMarkAfterMinutes());
        r.setLateMarksBeforeLop(p.getLateMarksBeforeLop()); r.setHalfDayThresholdHours(p.getHalfDayThresholdHours());
        r.setFullDayThresholdHours(p.getFullDayThresholdHours()); r.setOvertimeEligibleAfterHours(p.getOvertimeEligibleAfterHours());
        r.setWeekendOvertimeMultiplier(p.getWeekendOvertimeMultiplier()); r.setHolidayOvertimeMultiplier(p.getHolidayOvertimeMultiplier());
        r.setMaxRegularizationPerMonth(p.getMaxRegularizationPerMonth()); r.setRegularizationWindowDays(p.getRegularizationWindowDays());
        r.setWorkDaysPerWeek(p.getWorkDaysPerWeek()); r.setWeeklyOffDays(p.getWeeklyOffDays());
        r.setCreatedAt(p.getCreatedAt());
        return r;
    }
}
