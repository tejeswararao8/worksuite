package com.platform.attendance.roster.repository;

import com.platform.attendance.roster.entity.ShiftSwapRequest;
import com.platform.attendance.roster.entity.ShiftSwapRequest.SwapStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftSwapRepository extends JpaRepository<ShiftSwapRequest, UUID> {
    List<ShiftSwapRequest> findByRequesterIdAndCompanyIdAndIsActiveTrue(UUID requesterId, UUID companyId);
    List<ShiftSwapRequest> findByTargetEmployeeIdAndCompanyIdAndIsActiveTrue(UUID targetId, UUID companyId);
    List<ShiftSwapRequest> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, SwapStatus status);
    Optional<ShiftSwapRequest> findByIdAndCompanyId(UUID id, UUID companyId);
}
