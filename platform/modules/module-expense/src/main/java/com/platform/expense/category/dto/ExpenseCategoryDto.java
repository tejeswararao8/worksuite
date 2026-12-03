package com.platform.expense.category.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

public class ExpenseCategoryDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String name;
        private String description;
        private Double maxAmountPerClaim;
        private Boolean requiresReceipt = true;
    }

    @Data
    public static class Response {
        private UUID id;
        private String name;
        private String description;
        private Double maxAmountPerClaim;
        private Boolean requiresReceipt;
        private LocalDateTime createdAt;
    }
}
