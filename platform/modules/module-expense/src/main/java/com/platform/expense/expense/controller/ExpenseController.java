package com.platform.expense.expense.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.expense.expense.dto.ExpenseDto;
import com.platform.expense.expense.service.ExpenseService;
import com.platform.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Expense Management")
public class ExpenseController {

    private final ExpenseService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Submit expense claim")
    public ResponseEntity<ApiResponse<ExpenseDto.Response>> create(@Valid @RequestBody ExpenseDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Expense submitted", service.create(req)));
    }

    @GetMapping("/my/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "My expenses")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseDto.Response>>> myExpenses(
        @PathVariable UUID employeeId,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.myExpenses(employeeId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyAuthority('EXPENSE_APPROVE')")
    @Operation(summary = "Pending approvals")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseDto.Response>>> pendingApprovals(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.pendingApprovals(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('EXPENSE_APPROVE')")
    @Operation(summary = "Approve expense")
    public ResponseEntity<ApiResponse<ExpenseDto.Response>> approve(
        @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Expense approved", service.approve(id, principal.getId())));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyAuthority('EXPENSE_APPROVE')")
    @Operation(summary = "Reject expense")
    public ResponseEntity<ApiResponse<ExpenseDto.Response>> reject(
        @PathVariable UUID id, @Valid @RequestBody ExpenseDto.RejectRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Expense rejected", service.reject(id, req)));
    }

    @PutMapping("/{id}/reimburse")
    @PreAuthorize("hasAnyAuthority('EXPENSE_APPROVE')")
    @Operation(summary = "Mark expense as reimbursed")
    public ResponseEntity<ApiResponse<ExpenseDto.Response>> reimburse(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Expense reimbursed", service.markReimbursed(id)));
    }
}
