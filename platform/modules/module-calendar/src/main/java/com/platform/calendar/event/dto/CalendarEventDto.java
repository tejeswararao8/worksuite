package com.platform.calendar.event.dto;

import com.platform.calendar.event.entity.CalendarEvent.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class CalendarEventDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String title;
        private String description;
        @NotNull private LocalDate eventDate;
        private LocalDate endDate;
        private LocalTime startTime;
        private LocalTime endTime;
        @NotNull private EventType eventType;
        private Boolean isAllDay = true;
        private Boolean isPublic = true;
        private UUID ownerId;
        private UUID departmentId;
        private String color;
        private List<UUID> attendeeIds;  // for MEETING — members added to chat
    }

    @Data
    public static class Response {
        private UUID id;
        private String title;
        private String description;
        private LocalDate eventDate;
        private LocalDate endDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private EventType eventType;
        private Boolean isAllDay;
        private Boolean isPublic;
        private UUID ownerId;
        private UUID departmentId;
        private String color;
        private String chatConversationId;
        private List<UUID> attendeeIds;
        private LocalDateTime createdAt;
    }
}
