package com.platform.helpdesk.ticket.dto;

import com.platform.helpdesk.ticket.entity.Ticket.TicketCategory;
import com.platform.helpdesk.ticket.entity.Ticket.Priority;
import com.platform.helpdesk.ticket.entity.Ticket.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

public class TicketDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String subject;
        private String description;
        @NotNull private TicketCategory category;
        private Priority priority;
    }

    @Data
    public static class AssignRequest {
        @NotNull private UUID assignedTo;
    }

    @Data
    public static class ResolveRequest {
        @NotBlank private String resolutionNotes;
    }

    @Data
    public static class Response {
        private UUID id;
        private String ticketNumber;
        private String subject;
        private String description;
        private UUID raisedBy;
        private UUID assignedTo;
        private TicketCategory category;
        private Priority priority;
        private TicketStatus status;
        private LocalDateTime dueAt;
        private LocalDateTime resolvedAt;
        private LocalDateTime closedAt;
        private String resolutionNotes;
        private LocalDateTime createdAt;
    }
}
