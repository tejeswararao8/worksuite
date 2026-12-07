package com.platform.hr.orgdocument.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.document.MinioStorageService;
import com.platform.hr.orgdocument.dto.OrgDocumentDto;
import com.platform.hr.orgdocument.entity.OrgDocument;
import com.platform.hr.orgdocument.entity.OrgDocument.DocumentCategory;
import com.platform.hr.orgdocument.repository.OrgDocumentRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrgDocumentService {

    private final OrgDocumentRepository repository;
    private final MinioStorageService storageService;

    @Auditable(entity = "OrgDocument", action = AuditLog.AuditAction.CREATE)
    public OrgDocumentDto.Response upload(OrgDocumentDto.UploadRequest req, MultipartFile file, UUID uploadedBy) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        try {
            String filePath = storageService.store(file, companyId.toString(), "org-documents", companyId.toString());
            OrgDocument doc = OrgDocument.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .category(req.getCategory())
                .filePath(filePath)
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .uploadedBy(uploadedBy)
                .publishedAt(LocalDateTime.now())
                .build();
            doc.setCompanyId(companyId);
            doc.setIsActive(true);
            return toResponse(repository.save(doc));
        } catch (Exception e) {
            throw PlatformException.badRequest("File upload failed: " + e.getMessage());
        }
    }

    public PagedResponse<OrgDocumentDto.Response> list(DocumentCategory category, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        var page = category != null
            ? repository.findByCompanyIdAndCategoryAndIsActiveTrue(companyId, category, pageable)
            : repository.findByCompanyIdAndIsActiveTrue(companyId, pageable);
        return PagedResponse.of(page.map(this::toResponse));
    }

    public String getViewUrl(UUID id) {
        OrgDocument doc = findActive(id);
        try {
            return storageService.getPresignedUrl(doc.getFilePath());
        } catch (Exception e) {
            throw PlatformException.badRequest("Could not generate view URL");
        }
    }

    @Auditable(entity = "OrgDocument", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        OrgDocument doc = findActive(id);
        doc.setIsActive(false);
        repository.save(doc);
    }

    // â”€â”€ helpers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private OrgDocument findActive(UUID id) {
        return repository.findById(id)
            .filter(d -> Boolean.TRUE.equals(d.getIsActive())
                && d.getCompanyId().equals(TenantContext.requireTenantId()))
            .orElseThrow(() -> PlatformException.notFound("Document not found"));
    }

    private OrgDocumentDto.Response toResponse(OrgDocument doc) {
        String viewUrl = null;
        try { viewUrl = storageService.getPresignedUrl(doc.getFilePath()); } catch (Exception ignored) {}
        return OrgDocumentDto.Response.builder()
            .id(doc.getId())
            .title(doc.getTitle())
            .description(doc.getDescription())
            .category(doc.getCategory())
            .fileName(doc.getFileName())
            .fileSize(doc.getFileSize())
            .contentType(doc.getContentType())
            .uploadedBy(doc.getUploadedBy())
            .publishedAt(doc.getPublishedAt())
            .viewUrl(viewUrl)
            .build();
    }
}
