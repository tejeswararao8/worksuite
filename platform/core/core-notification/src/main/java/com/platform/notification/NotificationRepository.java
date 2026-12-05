package com.platform.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByRecipientIdAndCompanyIdOrderByCreatedAtDesc(UUID recipientId, UUID companyId, Pageable pageable);

    long countByRecipientIdAndCompanyIdAndIsReadFalse(UUID recipientId, UUID companyId);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.recipientId = :recipientId AND n.companyId = :companyId")
    void markAllReadByRecipient(@Param("recipientId") UUID recipientId, @Param("companyId") UUID companyId);

    // ---- recipient-set variants: a user may be addressed by Keycloak id or by employee id

    @Query("SELECT n FROM Notification n WHERE n.recipientId IN :recipients AND n.companyId = :companyId "
            + "AND n.isActive = true AND (:unreadOnly = false OR n.isRead = false) ORDER BY n.createdAt DESC")
    Page<Notification> findVisible(@Param("recipients") Collection<UUID> recipients, @Param("companyId") UUID companyId,
                                   @Param("unreadOnly") boolean unreadOnly, Pageable pageable);

    @Query("SELECT count(n) FROM Notification n WHERE n.recipientId IN :recipients AND n.companyId = :companyId "
            + "AND n.isActive = true AND n.isRead = false")
    long countVisibleUnread(@Param("recipients") Collection<UUID> recipients, @Param("companyId") UUID companyId);

    @Query("SELECT n FROM Notification n WHERE n.id = :id AND n.recipientId IN :recipients "
            + "AND n.companyId = :companyId AND n.isActive = true")
    Optional<Notification> findVisibleById(@Param("id") UUID id, @Param("recipients") Collection<UUID> recipients,
                                           @Param("companyId") UUID companyId);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.recipientId IN :recipients "
            + "AND n.companyId = :companyId AND n.isActive = true AND n.isRead = false")
    int markAllReadFor(@Param("recipients") Collection<UUID> recipients, @Param("companyId") UUID companyId);
}
