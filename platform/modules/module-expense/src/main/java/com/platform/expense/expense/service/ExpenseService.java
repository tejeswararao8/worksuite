package com.platform.expense.expense.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.expense.category.repository.ExpenseCategoryRepository;
import com.platform.expense.expense.dto.ExpenseDto;
import com.platform.expense.expense.entity.Expense;
import com.platform.expense.expense.entity.Expense.ExpenseStatus;
import com.platform.expense.expense.repository.ExpenseRepository;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private final ExpenseRepository repository;
    private final ExpenseCategoryRepository categoryRepository;
    private final NotificationService notificationService;

    @Auditable(entity = "Expense", action = AuditLog.AuditAction.CREATE)
    public ExpenseDto.Response create(ExpenseDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        String categoryName = categoryRepository.findByIdAndCompanyIdAndIsActiveTrue(req.getCategoryId(), companyId)
            .map(c -> c.getName())
            .orElseThrow(() -> PlatformException.notFound("ExpenseCategory"));
        Expense expense = Expense.builder()
            .employeeId(req.getEmployeeId()).categoryId(req.getCategoryId())
            .categoryName(categoryName).title(req.getTitle()).description(req.getDescription())
            .amount(req.getAmount()).currency(req.getCurrency() != null ? req.getCurrency() : "AED")
            .expenseDate(req.getExpenseDate()).receiptUrl(req.getReceiptUrl())
            .status(ExpenseStatus.PENDING).build();
        expense.setCompanyId(companyId);
        return toResponse(repository.save(expense));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ExpenseDto.Response> myExpenses(UUID employeeId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByEmployeeIdAndCompanyIdAndIsActiveTrue(employeeId, companyId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ExpenseDto.Response> pendingApprovals(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByCompanyIdAndStatusAndIsActiveTrue(companyId, ExpenseStatus.PENDING, pageable).map(this::toResponse));
    }

    @Auditable(entity = "Expense", action = AuditLog.AuditAction.UPDATE)
    public ExpenseDto.Response approve(UUID id, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Expense expense = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Expense"));
        if (expense.getStatus() != ExpenseStatus.PENDING)
            throw PlatformException.badRequest("Only pending expenses can be approved");
        expense.setStatus(ExpenseStatus.APPROVED);
        expense.setApprovedBy(approverId);
        expense.setApprovedAt(LocalDate.now());
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(expense.getEmployeeId())
            .title("Expense Approved").message("Your expense '" + expense.getTitle() + "' has been approved.")
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("EXPENSE").build());
        return toResponse(repository.save(expense));
    }

    @Auditable(entity = "Expense", action = AuditLog.AuditAction.UPDATE)
    public ExpenseDto.Response reject(UUID id, ExpenseDto.RejectRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Expense expense = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Expense"));
        expense.setStatus(ExpenseStatus.REJECTED);
        expense.setRejectionRemarks(req.getRejectionRemarks());
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId).recipientId(expense.getEmployeeId())
            .title("Expense Rejected").message("Your expense '" + expense.getTitle() + "' was rejected: " + req.getRejectionRemarks())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("EXPENSE").build());
        return toResponse(repository.save(expense));
    }

    @Auditable(entity = "Expense", action = AuditLog.AuditAction.UPDATE)
    public ExpenseDto.Response markReimbursed(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Expense expense = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("Expense"));
        if (expense.getStatus() != ExpenseStatus.APPROVED)
            throw PlatformException.badRequest("Only approved expenses can be reimbursed");
        expense.setStatus(ExpenseStatus.REIMBURSED);
        expense.setReimbursedAt(LocalDate.now());
        return toResponse(repository.save(expense));
    }

    private ExpenseDto.Response toResponse(Expense e) {
        ExpenseDto.Response r = new ExpenseDto.Response();
        r.setId(e.getId()); r.setEmployeeId(e.getEmployeeId()); r.setCategoryId(e.getCategoryId());
        r.setCategoryName(e.getCategoryName()); r.setTitle(e.getTitle()); r.setDescription(e.getDescription());
        r.setAmount(e.getAmount()); r.setCurrency(e.getCurrency()); r.setExpenseDate(e.getExpenseDate());
        r.setReceiptUrl(e.getReceiptUrl()); r.setStatus(e.getStatus()); r.setApprovedBy(e.getApprovedBy());
        r.setApprovedAt(e.getApprovedAt()); r.setRejectionRemarks(e.getRejectionRemarks());
        r.setReimbursedAt(e.getReimbursedAt()); r.setCreatedAt(e.getCreatedAt());
        return r;
    }
}
