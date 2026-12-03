package com.platform.announcements.announcement.dto;

import com.platform.announcements.announcement.entity.Announcement.Audience;
import com.platform.announcements.announcement.entity.Announcement.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class AnnouncementDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String title;
        @NotBlank private String content;
        @NotNull private UUID authorId;
        private Audience audience = Audience.ALL;
        private UUID departmentId;
        private UUID branchId;
        @NotNull private LocalDate publishDate;
        private LocalDate expiryDate;
        private Boolean isPinned = false;
        private Priority priority = Priority.NORMAL;
    }

    @Data
    public static class Response {
        private UUID id;
        private String title;
        private String content;
        private UUID authorId;
        private Audience audience;
        private UUID departmentId;
        private UUID branchId;
        private LocalDate publishDate;
        private LocalDate expiryDate;
        private Boolean isPinned;
        private Priority priority;
        private LocalDateTime createdAt;
    }
}
