package com.platform.helpdesk.comment.repository;

import com.platform.helpdesk.comment.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface TicketCommentRepository extends JpaRepository<TicketComment, UUID> {
    List<TicketComment> findByTicketIdAndCompanyIdAndIsActiveTrueOrderByCreatedAtAsc(UUID ticketId, UUID companyId);
}
