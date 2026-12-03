package com.platform.hr.orgdocument.repository;

import com.platform.hr.orgdocument.entity.OrgDocument;
import com.platform.hr.orgdocument.entity.OrgDocument.DocumentCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrgDocumentRepository extends JpaRepository<OrgDocument, UUID> {

    Page<OrgDocument> findByCompanyIdAndIsActiveTrue(UUID companyId, Pageable pageable);

    Page<OrgDocument> findByCompanyIdAndCategoryAndIsActiveTrue(UUID companyId, DocumentCategory category, Pageable pageable);
}
