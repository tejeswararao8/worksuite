package com.platform.hr.employee.repository;

import com.platform.hr.employee.entity.Employee;
import com.platform.hr.employee.entity.Employee.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {
    boolean existsByEmailAndCompanyId(String email, UUID companyId);
    Optional<Employee> findByIdAndCompanyIdAndIsActiveTrue(UUID id, UUID companyId);
    long countByCompanyIdAndEmploymentStatus(UUID companyId, EmploymentStatus status);
    long countByCompanyIdAndIsActiveTrue(UUID companyId);
    List<Employee> findByTeamIdAndCompanyIdAndIsActiveTrue(UUID teamId, UUID companyId);
    List<Employee> findByManagerIdAndCompanyIdAndIsActiveTrue(UUID managerId, UUID companyId);
    List<Employee> findByDepartmentIdAndCompanyIdAndIsActiveTrue(UUID departmentId, UUID companyId);
    List<Employee> findByBranchIdAndCompanyIdAndIsActiveTrue(UUID branchId, UUID companyId);
    Page<Employee> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);

    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(e.employeeCode, 4) AS int)), 0) FROM Employee e WHERE e.companyId = :companyId")
    int findMaxEmployeeCodeSequence(UUID companyId);

    // ─── Analytics queries ────────────────────────────────────────────────────

    @Query("SELECT d.name, COUNT(e) FROM Employee e LEFT JOIN Department d ON e.departmentId = d.id WHERE e.companyId = :companyId AND e.isActive = true GROUP BY d.name")
    List<Object[]> countByDepartmentAndCompanyId(@Param("companyId") UUID companyId);

    @Query("SELECT b.name, COUNT(e) FROM Employee e LEFT JOIN Branch b ON e.branchId = b.id WHERE e.companyId = :companyId AND e.isActive = true GROUP BY b.name")
    List<Object[]> countByBranchAndCompanyId(@Param("companyId") UUID companyId);

    @Query("SELECT e.gender, COUNT(e) FROM Employee e WHERE e.companyId = :companyId AND e.isActive = true GROUP BY e.gender")
    List<Object[]> countByGenderAndCompanyId(@Param("companyId") UUID companyId);

    @Query("SELECT YEAR(e.dateOfBirth), COUNT(e) FROM Employee e WHERE e.companyId = :companyId AND e.isActive = true AND e.dateOfBirth IS NOT NULL GROUP BY YEAR(e.dateOfBirth)")
    List<Object[]> findDobByCompanyId(@Param("companyId") UUID companyId);

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.companyId = :companyId AND e.isActive = true")
    long countActiveByCompanyId(@Param("companyId") UUID companyId);

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.companyId = :companyId AND YEAR(e.joiningDate) = :year AND MONTH(e.joiningDate) = :month")
    long countHiredInMonth(@Param("companyId") UUID companyId, @Param("year") int year, @Param("month") int month);

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.companyId = :companyId AND e.employmentStatus = 'TERMINATED' AND YEAR(e.updatedAt) = :year AND MONTH(e.updatedAt) = :month")
    long countTerminatedInMonth(@Param("companyId") UUID companyId, @Param("year") int year, @Param("month") int month);

    @Query(value = "SELECT lb.leave_type_name, SUM(lb.total_days), SUM(lb.used_days) FROM leave_balances lb WHERE lb.company_id = :companyId AND lb.year = :year GROUP BY lb.leave_type_name", nativeQuery = true)
    List<Object[]> leaveUtilizationByType(@Param("companyId") UUID companyId, @Param("year") int year);

    @Query(value = "SELECT COUNT(*) FROM leave_requests lr WHERE lr.company_id = :companyId AND YEAR(lr.start_date) = :year AND MONTH(lr.start_date) = :month", nativeQuery = true)
    long countLeaveRequestsInMonth(@Param("companyId") UUID companyId, @Param("year") int year, @Param("month") int month);

    @Query(value = "SELECT COUNT(*) FROM leave_requests lr WHERE lr.company_id = :companyId AND lr.status = 'PENDING'", nativeQuery = true)
    long countPendingLeaves(@Param("companyId") UUID companyId);

    @Query(value = "SELECT ec.name, SUM(e.amount), COUNT(e) FROM expenses e LEFT JOIN expense_categories ec ON e.category_id = ec.id WHERE e.company_id = :companyId AND e.expense_date BETWEEN :from AND :to GROUP BY ec.name", nativeQuery = true)
    List<Object[]> expenseSumByCategory(@Param("companyId") UUID companyId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = "SELECT COALESCE(SUM(e.amount), 0) FROM expenses e WHERE e.company_id = :companyId AND YEAR(e.expense_date) = :year AND MONTH(e.expense_date) = :month", nativeQuery = true)
    Number sumExpensesInMonth(@Param("companyId") UUID companyId, @Param("year") int year, @Param("month") int month);

    @Query(value = "SELECT COUNT(*) FROM expenses e WHERE e.company_id = :companyId AND e.status = 'PENDING'", nativeQuery = true)
    long countPendingExpenses(@Param("companyId") UUID companyId);

    @Query(value = "SELECT ja.stage, COUNT(*) FROM job_applications ja WHERE ja.company_id = :companyId GROUP BY ja.stage", nativeQuery = true)
    List<Object[]> applicationsByStage(@Param("companyId") UUID companyId);

    @Query(value = "SELECT COALESCE(AVG(DATEDIFF(ja.updated_at, ja.created_at)), 0) FROM job_applications ja WHERE ja.company_id = :companyId AND ja.stage = 'HIRED' AND YEAR(ja.updated_at) = :year AND MONTH(ja.updated_at) = :month", nativeQuery = true)
    Number avgDaysToHireInMonth(@Param("companyId") UUID companyId, @Param("year") int year, @Param("month") int month);

    @Query(value = "SELECT tl.employee_id, CONCAT(e.first_name, ' ', e.last_name), SUM(tl.hours_logged) FROM timesheet_logs tl LEFT JOIN employees e ON tl.employee_id = e.id WHERE tl.company_id = :companyId AND tl.log_date BETWEEN :from AND :to GROUP BY tl.employee_id, e.first_name, e.last_name", nativeQuery = true)
    List<Object[]> timesheetUtilization(@Param("companyId") UUID companyId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = "SELECT CASE WHEN a.final_rating < 2 THEN 'Below Expectations' WHEN a.final_rating < 3 THEN 'Meets Expectations' WHEN a.final_rating < 4 THEN 'Exceeds Expectations' ELSE 'Outstanding' END, COUNT(*) FROM appraisals a WHERE a.company_id = :companyId AND a.cycle_year = :year AND a.final_rating IS NOT NULL GROUP BY 1", nativeQuery = true)
    List<Object[]> appraisalRatingDistribution(@Param("companyId") UUID companyId, @Param("year") int year);

    @Query(value = "SELECT COUNT(*) FROM helpdesk_tickets ht WHERE ht.company_id = :companyId AND ht.status IN ('OPEN','IN_PROGRESS')", nativeQuery = true)
    long countOpenTickets(@Param("companyId") UUID companyId);
}
