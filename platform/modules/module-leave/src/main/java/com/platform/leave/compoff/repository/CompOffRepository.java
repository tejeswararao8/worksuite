package com.platform.leave.compoff.repository;

import com.platform.leave.compoff.entity.CompOffRequest;
import com.platform.leave.compoff.entity.CompOffRequest.CompOffStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompOffRepository extends JpaRepository<CompOffRequest, UUID> {
    List<CompOffRequest> findByEmployeeIdAndCompanyId(UUID employeeId, UUID companyId);
    List<CompOffRequest> findByCompanyIdAndStatus(UUID companyId, CompOffStatus status);
    Optional<CompOffRequest> findByIdAndCompanyId(UUID id, UUID companyId);
    List<CompOffRequest> findByCompanyIdAndStatusAndExpiryDateBefore(UUID companyId, CompOffStatus status, LocalDate date);
}
