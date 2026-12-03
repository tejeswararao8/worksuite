package com.platform.expense.expense.dto;

import com.platform.expense.expense.entity.Expense.ExpenseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class ExpenseDto {

    @Data
    public static class CreateRequest {
        @NotNull private UUID employeeId;
        @NotNull private UUID categoryId;
        @NotBlank private String title;
        private String description;
        @NotNull private Double amount;
        private String currency = "AED";
        @NotNull private LocalDate expenseDate;
        private String receiptUrl;
    }

    @Data
    public static class ApproveRequest {
        private String remarks;
    }

    @Data
    public static class RejectRequest {
        @NotBlank private String rejectionRemarks;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private UUID categoryId;
        private String categoryName;
        private String title;
        private String description;
        private Double amount;
        private String currency;
        private LocalDate expenseDate;
        private String receiptUrl;
        private ExpenseStatus status;
        private UUID approvedBy;
        private LocalDate approvedAt;
        private String rejectionRemarks;
        private LocalDate reimbursedAt;
        private LocalDateTime createdAt;
    }
}
