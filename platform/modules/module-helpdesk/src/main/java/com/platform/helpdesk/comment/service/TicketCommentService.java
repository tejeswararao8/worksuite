package com.platform.helpdesk.comment.service;

import com.platform.api.exception.PlatformException;
import com.platform.helpdesk.comment.dto.TicketCommentDto;
import com.platform.helpdesk.comment.entity.TicketComment;
import com.platform.helpdesk.comment.repository.TicketCommentRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketCommentService {

    private final TicketCommentRepository repository;

    public TicketCommentDto.Response addComment(TicketCommentDto.CreateRequest req, UUID authorId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        TicketComment comment = TicketComment.builder()
            .ticketId(req.getTicketId()).authorId(authorId)
            .content(req.getContent()).isInternal(req.getIsInternal())
            .build();
        comment.setCompanyId(companyId);
        return toResponse(repository.save(comment));
    }

    @Transactional(readOnly = true)
    public List<TicketCommentDto.Response> listByTicket(UUID ticketId) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return repository.findByTicketIdAndCompanyIdAndIsActiveTrueOrderByCreatedAtAsc(ticketId, companyId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private TicketCommentDto.Response toResponse(TicketComment c) {
        TicketCommentDto.Response r = new TicketCommentDto.Response();
        r.setId(c.getId()); r.setTicketId(c.getTicketId()); r.setAuthorId(c.getAuthorId());
        r.setContent(c.getContent()); r.setIsInternal(c.getIsInternal()); r.setCreatedAt(c.getCreatedAt());
        return r;
    }
}
