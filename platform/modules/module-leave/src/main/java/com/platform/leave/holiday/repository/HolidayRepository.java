package com.platform.leave.holiday.repository;

import com.platform.leave.holiday.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HolidayRepository extends JpaRepository<Holiday, UUID> {
    List<Holiday> findByCompanyIdAndYear(UUID companyId, int year);
    Optional<Holiday> findByIdAndCompanyId(UUID id, UUID companyId);
}
