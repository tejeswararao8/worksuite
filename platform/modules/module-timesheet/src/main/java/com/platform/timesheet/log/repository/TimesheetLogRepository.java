package com.platform.timesheet.log.repository;

import com.platform.timesheet.log.entity.TimesheetLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TimesheetLogRepository extends JpaRepository<TimesheetLog, UUID> {
    Page<TimesheetLog> findByEmployeeIdAndCompanyIdAndIsActiveTrue(UUID employeeId, UUID companyId, Pageable pageable);
    List<TimesheetLog> findByEmployeeIdAndCompanyIdAndLogDateBetweenAndIsActiveTrue(UUID employeeId, UUID companyId, LocalDate from, LocalDate to);
    Optional<TimesheetLog> findByIdAndCompanyId(UUID id, UUID companyId);

    @Query("SELECT COALESCE(SUM(t.hoursLogged), 0) FROM TimesheetLog t WHERE t.employeeId = :employeeId AND t.companyId = :companyId AND t.logDate BETWEEN :from AND :to AND t.isActive = true")
    Double sumHoursByEmployeeAndDateRange(UUID employeeId, UUID companyId, LocalDate from, LocalDate to);
}
