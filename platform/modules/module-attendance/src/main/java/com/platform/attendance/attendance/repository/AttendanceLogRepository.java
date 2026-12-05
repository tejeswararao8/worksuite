package com.platform.attendance.attendance.repository;

import com.platform.attendance.attendance.entity.AttendanceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, UUID>, JpaSpecificationExecutor<AttendanceLog> {

    Optional<AttendanceLog> findByEmployeeIdAndDateAndCompanyId(UUID employeeId, LocalDate date, UUID companyId);

    List<AttendanceLog> findByEmployeeIdAndCompanyIdAndDateBetween(UUID employeeId, UUID companyId, LocalDate from, LocalDate to);

    List<AttendanceLog> findByCompanyIdAndDateBetween(UUID companyId, LocalDate from, LocalDate to);

    @Query("SELECT a FROM AttendanceLog a WHERE a.companyId = :companyId AND a.date = :date")
    List<AttendanceLog> findByCompanyIdAndDate(@Param("companyId") UUID companyId, @Param("date") LocalDate date);

    long countByCompanyIdAndDateAndStatus(UUID companyId, LocalDate date, AttendanceLog.AttendanceStatus status);
}
