package com.platform.expense.category.controller;

import com.platform.api.ApiResponse;
import com.platform.expense.category.dto.ExpenseCategoryDto;
import com.platform.expense.category.service.ExpenseCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/expenses/categories")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Expense - Categories")
public class ExpenseCategoryController {

    private final ExpenseCategoryService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('EXPENSE_WRITE')")
    @Operation(summary = "Create expense category")
    public ResponseEntity<ApiResponse<ExpenseCategoryDto.Response>> create(
            @Valid @RequestBody ExpenseCategoryDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Category created", service.create(req)));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all expense categories")
    public ResponseEntity<ApiResponse<List<ExpenseCategoryDto.Response>>> listAll() {
        return ResponseEntity.ok(ApiResponse.success(service.listAll()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('EXPENSE_WRITE')")
    @Operation(summary = "Update expense category")
    public ResponseEntity<ApiResponse<ExpenseCategoryDto.Response>> update(
            @PathVariable UUID id, @Valid @RequestBody ExpenseCategoryDto.CreateRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Category updated", service.update(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('EXPENSE_WRITE')")
    @Operation(summary = "Delete expense category")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));
    }
}
