package com.platform.attendance.roster.repository;

import com.platform.attendance.roster.entity.ShiftRoster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftRosterRepository extends JpaRepository<ShiftRoster, UUID> {
    List<ShiftRoster> findByEmployeeIdAndCompanyIdAndRosterDateBetween(UUID employeeId, UUID companyId, LocalDate from, LocalDate to);
    List<ShiftRoster> findByCompanyIdAndWeekStartDate(UUID companyId, LocalDate weekStartDate);
    Optional<ShiftRoster> findByEmployeeIdAndRosterDateAndCompanyId(UUID employeeId, LocalDate date, UUID companyId);
    Optional<ShiftRoster> findByIdAndCompanyId(UUID id, UUID companyId);
}
