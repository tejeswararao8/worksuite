package com.platform.announcements.announcement.repository;

import com.platform.announcements.announcement.entity.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface AnnouncementRepository extends JpaRepository<Announcement, UUID> {
    Page<Announcement> findByCompanyIdAndIsActiveTrueOrderByIsPinnedDescCreatedAtDesc(UUID companyId, Pageable pageable);
    Optional<Announcement> findByIdAndCompanyId(UUID id, UUID companyId);

    @Query("SELECT a FROM Announcement a WHERE a.companyId = :companyId AND a.isActive = true " +
           "AND (a.expiryDate IS NULL OR a.expiryDate >= :today) ORDER BY a.isPinned DESC, a.createdAt DESC")
    Page<Announcement> findActiveAnnouncements(UUID companyId, LocalDate today, Pageable pageable);
}
