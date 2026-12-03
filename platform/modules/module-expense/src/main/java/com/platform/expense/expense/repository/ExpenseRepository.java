package com.platform.expense.expense.repository;

import com.platform.expense.expense.entity.Expense;
import com.platform.expense.expense.entity.Expense.ExpenseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {
    Page<Expense> findByEmployeeIdAndCompanyIdAndIsActiveTrue(UUID employeeId, UUID companyId, Pageable pageable);
    Page<Expense> findByCompanyIdAndStatusAndIsActiveTrue(UUID companyId, ExpenseStatus status, Pageable pageable);
    Optional<Expense> findByIdAndCompanyId(UUID id, UUID companyId);
}
