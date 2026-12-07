package com.platform.hr.selfservice.service;

import com.platform.api.PlatformException;
import com.platform.document.Document;
import com.platform.document.DocumentRepository;
import com.platform.document.MinioStorageService;
import com.platform.hr.selfservice.dto.SelfServiceDto;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The signed-in employee's own documents, stored in MinIO through the existing core-document service. */
@Slf4j
@Service
@RequiredArgsConstructor
public class MyDocumentService {

    public static final String ENTITY_TYPE = "EMPLOYEE";
    static final long MAX_BYTES = 10L * 1024 * 1024;
    static final Map<String, String> ALLOWED = Map.of(
            "application/pdf", "pdf",
            "image/png", "png",
            "image/jpeg", "jpg");

    private final DocumentRepository repo;
    private final MinioStorageService storage;

    public List<SelfServiceDto.DocumentView> list(UUID employeeId) {
        return repo.findByEntityIdAndCompanyId(employeeId, companyId()).stream()
                .filter(d -> ENTITY_TYPE.equals(d.getEntityType()) && !Boolean.FALSE.equals(d.getIsActive()))
                .sorted(Comparator.comparing(Document::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toView).toList();
    }

    @Transactional
    public SelfServiceDto.DocumentView upload(UUID employeeId, MultipartFile file, Document.DocumentType type,
                                              String documentNumber, LocalDate issueDate, LocalDate expiryDate) {
        validate(file);
        if (issueDate != null && expiryDate != null && expiryDate.isBefore(issueDate))
            throw PlatformException.badRequest("Expiry date cannot be before issue date");
        String key;
        try {
            key = storage.store(file, companyId().toString(), ENTITY_TYPE, employeeId.toString());
        } catch (Exception e) {
            log.error("Document upload to storage failed: {}", e.getClass().getSimpleName());
            throw new PlatformException("Document storage is unavailable. Try again later.", HttpStatus.BAD_GATEWAY);
        }
        Document d = Document.builder()
                .entityId(employeeId).entityType(ENTITY_TYPE)
                .fileName(safeName(file.getOriginalFilename()))
                .filePath(key).fileSize(file.getSize()).contentType(file.getContentType())
                .documentType(type != null ? type : Document.DocumentType.OTHER)
                .documentNumber(documentNumber)
                .issueDate(issueDate).expiryDate(expiryDate)
                .expiryStatus(expiryStatus(expiryDate))
                .build();
        d.setCompanyId(companyId());
        return toView(repo.save(d));
    }

    public Download download(UUID employeeId, UUID documentId) {
        Document d = findOwn(employeeId, documentId);
        try {
            return new Download(d.getFileName(), d.getContentType(), storage.load(d.getFilePath()));
        } catch (Exception e) {
            log.error("Document download from storage failed: {}", e.getClass().getSimpleName());
            throw new PlatformException("Document storage is unavailable. Try again later.", HttpStatus.BAD_GATEWAY);
        }
    }

    /** Soft delete; the stored object is kept for audit and recovery. */
    @Transactional
    public void delete(UUID employeeId, UUID documentId) {
        Document d = findOwn(employeeId, documentId);
        d.setIsActive(false);
        repo.save(d);
    }

    public record Download(String fileName, String contentType, byte[] bytes) {}

    private Document findOwn(UUID employeeId, UUID documentId) {
        return repo.findById(documentId)
                .filter(d -> companyId().equals(d.getCompanyId())
                        && ENTITY_TYPE.equals(d.getEntityType())
                        && employeeId.equals(d.getEntityId())
                        && !Boolean.FALSE.equals(d.getIsActive()))
                .orElseThrow(() -> PlatformException.notFound("Document"));
    }

    static void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) throw PlatformException.badRequest("Choose a file to upload");
        if (file.getSize() > MAX_BYTES) throw PlatformException.badRequest("File is larger than 10 MB");
        String ct = file.getContentType();
        if (ct == null || !ALLOWED.containsKey(ct))
            throw PlatformException.badRequest("Only PDF, PNG and JPEG files are allowed");
        byte[] head = new byte[4];
        try (InputStream in = file.getInputStream()) {
            int n = in.readNBytes(head, 0, 4);
            if (n < 3 || !magicMatches(ct, head))
                throw PlatformException.badRequest("File content does not match its type");
        } catch (IOException e) {
            throw PlatformException.badRequest("Could not read the uploaded file");
        }
    }

    static boolean magicMatches(String ct, byte[] h) {
        return switch (ct) {
            case "application/pdf" -> h[0] == '%' && h[1] == 'P' && h[2] == 'D' && h[3] == 'F';
            case "image/png" -> (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
            case "image/jpeg" -> (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
            default -> false;
        };
    }

    static String safeName(String original) {
        String n = original == null ? "document" : original.replaceAll("^.*[\\\\/]", "");
        n = n.replaceAll("[^A-Za-z0-9._ -]", "_").trim();
        if (n.isEmpty()) n = "document";
        return n.length() > 150 ? n.substring(n.length() - 150) : n;
    }

    private static Document.ExpiryStatus expiryStatus(LocalDate expiry) {
        if (expiry == null) return Document.ExpiryStatus.VALID;
        LocalDate today = LocalDate.now();
        if (expiry.isBefore(today)) return Document.ExpiryStatus.EXPIRED;
        if (!expiry.isAfter(today.plusDays(30))) return Document.ExpiryStatus.EXPIRING_SOON;
        return Document.ExpiryStatus.VALID;
    }

    private SelfServiceDto.DocumentView toView(Document d) {
        return SelfServiceDto.DocumentView.builder()
                .id(d.getId()).fileName(d.getFileName()).fileSize(d.getFileSize()).contentType(d.getContentType())
                .documentType(d.getDocumentType() != null ? d.getDocumentType().name() : null)
                .documentNumber(d.getDocumentNumber()).issueDate(d.getIssueDate()).expiryDate(d.getExpiryDate())
                .expiryStatus(d.getExpiryStatus() != null ? d.getExpiryStatus().name() : null)
                .uploadedAt(d.getCreatedAt())
                .build();
    }

    private static UUID companyId() {
        return UUID.fromString(TenantContext.requireTenantId());
    }
}
