package com.platform.hr.orgdocument.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "org_documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrgDocument extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentCategory category;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "uploaded_by", nullable = false)
    private UUID uploadedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    public enum DocumentCategory {
        POLICY, HANDBOOK, SOP, CIRCULAR, TEMPLATE, OTHER
    }
}
