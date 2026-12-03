package com.platform.hr.orgdocument.controller;

import com.platform.api.ApiResponse;
import com.platform.api.response.PagedResponse;
import com.platform.hr.orgdocument.dto.OrgDocumentDto;
import com.platform.hr.orgdocument.entity.OrgDocument.DocumentCategory;
import com.platform.hr.orgdocument.service.OrgDocumentService;
import com.platform.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hr/org-documents")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "HR - Org Documents")
public class OrgDocumentController {

    private final OrgDocumentService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('HR_ADMIN', 'DOCUMENT_WRITE')")
    @Operation(summary = "Upload an organization document")
    public ResponseEntity<ApiResponse<OrgDocumentDto.Response>> upload(
        @RequestPart("title")       String title,
        @RequestPart("category")    String category,
        @RequestPart(value = "description", required = false) String description,
        @RequestPart("file")        MultipartFile file
    ) {
        OrgDocumentDto.UploadRequest req = new OrgDocumentDto.UploadRequest();
        req.setTitle(title);
        req.setDescription(description);
        req.setCategory(DocumentCategory.valueOf(category));
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Document uploaded", service.upload(req, file, UserPrincipal.currentUserId())));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List organization documents, optionally filtered by category")
    public ResponseEntity<ApiResponse<PagedResponse<OrgDocumentDto.Response>>> list(
        @RequestParam(required = false) DocumentCategory category,
        @RequestParam(defaultValue = "0")  int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
            service.list(category, PageRequest.of(page, size, Sort.by("publishedAt").descending()))));
    }

    @GetMapping("/{id}/view-url")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a presigned view/download URL for a document")
    public ResponseEntity<ApiResponse<String>> viewUrl(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.getViewUrl(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('HR_ADMIN', 'DOCUMENT_WRITE')")
    @Operation(summary = "Delete (soft-delete) an organization document")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Document deleted", null));
    }
}
