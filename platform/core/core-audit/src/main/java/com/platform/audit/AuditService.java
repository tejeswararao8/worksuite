package com.platform.audit;

import com.platform.tenancy.TenantContext;
import com.platform.security.user.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final AuditWriter auditWriter;

    /**
     * Builds the audit row on the caller's thread (where tenant and user are known) and writes it
     * asynchronously. Previously the whole method was @Async, so company id was always null on the
     * worker thread and every insert failed the NOT NULL constraint.
     */
    public void log(String entityName, String entityId, AuditLog.AuditAction action,
                    String oldValue, String newValue, String ipAddress) {
        UUID companyId = UserPrincipal.currentCompanyId();
        UUID userId = UserPrincipal.currentUserId();
        if (companyId == null) {
            org.slf4j.LoggerFactory.getLogger(AuditService.class)
                .warn("Audit skipped for {} {}: no tenant in context", entityName, entityId);
            return;
        }

        AuditLog log = AuditLog.builder()
            .entityName(entityName)
            .entityId(entityId)
            .action(action)
            .oldValue(oldValue)
            .newValue(newValue)
            .performedBy(userId != null ? userId.toString() : "system")
            .ipAddress(ipAddress)
            .build();
        log.setCompanyId(companyId);
        if (userId != null) {
            log.setCreatedBy(userId.toString());
            log.setUpdatedBy(userId.toString());
        }

        auditWriter.write(log);
    }

    public void log(String entityName, String entityId, AuditLog.AuditAction action) {
        log(entityName, entityId, action, null, null, null);
    }

    public Page<AuditLog> findByTenant(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return auditLogRepository.findByCompanyIdOrderByCreatedAtDesc(companyId, pageable);
    }

    public Page<AuditLog> findByEntity(String entityName, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return auditLogRepository.findByCompanyIdAndEntityNameOrderByCreatedAtDesc(companyId, entityName, pageable);
    }

    public Page<AuditLog> findByEntityId(String entityId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return auditLogRepository.findByCompanyIdAndEntityIdOrderByCreatedAtDesc(companyId, entityId, pageable);
    }
}
