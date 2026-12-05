package com.platform.audit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Persists audit rows off the request thread. The row must already carry company id and actor,
 * because tenant and security thread-locals are not available on the async thread.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class AuditWriter {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void write(AuditLog entry) {
        try {
            auditLogRepository.save(entry);
        } catch (RuntimeException e) {
            log.error("Audit write failed for {} {}: {}", entry.getEntityName(), entry.getEntityId(), e.getMessage());
        }
    }
}
