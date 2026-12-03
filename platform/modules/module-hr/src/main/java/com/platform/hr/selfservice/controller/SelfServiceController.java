package com.platform.hr.selfservice.controller;

import com.platform.api.ApiResponse;
import com.platform.api.PlatformException;
import com.platform.hr.bank.dto.BankDetailDto;
import com.platform.hr.bank.service.BankDetailService;
import com.platform.hr.employee.dto.EmployeeDto;
import com.platform.hr.employee.entity.Employee;
import com.platform.hr.employee.repository.EmployeeRepository;
import com.platform.hr.selfservice.dto.SelfServiceDto;
import com.platform.security.user.UserPrincipal;
import com.platform.tenancy.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Self-Service Portal")
public class SelfServiceController {

    private final EmployeeRepository employeeRepository;
    private final BankDetailService bankDetailService;

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my profile")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> getMyProfile() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        UUID userId = UserPrincipal.currentUserId();
        Employee emp = employeeRepository.findByIdAndCompanyIdAndIsActiveTrue(userId, companyId)
            .orElseThrow(() -> PlatformException.notFound("Employee profile"));
        return ResponseEntity.ok(ApiResponse.success(toResponse(emp)));
    }

    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update my personal details")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> updateMyProfile(
        @Valid @RequestBody SelfServiceDto.UpdateProfileRequest req) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        UUID userId = UserPrincipal.currentUserId();
        Employee emp = employeeRepository.findByIdAndCompanyIdAndIsActiveTrue(userId, companyId)
            .orElseThrow(() -> PlatformException.notFound("Employee profile"));

        if (req.getMobile() != null)          emp.setMobile(req.getMobile());
        if (req.getAlternateMobile() != null)  emp.setAlternateMobile(req.getAlternateMobile());
        if (req.getGender() != null)           emp.setGender(req.getGender());
        if (req.getDateOfBirth() != null)      emp.setDateOfBirth(req.getDateOfBirth());
        if (req.getNationality() != null)      emp.setNationality(req.getNationality());
        if (req.getMaritalStatus() != null)    emp.setMaritalStatus(req.getMaritalStatus());
        if (req.getBloodGroup() != null)       emp.setBloodGroup(req.getBloodGroup());
        if (req.getCurrentAddress() != null)   emp.setCurrentAddress(req.getCurrentAddress());
        if (req.getPermanentAddress() != null) emp.setPermanentAddress(req.getPermanentAddress());

        return ResponseEntity.ok(ApiResponse.success("Profile updated", toResponse(employeeRepository.save(emp))));
    }

    @GetMapping("/bank-details")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my bank details")
    public ResponseEntity<ApiResponse<List<BankDetailDto.Response>>> getMyBankDetails() {
        UUID userId = UserPrincipal.currentUserId();
        return ResponseEntity.ok(ApiResponse.success(bankDetailService.findByEmployee(userId)));
    }

    @PostMapping("/bank-details")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Add my bank detail")
    public ResponseEntity<ApiResponse<BankDetailDto.Response>> addBankDetail(
        @Valid @RequestBody BankDetailDto.CreateRequest req) {
        UUID userId = UserPrincipal.currentUserId();
        return ResponseEntity.ok(ApiResponse.success("Bank detail added", bankDetailService.create(userId, req)));
    }

    @PutMapping("/bank-details/{bankId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update my bank detail")
    public ResponseEntity<ApiResponse<BankDetailDto.Response>> updateBankDetail(
        @PathVariable UUID bankId, @Valid @RequestBody BankDetailDto.UpdateRequest req) {
        UUID userId = UserPrincipal.currentUserId();
        return ResponseEntity.ok(ApiResponse.success("Bank detail updated", bankDetailService.update(userId, bankId, req)));
    }

    private EmployeeDto.Response toResponse(Employee e) {
        EmployeeDto.Response r = new EmployeeDto.Response();
        r.setId(e.getId()); r.setEmployeeCode(e.getEmployeeCode());
        r.setFirstName(e.getFirstName()); r.setLastName(e.getLastName());
        r.setEmail(e.getEmail()); r.setMobile(e.getMobile());
        r.setGender(e.getGender()); r.setDateOfBirth(e.getDateOfBirth());
        r.setNationality(e.getNationality()); r.setMaritalStatus(e.getMaritalStatus());
        r.setBloodGroup(e.getBloodGroup()); r.setPhotoUrl(e.getPhotoUrl());
        r.setJoiningDate(e.getJoiningDate()); r.setBranchId(e.getBranchId());
        r.setDepartmentId(e.getDepartmentId()); r.setTeamId(e.getTeamId());
        r.setDesignationId(e.getDesignationId()); r.setManagerId(e.getManagerId());
        r.setWorkLocation(e.getWorkLocation()); r.setEmploymentStatus(e.getEmploymentStatus());
        r.setEmploymentType(e.getEmploymentType()); r.setCreatedAt(e.getCreatedAt());
        return r;
    }
}
