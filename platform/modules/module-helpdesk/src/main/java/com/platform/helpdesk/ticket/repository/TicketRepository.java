package com.platform.helpdesk.ticket.repository;

import com.platform.helpdesk.ticket.entity.Ticket;
import com.platform.helpdesk.ticket.entity.Ticket.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {
    Page<Ticket> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);
    Page<Ticket> findByRaisedByAndCompanyIdAndIsActiveTrue(UUID raisedBy, UUID companyId, Pageable pageable);
    Page<Ticket> findByAssignedToAndCompanyIdAndIsActiveTrue(UUID assignedTo, UUID companyId, Pageable pageable);
    Page<Ticket> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, TicketStatus status, Pageable pageable);
    Optional<Ticket> findByIdAndCompanyId(UUID id, UUID companyId);

    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(t.ticketNumber, 4) AS int)), 0) FROM Ticket t WHERE t.companyId = :companyId")
    int findMaxTicketSequence(UUID companyId);
}
