package com.platform.hr.orgdocument.dto;

import com.platform.hr.orgdocument.entity.OrgDocument.DocumentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

public class OrgDocumentDto {

    @Data
    public static class UploadRequest {
        @NotBlank private String title;
        private String description;
        @NotNull  private DocumentCategory category;
    }

    @Data @Builder
    public static class Response {
        private UUID id;
        private String title;
        private String description;
        private DocumentCategory category;
        private String fileName;
        private Long fileSize;
        private String contentType;
        private UUID uploadedBy;
        private LocalDateTime publishedAt;
        private String viewUrl;   // presigned URL for viewing/downloading
    }
}
