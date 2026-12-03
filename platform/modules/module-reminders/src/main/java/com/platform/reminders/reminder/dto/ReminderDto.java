package com.platform.reminders.reminder.dto;

import com.platform.reminders.reminder.entity.Reminder.RepeatType;
import com.platform.reminders.reminder.entity.Reminder.ReferenceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

public class ReminderDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID ownerId;
        @NotBlank private String title;
        private String description;
        @NotNull private LocalDateTime remindAt;
        private RepeatType repeatType;
        private ReferenceType referenceType;
        private UUID referenceId;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID ownerId;
        private String title;
        private String description;
        private LocalDateTime remindAt;
        private RepeatType repeatType;
        private ReferenceType referenceType;
        private UUID referenceId;
        private Boolean isSent;
        private LocalDateTime createdAt;
    }
}
