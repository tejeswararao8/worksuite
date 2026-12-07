package com.platform.hr.selfservice.controller;

import com.platform.api.ApiResponse;
import com.platform.api.PlatformException;
import com.platform.document.Document;
import com.platform.hr.bank.dto.BankDetailDto;
import com.platform.hr.bank.service.BankDetailService;
import com.platform.hr.emergency.dto.EmergencyContactDto;
import com.platform.hr.emergency.service.EmergencyContactService;
import com.platform.hr.employee.entity.Employee;
import com.platform.hr.employee.repository.EmployeeRepository;
import com.platform.hr.selfservice.dto.SelfServiceDto;
import com.platform.hr.selfservice.service.MyDocumentService;
import com.platform.hr.selfservice.service.MyWorkspaceService;
import com.platform.security.CurrentEmployee;
import com.platform.tenancy.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * My Workspace self-service. Every endpoint acts on the employee linked to the caller's token
 * (@CurrentEmployee, resolved inside the caller's tenant); no employee id is accepted from the client.
 */
@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Self-Service Portal")
public class SelfServiceController {

    private final EmployeeRepository employeeRepository;
    private final BankDetailService bankDetailService;
    private final EmergencyContactService emergencyContactService;
    private final MyDocumentService documentService;
    private final MyWorkspaceService workspaceService;

    // ------------------------------------------------------------------ profile

    @GetMapping("/profile")
    @Operation(summary = "Get my profile")
    public ResponseEntity<ApiResponse<SelfServiceDto.ProfileResponse>> getMyProfile(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(toResponse(load(employeeId))));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update my personal and contact details")
    public ResponseEntity<ApiResponse<SelfServiceDto.ProfileResponse>> updateMyProfile(
            @CurrentEmployee UUID employeeId,
            @Valid @RequestBody SelfServiceDto.UpdateProfileRequest req) {
        Employee emp = load(employeeId);

        if (req.getMobile() != null) {
            if (req.getMobile().isBlank()) throw PlatformException.badRequest("Mobile number cannot be empty");
            emp.setMobile(req.getMobile().trim());
        }
        if (req.getAlternateMobile() != null)  emp.setAlternateMobile(emptyToNull(req.getAlternateMobile()));
        if (req.getGender() != null)           emp.setGender(req.getGender());
        if (req.getDateOfBirth() != null) {
            if (req.getDateOfBirth().isAfter(LocalDate.now().minusYears(14)))
                throw PlatformException.badRequest("Date of birth is not plausible for an employee");
            emp.setDateOfBirth(req.getDateOfBirth());
        }
        if (req.getNationality() != null)      emp.setNationality(emptyToNull(req.getNationality()));
        if (req.getMaritalStatus() != null)    emp.setMaritalStatus(req.getMaritalStatus());
        if (req.getBloodGroup() != null)       emp.setBloodGroup(emptyToNull(req.getBloodGroup()));
        if (req.getCurrentAddress() != null)   emp.setCurrentAddress(emptyToNull(req.getCurrentAddress()));
        if (req.getPermanentAddress() != null) emp.setPermanentAddress(emptyToNull(req.getPermanentAddress()));

        return ResponseEntity.ok(ApiResponse.success("Profile updated", toResponse(employeeRepository.save(emp))));
    }

    @GetMapping("/employment")
    @Operation(summary = "Get my employment details (read-only)")
    public ResponseEntity<ApiResponse<SelfServiceDto.EmploymentResponse>> getMyEmployment(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(workspaceService.employment(employeeId)));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "My Workspace summary: attendance, leave, holidays, notifications")
    public ResponseEntity<ApiResponse<SelfServiceDto.DashboardResponse>> getMyDashboard(@CurrentEmployee UUID employeeId) {
        Employee emp = load(employeeId);
        return ResponseEntity.ok(ApiResponse.success(
                workspaceService.dashboard(employeeId, emp.getFirstName(), emp.getLastName())));
    }

    // ------------------------------------------------------------------ emergency contacts

    @GetMapping("/emergency-contacts")
    public ResponseEntity<ApiResponse<List<EmergencyContactDto.Response>>> getMyContacts(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(emergencyContactService.findByEmployee(employeeId)));
    }

    @PostMapping("/emergency-contacts")
    public ResponseEntity<ApiResponse<EmergencyContactDto.Response>> addContact(
            @CurrentEmployee UUID employeeId, @Valid @RequestBody EmergencyContactDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Emergency contact added", emergencyContactService.create(employeeId, req)));
    }

    @PutMapping("/emergency-contacts/{contactId}")
    public ResponseEntity<ApiResponse<EmergencyContactDto.Response>> updateContact(
            @CurrentEmployee UUID employeeId, @PathVariable UUID contactId,
            @Valid @RequestBody EmergencyContactDto.UpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Emergency contact updated",
                emergencyContactService.update(employeeId, contactId, req)));
    }

    @DeleteMapping("/emergency-contacts/{contactId}")
    public ResponseEntity<Void> deleteContact(@CurrentEmployee UUID employeeId, @PathVariable UUID contactId) {
        emergencyContactService.delete(employeeId, contactId);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------------ bank details (always masked)

    @GetMapping("/bank-details")
    @Operation(summary = "Get my bank details (account number and IBAN masked)")
    public ResponseEntity<ApiResponse<List<BankDetailDto.Response>>> getMyBankDetails(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(bankDetailService.findByEmployee(employeeId)));
    }

    @PostMapping("/bank-details")
    @Operation(summary = "Add my bank detail")
    public ResponseEntity<ApiResponse<BankDetailDto.Response>> addBankDetail(
            @CurrentEmployee UUID employeeId, @Valid @RequestBody BankDetailDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bank detail added", bankDetailService.create(employeeId, req)));
    }

    @PutMapping("/bank-details/{bankId}")
    @Operation(summary = "Update my bank detail")
    public ResponseEntity<ApiResponse<BankDetailDto.Response>> updateBankDetail(
            @CurrentEmployee UUID employeeId, @PathVariable UUID bankId,
            @Valid @RequestBody BankDetailDto.UpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Bank detail updated", bankDetailService.update(employeeId, bankId, req)));
    }

    @DeleteMapping("/bank-details/{bankId}")
    @Operation(summary = "Remove my bank detail")
    public ResponseEntity<Void> deleteBankDetail(@CurrentEmployee UUID employeeId, @PathVariable UUID bankId) {
        bankDetailService.delete(employeeId, bankId);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------------ documents (MinIO)

    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<List<SelfServiceDto.DocumentView>>> getMyDocuments(@CurrentEmployee UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.list(employeeId)));
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<SelfServiceDto.DocumentView>> uploadDocument(
            @CurrentEmployee UUID employeeId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "documentType", required = false) Document.DocumentType documentType,
            @RequestParam(value = "documentNumber", required = false) String documentNumber,
            @RequestParam(value = "issueDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate issueDate,
            @RequestParam(value = "expiryDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Document uploaded",
                documentService.upload(employeeId, file, documentType, documentNumber, issueDate, expiryDate)));
    }

    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<byte[]> downloadDocument(@CurrentEmployee UUID employeeId, @PathVariable UUID documentId) {
        MyDocumentService.Download d = documentService.download(employeeId, documentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(d.fileName(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(d.contentType() != null ? MediaType.parseMediaType(d.contentType()) : MediaType.APPLICATION_OCTET_STREAM)
                .body(d.bytes());
    }

    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> deleteDocument(@CurrentEmployee UUID employeeId, @PathVariable UUID documentId) {
        documentService.delete(employeeId, documentId);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------------ helpers

    private Employee load(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return employeeRepository.findByIdAndCompanyIdAndIsActiveTrue(employeeId, companyId)
                .orElseThrow(() -> PlatformException.notFound("Employee profile"));
    }

    private static String emptyToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private SelfServiceDto.ProfileResponse toResponse(Employee e) {
        return SelfServiceDto.ProfileResponse.builder()
                .id(e.getId()).employeeCode(e.getEmployeeCode())
                .firstName(e.getFirstName()).lastName(e.getLastName())
                .email(e.getEmail()).mobile(e.getMobile()).alternateMobile(e.getAlternateMobile())
                .gender(e.getGender()).dateOfBirth(e.getDateOfBirth())
                .nationality(e.getNationality()).maritalStatus(e.getMaritalStatus())
                .bloodGroup(e.getBloodGroup()).photoUrl(e.getPhotoUrl())
                .currentAddress(e.getCurrentAddress()).permanentAddress(e.getPermanentAddress())
                .joiningDate(e.getJoiningDate()).branchId(e.getBranchId())
                .departmentId(e.getDepartmentId()).teamId(e.getTeamId())
                .designationId(e.getDesignationId()).managerId(e.getManagerId())
                .workLocation(e.getWorkLocation()).employmentStatus(e.getEmploymentStatus())
                .employmentType(e.getEmploymentType()).createdAt(e.getCreatedAt())
                .build();
    }
}
