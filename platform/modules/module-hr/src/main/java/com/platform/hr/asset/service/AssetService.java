package com.platform.hr.asset.service;

import com.platform.api.PagedResponse;
import com.platform.api.PlatformException;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.hr.asset.dto.AssetDto;
import com.platform.hr.asset.entity.Asset;
import com.platform.hr.asset.entity.Asset.AssetStatus;
import com.platform.hr.asset.entity.Asset.AssetType;
import com.platform.hr.asset.entity.AssetHistory;
import com.platform.hr.asset.entity.AssetHistory.EventType;
import com.platform.hr.asset.repository.AssetHistoryRepository;
import com.platform.hr.asset.repository.AssetRepository;
import com.platform.hr.employee.repository.EmployeeRepository;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetHistoryRepository historyRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;

    @Auditable(entity = "Asset", action = AuditLog.AuditAction.CREATE)
    public AssetDto.Response create(AssetDto.CreateRequest request) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        int seq = assetRepository.findMaxAssetCodeSequence(companyId) + 1;
        String assetCode = String.format("AST%05d", seq);

        Asset asset = Asset.builder()
            .assetCode(assetCode).name(request.getName()).assetType(request.getAssetType())
            .serialNumber(request.getSerialNumber()).model(request.getModel()).brand(request.getBrand())
            .purchaseDate(request.getPurchaseDate()).warrantyExpiry(request.getWarrantyExpiry())
            .status(AssetStatus.AVAILABLE).notes(request.getNotes())
            .build();
        asset.setCompanyId(companyId);
        Asset saved = assetRepository.save(asset);
        recordHistory(saved.getId(), companyId, EventType.CREATED, null, null, null, null, null, null);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public AssetDto.Response findById(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return toResponse(getActive(id, companyId));
    }

    @Transactional(readOnly = true)
    public PagedResponse<AssetDto.Response> search(String query, AssetStatus status, AssetType assetType, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(assetRepository.search(companyId, query, status, assetType, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public List<AssetDto.Response> findByEmployee(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return assetRepository.findByAssignedToEmployeeIdAndCompanyIdAndIsActiveTrue(employeeId, companyId)
            .stream().map(this::toResponse).toList();
    }

    @Auditable(entity = "Asset", action = AuditLog.AuditAction.UPDATE)
    public AssetDto.Response assign(UUID assetId, AssetDto.AssignRequest request) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Asset asset = getActive(assetId, companyId);

        if (asset.getStatus() != AssetStatus.AVAILABLE)
            throw PlatformException.badRequest("Asset is not available. Current status: " + asset.getStatus());

        var employee = employeeRepository.findByIdAndCompanyIdAndIsActiveTrue(request.getEmployeeId(), companyId)
            .orElseThrow(() -> PlatformException.notFound("Employee"));

        asset.setAssignedToEmployeeId(request.getEmployeeId());
        asset.setAssignedAt(LocalDateTime.now());
        asset.setStatus(AssetStatus.ASSIGNED);
        if (request.getNotes() != null) asset.setNotes(request.getNotes());

        String empName = employee.getFirstName() + " " + employee.getLastName();
        recordHistory(assetId, companyId, EventType.ASSIGNED, request.getEmployeeId(), empName, null, request.getNotes(), null, null);

        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(request.getEmployeeId())
            .title("Asset Assigned")
            .message("Asset '" + asset.getName() + "' (" + asset.getAssetCode() + ") has been assigned to you.")
            .type(Notification.NotificationType.GENERAL)
            .referenceId(assetId.toString()).referenceType("ASSET").build());

        return toResponse(assetRepository.save(asset));
    }

    @Auditable(entity = "Asset", action = AuditLog.AuditAction.UPDATE)
    public AssetDto.Response returnAsset(UUID assetId, AssetDto.ReturnRequest request) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Asset asset = getActive(assetId, companyId);

        if (asset.getStatus() != AssetStatus.ASSIGNED)
            throw PlatformException.badRequest("Asset is not currently assigned");

        UUID prevEmployee = asset.getAssignedToEmployeeId();
        String prevEmpName = employeeRepository.findById(prevEmployee)
            .map(e -> e.getFirstName() + " " + e.getLastName()).orElse(null);

        recordHistory(assetId, companyId, EventType.RETURNED, prevEmployee, prevEmpName, null, request.getNotes(), null, null);

        asset.setReturnedAt(LocalDateTime.now());
        asset.setAssignedToEmployeeId(null);
        asset.setStatus(request.getNewStatus() != null ? request.getNewStatus() : AssetStatus.AVAILABLE);
        if (request.getNotes() != null) asset.setNotes(request.getNotes());

        return toResponse(assetRepository.save(asset));
    }

    @Auditable(entity = "Asset", action = AuditLog.AuditAction.UPDATE)
    public AssetDto.Response sendToRepair(UUID assetId, AssetDto.RepairRequest request) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Asset asset = getActive(assetId, companyId);

        if (asset.getStatus() == AssetStatus.ASSIGNED)
            throw PlatformException.badRequest("Return the asset before sending to repair");

        recordHistory(assetId, companyId, EventType.SENT_TO_REPAIR, null, null, null,
            request.getNotes(), request.getVendor(), request.getRepairCost());

        asset.setStatus(AssetStatus.IN_REPAIR);
        asset.setNotes(request.getNotes());
        return toResponse(assetRepository.save(asset));
    }

    @Auditable(entity = "Asset", action = AuditLog.AuditAction.UPDATE)
    public AssetDto.Response markRepaired(UUID assetId, String notes) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Asset asset = getActive(assetId, companyId);

        if (asset.getStatus() != AssetStatus.IN_REPAIR)
            throw PlatformException.badRequest("Asset is not in repair");

        recordHistory(assetId, companyId, EventType.REPAIRED, null, null, null, notes, null, null);
        asset.setStatus(AssetStatus.AVAILABLE);
        return toResponse(assetRepository.save(asset));
    }

    @Auditable(entity = "Asset", action = AuditLog.AuditAction.UPDATE)
    public AssetDto.Response update(UUID id, AssetDto.UpdateRequest request) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Asset asset = getActive(id, companyId);
        if (request.getName() != null)          asset.setName(request.getName());
        if (request.getSerialNumber() != null)  asset.setSerialNumber(request.getSerialNumber());
        if (request.getModel() != null)         asset.setModel(request.getModel());
        if (request.getBrand() != null)         asset.setBrand(request.getBrand());
        if (request.getPurchaseDate() != null)  asset.setPurchaseDate(request.getPurchaseDate());
        if (request.getWarrantyExpiry() != null) asset.setWarrantyExpiry(request.getWarrantyExpiry());
        if (request.getNotes() != null)         asset.setNotes(request.getNotes());
        if (request.getStatus() != null)        asset.setStatus(request.getStatus());
        recordHistory(id, companyId, EventType.UPDATED, null, null, null, "Asset details updated", null, null);
        return toResponse(assetRepository.save(asset));
    }

    @Auditable(entity = "Asset", action = AuditLog.AuditAction.DELETE)
    public void retire(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Asset asset = getActive(id, companyId);
        if (asset.getStatus() == AssetStatus.ASSIGNED)
            throw PlatformException.badRequest("Cannot retire an assigned asset. Return it first.");
        recordHistory(id, companyId, EventType.RETIRED, null, null, null, null, null, null);
        asset.setStatus(AssetStatus.RETIRED);
        asset.setIsActive(false);
        assetRepository.save(asset);
    }

    @Transactional(readOnly = true)
    public List<AssetDto.HistoryResponse> getHistory(UUID assetId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        getActive(assetId, companyId); // verify ownership
        return historyRepository.findByAssetIdOrderByEventAtDesc(assetId)
            .stream().map(h -> AssetDto.HistoryResponse.builder()
                .id(h.getId()).eventType(h.getEventType()).employeeName(h.getEmployeeName())
                .performedBy(h.getPerformedBy()).eventAt(h.getEventAt())
                .notes(h.getNotes()).vendor(h.getVendor()).repairCost(h.getRepairCost())
                .build()).toList();
    }

    // ── Scheduler: daily at 9am — warranty expiry reminders ──────────────────
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void sendWarrantyReminders() {
        assetRepository.findAll().stream().map(Asset::getCompanyId).distinct().forEach(companyId -> {
            LocalDate today = LocalDate.now();
            assetRepository.findWarrantyExpiring(companyId, today, today.plusDays(30))
                .forEach(a -> log.info("Warranty expiring for asset: {} on {}", a.getAssetCode(), a.getWarrantyExpiry()));
        });
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private void recordHistory(UUID assetId, UUID companyId, EventType type,
                               UUID employeeId, String employeeName, UUID performedBy,
                               String notes, String vendor, Double repairCost) {
        AssetHistory h = AssetHistory.builder()
            .assetId(assetId).eventType(type).employeeId(employeeId).employeeName(employeeName)
            .performedBy(performedBy).eventAt(LocalDateTime.now())
            .notes(notes).vendor(vendor).repairCost(repairCost)
            .build();
        h.setCompanyId(companyId);
        h.setIsActive(true);
        historyRepository.save(h);
    }

    private Asset getActive(UUID id, UUID companyId) {
        return assetRepository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Asset"));
    }

    private AssetDto.Response toResponse(Asset a) {
        AssetDto.Response r = new AssetDto.Response();
        r.setId(a.getId()); r.setAssetCode(a.getAssetCode()); r.setName(a.getName());
        r.setAssetType(a.getAssetType()); r.setSerialNumber(a.getSerialNumber());
        r.setModel(a.getModel()); r.setBrand(a.getBrand());
        r.setPurchaseDate(a.getPurchaseDate()); r.setWarrantyExpiry(a.getWarrantyExpiry());
        r.setStatus(a.getStatus()); r.setAssignedToEmployeeId(a.getAssignedToEmployeeId());
        r.setAssignedAt(a.getAssignedAt()); r.setReturnedAt(a.getReturnedAt()); r.setNotes(a.getNotes());
        r.setWarrantyExpiringSoon(a.getWarrantyExpiry() != null
            && !a.getWarrantyExpiry().isBefore(LocalDate.now())
            && a.getWarrantyExpiry().isBefore(LocalDate.now().plusDays(30)));
        if (a.getAssignedToEmployeeId() != null) {
            employeeRepository.findById(a.getAssignedToEmployeeId())
                .ifPresent(e -> r.setAssignedToEmployeeName(e.getFirstName() + " " + e.getLastName()));
        }
        return r;
    }
}
