package com.platform.calendar.event.service;

import com.platform.api.PlatformException;
import com.platform.calendar.event.dto.CalendarEventDto;
import com.platform.calendar.event.entity.CalendarEvent;
import com.platform.calendar.event.repository.CalendarEventRepository;
import com.platform.chat.conversation.service.ConversationService;
import com.platform.chat.dto.ChatDto;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CalendarEventService {

    private final CalendarEventRepository repository;
    private final ConversationService conversationService;

    public CalendarEventDto.Response create(CalendarEventDto.CreateRequest req, UUID creatorId,
                                             String creatorName, String creatorEmail) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        CalendarEvent event = CalendarEvent.builder()
            .title(req.getTitle()).description(req.getDescription())
            .eventDate(req.getEventDate()).endDate(req.getEndDate())
            .startTime(req.getStartTime()).endTime(req.getEndTime())
            .eventType(req.getEventType()).isAllDay(req.getIsAllDay())
            .isPublic(req.getIsPublic()).ownerId(req.getOwnerId())
            .departmentId(req.getDepartmentId()).color(req.getColor())
            .attendeeIds(req.getAttendeeIds())
            .build();
        event.setCompanyId(companyId);

        // Auto-create a group chat for MEETING events
        if (req.getEventType() == CalendarEvent.EventType.MEETING
                && req.getAttendeeIds() != null && !req.getAttendeeIds().isEmpty()) {
            ChatDto.CreateGroupRequest groupReq = new ChatDto.CreateGroupRequest(
                "📅 " + req.getTitle(), req.getAttendeeIds());
            ChatDto.ConversationResponse conv = conversationService.createGroup(
                creatorId, creatorName, creatorEmail, groupReq);
            event.setChatConversationId(conv.getId());
        }

        return toResponse(repository.save(event));
    }

    @Transactional(readOnly = true)
    public List<CalendarEventDto.Response> getByDateRange(LocalDate from, LocalDate to) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndDateRange(companyId, from, to)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CalendarEventDto.Response> getHolidays() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndEventTypeAndIsActiveTrue(companyId, CalendarEvent.EventType.HOLIDAY)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        CalendarEvent event = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("CalendarEvent"));
        event.setIsActive(false);
        repository.save(event);
    }

    private CalendarEventDto.Response toResponse(CalendarEvent e) {
        CalendarEventDto.Response r = new CalendarEventDto.Response();
        r.setId(e.getId()); r.setTitle(e.getTitle()); r.setDescription(e.getDescription());
        r.setEventDate(e.getEventDate()); r.setEndDate(e.getEndDate());
        r.setStartTime(e.getStartTime()); r.setEndTime(e.getEndTime());
        r.setEventType(e.getEventType()); r.setIsAllDay(e.getIsAllDay());
        r.setIsPublic(e.getIsPublic()); r.setOwnerId(e.getOwnerId());
        r.setDepartmentId(e.getDepartmentId()); r.setColor(e.getColor());
        r.setChatConversationId(e.getChatConversationId());
        r.setAttendeeIds(e.getAttendeeIds());
        r.setCreatedAt(e.getCreatedAt());
        return r;
    }
}
