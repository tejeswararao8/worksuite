package com.platform.helpdesk.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

public class TicketCommentDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID ticketId;
        @NotBlank private String content;
        private Boolean isInternal = false;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID ticketId;
        private UUID authorId;
        private String content;
        private Boolean isInternal;
        private LocalDateTime createdAt;
    }
}
