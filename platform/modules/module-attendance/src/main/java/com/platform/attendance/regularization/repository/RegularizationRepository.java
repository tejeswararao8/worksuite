package com.platform.attendance.regularization.repository;

import com.platform.attendance.regularization.entity.Regularization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegularizationRepository extends JpaRepository<Regularization, UUID> {
    Page<Regularization> findByCompanyId(UUID companyId, Pageable pageable);
    List<Regularization> findByEmployeeIdAndCompanyId(UUID employeeId, UUID companyId);
    Page<Regularization> findByEmployeeIdAndCompanyId(UUID employeeId, UUID companyId, Pageable pageable);
    Page<Regularization> findByEmployeeIdAndCompanyIdAndStatus(UUID employeeId, UUID companyId,
                                                               Regularization.RegularizationStatus status, Pageable pageable);
    Optional<Regularization> findByIdAndCompanyId(UUID id, UUID companyId);
    Page<Regularization> findByCompanyIdAndStatus(UUID companyId, Regularization.RegularizationStatus status, Pageable pageable);
    boolean existsByEmployeeIdAndCompanyIdAndDateAndStatus(UUID employeeId, UUID companyId, LocalDate date,
                                                           Regularization.RegularizationStatus status);

    /** Pending corrections of the direct reports of the given manager (same tenant). */
    @Query(value = "SELECT r.* FROM attendance_regularizations r JOIN employees e ON e.id = r.employee_id "
            + "WHERE r.company_id = :companyId AND e.company_id = :companyId AND r.status = 'PENDING' "
            + "AND e.manager_id = :managerId ORDER BY r.date DESC",
            countQuery = "SELECT count(*) FROM attendance_regularizations r JOIN employees e ON e.id = r.employee_id "
            + "WHERE r.company_id = :companyId AND e.company_id = :companyId AND r.status = 'PENDING' "
            + "AND e.manager_id = :managerId",
            nativeQuery = true)
    Page<Regularization> findPendingForManager(@Param("companyId") UUID companyId,
                                               @Param("managerId") UUID managerId, Pageable pageable);
}
