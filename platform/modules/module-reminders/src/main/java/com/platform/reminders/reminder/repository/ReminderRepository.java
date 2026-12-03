package com.platform.reminders.reminder.repository;

import com.platform.reminders.reminder.entity.Reminder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {
    Page<Reminder> findByOwnerIdAndCompanyIdAndIsActiveTrue(UUID ownerId, UUID companyId, Pageable pageable);
    Optional<Reminder> findByIdAndCompanyId(UUID id, UUID companyId);
    List<Reminder> findByIsSentFalseAndRemindAtBeforeAndIsActiveTrue(LocalDateTime now);
}
