package com.platform.timesheet.approval.repository;

import com.platform.timesheet.approval.entity.TimesheetApproval;
import com.platform.timesheet.approval.entity.TimesheetApproval.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TimesheetApprovalRepository extends JpaRepository<TimesheetApproval, UUID> {
    Page<TimesheetApproval> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, ApprovalStatus status, Pageable pageable);
    Optional<TimesheetApproval> findByEmployeeIdAndCompanyIdAndWeekStartDate(UUID employeeId, UUID companyId, LocalDate weekStartDate);
    Optional<TimesheetApproval> findByIdAndCompanyId(UUID id, UUID companyId);
}
