package com.platform.helpdesk.ticket.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.helpdesk.ticket.dto.TicketDto;
import com.platform.helpdesk.ticket.entity.Ticket;
import com.platform.helpdesk.ticket.entity.Ticket.TicketStatus;
import com.platform.helpdesk.ticket.repository.TicketRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketService {

    private final TicketRepository repository;
    private final NotificationService notificationService;

    @Auditable(entity = "Ticket", action = AuditLog.AuditAction.CREATE)
    public TicketDto.Response create(TicketDto.CreateRequest req, UUID raisedBy) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        String ticketNumber = "TKT" + String.format("%05d", repository.findMaxTicketSequence(companyId) + 1);
        Ticket ticket = Ticket.builder()
            .ticketNumber(ticketNumber).subject(req.getSubject())
            .description(req.getDescription()).raisedBy(raisedBy)
            .category(req.getCategory())
            .priority(req.getPriority() != null ? req.getPriority() : Ticket.Priority.MEDIUM)
            .status(TicketStatus.OPEN).build();
        ticket.setCompanyId(companyId);
        return toResponse(repository.save(ticket));
    }

    @Transactional(readOnly = true)
    public PagedResponse<TicketDto.Response> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PagedResponse<TicketDto.Response> myTickets(UUID userId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByRaisedByAndCompanyIdAndIsActiveTrue(userId, companyId, pageable).map(this::toResponse));
    }

    @Auditable(entity = "Ticket", action = AuditLog.AuditAction.UPDATE)
    public TicketDto.Response assign(UUID id, TicketDto.AssignRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Ticket ticket = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Ticket"));
        ticket.setAssignedTo(req.getAssignedTo());
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(req.getAssignedTo())
            .title("Ticket Assigned").message("Ticket " + ticket.getTicketNumber() + " has been assigned to you.")
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("TICKET").build());
        return toResponse(repository.save(ticket));
    }

    @Auditable(entity = "Ticket", action = AuditLog.AuditAction.UPDATE)
    public TicketDto.Response resolve(UUID id, TicketDto.ResolveRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Ticket ticket = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Ticket"));
        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setResolutionNotes(req.getResolutionNotes());
        ticket.setResolvedAt(LocalDateTime.now());
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(ticket.getRaisedBy())
            .title("Ticket Resolved").message("Your ticket " + ticket.getTicketNumber() + " has been resolved.")
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("TICKET").build());
        return toResponse(repository.save(ticket));
    }

    @Auditable(entity = "Ticket", action = AuditLog.AuditAction.UPDATE)
    public TicketDto.Response close(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Ticket ticket = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Ticket"));
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setClosedAt(LocalDateTime.now());
        return toResponse(repository.save(ticket));
    }

    private TicketDto.Response toResponse(Ticket t) {
        TicketDto.Response r = new TicketDto.Response();
        r.setId(t.getId()); r.setTicketNumber(t.getTicketNumber()); r.setSubject(t.getSubject());
        r.setDescription(t.getDescription()); r.setRaisedBy(t.getRaisedBy());
        r.setAssignedTo(t.getAssignedTo()); r.setCategory(t.getCategory());
        r.setPriority(t.getPriority()); r.setStatus(t.getStatus());
        r.setDueAt(t.getDueAt()); r.setResolvedAt(t.getResolvedAt());
        r.setClosedAt(t.getClosedAt()); r.setResolutionNotes(t.getResolutionNotes());
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
