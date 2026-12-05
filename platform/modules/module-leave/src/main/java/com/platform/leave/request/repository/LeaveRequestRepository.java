package com.platform.leave.request.repository;

import com.platform.leave.request.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID>, JpaSpecificationExecutor<LeaveRequest> {
    Page<LeaveRequest> findByEmployeeIdAndCompanyId(UUID employeeId, UUID companyId, Pageable pageable);
    Page<LeaveRequest> findByCompanyIdAndStatus(UUID companyId, LeaveRequest.LeaveStatus status, Pageable pageable);
    Optional<LeaveRequest> findByIdAndCompanyId(UUID id, UUID companyId);
    Page<LeaveRequest> findByCompanyId(UUID companyId, Pageable pageable);

    long countByEmployeeIdAndCompanyIdAndStatus(UUID employeeId, UUID companyId, LeaveRequest.LeaveStatus status);

    long countByCompanyIdAndStatus(UUID companyId, LeaveRequest.LeaveStatus status);

    @Query(value = "SELECT count(*) FROM leave_requests r JOIN employees e ON e.id = r.employee_id "
            + "WHERE r.company_id = :companyId AND e.company_id = :companyId AND r.status = 'PENDING' "
            + "AND e.manager_id = :managerId", nativeQuery = true)
    long countPendingForManager(@Param("companyId") UUID companyId, @Param("managerId") UUID managerId);

    /** Pending requests of the direct reports of the given manager (same tenant). */
    @Query(value = "SELECT r.* FROM leave_requests r JOIN employees e ON e.id = r.employee_id "
            + "WHERE r.company_id = :companyId AND e.company_id = :companyId AND r.status = 'PENDING' "
            + "AND e.manager_id = :managerId",
            countQuery = "SELECT count(*) FROM leave_requests r JOIN employees e ON e.id = r.employee_id "
            + "WHERE r.company_id = :companyId AND e.company_id = :companyId AND r.status = 'PENDING' "
            + "AND e.manager_id = :managerId",
            nativeQuery = true)
    Page<LeaveRequest> findPendingForManager(@Param("companyId") UUID companyId,
                                             @Param("managerId") UUID managerId, Pageable pageable);

    @Query("SELECT count(r) FROM LeaveRequest r WHERE r.companyId = :companyId AND r.employeeId = :employeeId "
            + "AND r.status IN (com.platform.leave.request.entity.LeaveRequest$LeaveStatus.PENDING, "
            + "com.platform.leave.request.entity.LeaveRequest$LeaveStatus.APPROVED) "
            + "AND r.startDate <= :endDate AND r.endDate >= :startDate AND r.id <> :excludeId")
    long countOverlapping(@Param("companyId") UUID companyId, @Param("employeeId") UUID employeeId,
                          @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
                          @Param("excludeId") UUID excludeId);
}

