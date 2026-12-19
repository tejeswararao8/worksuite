package com.platform.timesheet.approval.repository;

import com.platform.timesheet.approval.entity.TimesheetApproval;
import com.platform.timesheet.approval.entity.TimesheetApproval.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TimesheetApprovalRepository extends JpaRepository<TimesheetApproval, UUID> {
    Page<TimesheetApproval> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, ApprovalStatus status, Pageable pageable);
    Optional<TimesheetApproval> findByEmployeeIdAndCompanyIdAndWeekStartDate(UUID employeeId, UUID companyId, LocalDate weekStartDate);
    Optional<TimesheetApproval> findByIdAndCompanyId(UUID id, UUID companyId);

    /** Pending timesheets for direct reports of the given manager. */
    @Query(value = "SELECT ta.* FROM timesheet_approvals ta JOIN employees e ON e.id = ta.employee_id "
            + "WHERE ta.company_id = :companyId AND ta.status = 'PENDING' AND ta.is_active = true "
            + "AND e.manager_id = :managerId",
            countQuery = "SELECT count(*) FROM timesheet_approvals ta JOIN employees e ON e.id = ta.employee_id "
            + "WHERE ta.company_id = :companyId AND ta.status = 'PENDING' AND ta.is_active = true "
            + "AND e.manager_id = :managerId",
            nativeQuery = true)
    Page<TimesheetApproval> findPendingForManager(@Param("companyId") UUID companyId,
                                                  @Param("managerId") UUID managerId, Pageable pageable);
}
