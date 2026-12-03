package com.platform.expense.category.repository;

import com.platform.expense.category.entity.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategory, UUID> {
    List<ExpenseCategory> findByCompanyIdAndIsActiveTrue(UUID companyId);
    Optional<ExpenseCategory> findByIdAndCompanyIdAndIsActiveTrue(UUID id, UUID companyId);
}
