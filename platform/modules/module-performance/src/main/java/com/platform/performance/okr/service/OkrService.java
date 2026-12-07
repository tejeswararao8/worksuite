package com.platform.performance.okr.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.performance.okr.dto.OkrDto;
import com.platform.performance.okr.entity.KeyResult;
import com.platform.performance.okr.entity.Objective;
import com.platform.performance.okr.repository.KeyResultRepository;
import com.platform.performance.okr.repository.ObjectiveRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OkrService {

    private final ObjectiveRepository objectiveRepository;
    private final KeyResultRepository keyResultRepository;

    @Auditable(entity = "Objective", action = AuditLog.AuditAction.CREATE)
    public OkrDto.ObjectiveResponse createObjective(OkrDto.CreateObjectiveRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Objective obj = Objective.builder()
            .ownerId(req.getOwnerId()).title(req.getTitle()).description(req.getDescription())
            .level(req.getLevel()).cycleYear(req.getCycleYear()).cycleQuarter(req.getCycleQuarter())
            .startDate(req.getStartDate()).endDate(req.getEndDate())
            .parentObjectiveId(req.getParentObjectiveId())
            .progress(0.0).status(Objective.ObjectiveStatus.ON_TRACK)
            .build();
        obj.setCompanyId(companyId);
        return toObjectiveResponse(objectiveRepository.save(obj));
    }

    @Transactional(readOnly = true)
    public PagedResponse<OkrDto.ObjectiveResponse> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(objectiveRepository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toObjectiveResponse));
    }

    @Transactional(readOnly = true)
    public List<OkrDto.ObjectiveResponse> listByOwner(UUID ownerId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return objectiveRepository.findByOwnerIdAndCompanyIdAndIsActiveTrue(ownerId, companyId)
            .stream().map(this::toObjectiveResponse).toList();
    }

    @Auditable(entity = "KeyResult", action = AuditLog.AuditAction.CREATE)
    public OkrDto.KeyResultResponse addKeyResult(UUID objectiveId, OkrDto.CreateKeyResultRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        objectiveRepository.findByIdAndCompanyId(objectiveId, companyId)
            .orElseThrow(() -> PlatformException.notFound("Objective"));
        KeyResult kr = KeyResult.builder()
            .objectiveId(objectiveId).title(req.getTitle()).description(req.getDescription())
            .metricType(req.getMetricType())
            .startValue(req.getStartValue() != null ? req.getStartValue() : 0.0)
            .targetValue(req.getTargetValue()).currentValue(req.getStartValue() != null ? req.getStartValue() : 0.0)
            .unit(req.getUnit()).progress(0.0).status(KeyResult.KeyResultStatus.IN_PROGRESS)
            .build();
        kr.setCompanyId(companyId);
        return toKeyResultResponse(keyResultRepository.save(kr));
    }

    @Auditable(entity = "KeyResult", action = AuditLog.AuditAction.UPDATE)
    public OkrDto.ObjectiveResponse updateKeyResultProgress(UUID keyResultId, OkrDto.UpdateProgressRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        KeyResult kr = keyResultRepository.findByIdAndCompanyId(keyResultId, companyId)
            .orElseThrow(() -> PlatformException.notFound("KeyResult"));

        kr.setCurrentValue(req.getCurrentValue());
        double range = kr.getTargetValue() - kr.getStartValue();
        double achieved = req.getCurrentValue() - kr.getStartValue();
        kr.setProgress(range > 0 ? Math.min(100.0, (achieved / range) * 100) : 0.0);
        if (req.getStatus() != null) kr.setStatus(req.getStatus());
        keyResultRepository.save(kr);

        // Recalculate objective progress as avg of all key results
        Objective obj = objectiveRepository.findByIdAndCompanyId(kr.getObjectiveId(), companyId)
            .orElseThrow(() -> PlatformException.notFound("Objective"));
        List<KeyResult> allKrs = keyResultRepository.findByObjectiveIdAndIsActiveTrue(obj.getId());
        double avgProgress = allKrs.stream().mapToDouble(k -> k.getProgress() != null ? k.getProgress() : 0.0).average().orElse(0.0);
        obj.setProgress(avgProgress);
        if (avgProgress >= 100.0) obj.setStatus(Objective.ObjectiveStatus.COMPLETED);
        return toObjectiveResponse(objectiveRepository.save(obj));
    }

    private OkrDto.ObjectiveResponse toObjectiveResponse(Objective o) {
        OkrDto.ObjectiveResponse r = new OkrDto.ObjectiveResponse();
        r.setId(o.getId()); r.setOwnerId(o.getOwnerId()); r.setTitle(o.getTitle());
        r.setDescription(o.getDescription()); r.setLevel(o.getLevel());
        r.setCycleYear(o.getCycleYear()); r.setCycleQuarter(o.getCycleQuarter());
        r.setStartDate(o.getStartDate()); r.setEndDate(o.getEndDate());
        r.setProgress(o.getProgress()); r.setStatus(o.getStatus());
        r.setParentObjectiveId(o.getParentObjectiveId()); r.setCreatedAt(o.getCreatedAt());
        r.setKeyResults(keyResultRepository.findByObjectiveIdAndIsActiveTrue(o.getId())
            .stream().map(this::toKeyResultResponse).toList());
        return r;
    }

    private OkrDto.KeyResultResponse toKeyResultResponse(KeyResult k) {
        OkrDto.KeyResultResponse r = new OkrDto.KeyResultResponse();
        r.setId(k.getId()); r.setObjectiveId(k.getObjectiveId()); r.setTitle(k.getTitle());
        r.setDescription(k.getDescription()); r.setMetricType(k.getMetricType());
        r.setStartValue(k.getStartValue()); r.setTargetValue(k.getTargetValue());
        r.setCurrentValue(k.getCurrentValue()); r.setUnit(k.getUnit());
        r.setProgress(k.getProgress()); r.setStatus(k.getStatus()); r.setCreatedAt(k.getCreatedAt());
        return r;
    }
}
