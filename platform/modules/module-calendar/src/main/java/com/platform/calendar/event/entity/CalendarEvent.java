package com.platform.calendar.event.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "calendar_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CalendarEvent extends BaseEntity {

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;

    @Column(name = "is_all_day", nullable = false)
    private Boolean isAllDay = true;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true;

    @Column(name = "owner_id")
    private UUID ownerId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "color")
    private String color;

    @Column(name = "chat_conversation_id")
    private String chatConversationId;

    @ElementCollection
    @CollectionTable(name = "calendar_event_attendees", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "attendee_id")
    private List<UUID> attendeeIds;

    public enum EventType { HOLIDAY, COMPANY_EVENT, BIRTHDAY, ANNIVERSARY, MEETING, LEAVE, CUSTOM }
}
