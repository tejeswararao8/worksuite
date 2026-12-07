package com.platform.expense.category.service;

import com.platform.api.PlatformException;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.expense.category.dto.ExpenseCategoryDto;
import com.platform.expense.category.entity.ExpenseCategory;
import com.platform.expense.category.repository.ExpenseCategoryRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseCategoryService {

    private final ExpenseCategoryRepository repository;

    @Auditable(entity = "ExpenseCategory", action = AuditLog.AuditAction.CREATE)
    public ExpenseCategoryDto.Response create(ExpenseCategoryDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        ExpenseCategory category = ExpenseCategory.builder()
            .name(req.getName()).description(req.getDescription())
            .maxAmountPerClaim(req.getMaxAmountPerClaim())
            .requiresReceipt(req.getRequiresReceipt() != null ? req.getRequiresReceipt() : true)
            .build();
        category.setCompanyId(companyId);
        return toResponse(repository.save(category));
    }

    @Transactional(readOnly = true)
    public List<ExpenseCategoryDto.Response> listAll() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByCompanyIdAndIsActiveTrue(companyId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Auditable(entity = "ExpenseCategory", action = AuditLog.AuditAction.UPDATE)
    public ExpenseCategoryDto.Response update(UUID id, ExpenseCategoryDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        ExpenseCategory category = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("ExpenseCategory"));
        category.setName(req.getName());
        category.setDescription(req.getDescription());
        category.setMaxAmountPerClaim(req.getMaxAmountPerClaim());
        if (req.getRequiresReceipt() != null) category.setRequiresReceipt(req.getRequiresReceipt());
        return toResponse(repository.save(category));
    }

    @Auditable(entity = "ExpenseCategory", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        ExpenseCategory category = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("ExpenseCategory"));
        category.setIsActive(false);
        repository.save(category);
    }

    private ExpenseCategoryDto.Response toResponse(ExpenseCategory c) {
        ExpenseCategoryDto.Response r = new ExpenseCategoryDto.Response();
        r.setId(c.getId()); r.setName(c.getName()); r.setDescription(c.getDescription());
        r.setMaxAmountPerClaim(c.getMaxAmountPerClaim()); r.setRequiresReceipt(c.getRequiresReceipt());
        r.setCreatedAt(c.getCreatedAt());
        return r;
    }
}
