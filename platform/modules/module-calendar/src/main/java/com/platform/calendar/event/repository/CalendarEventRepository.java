package com.platform.calendar.event.repository;

import com.platform.calendar.event.entity.CalendarEvent;
import com.platform.calendar.event.entity.CalendarEvent.EventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, UUID> {
    Optional<CalendarEvent> findByIdAndCompanyId(UUID id, UUID companyId);
    List<CalendarEvent> findByCompanyIdAndEventTypeAndIsActiveTrue(UUID companyId, EventType type);

    @Query("SELECT e FROM CalendarEvent e WHERE e.companyId = :companyId AND e.isActive = true " +
           "AND e.eventDate BETWEEN :from AND :to ORDER BY e.eventDate ASC")
    List<CalendarEvent> findByCompanyIdAndDateRange(UUID companyId, LocalDate from, LocalDate to);
}
