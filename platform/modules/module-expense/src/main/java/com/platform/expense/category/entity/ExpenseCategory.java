package com.platform.expense.category.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "expense_categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExpenseCategory extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "max_amount_per_claim")
    private Double maxAmountPerClaim;

    @Column(name = "requires_receipt", nullable = false)
    private Boolean requiresReceipt = true;
}
