package com.platform.recruitment.job.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.audit.AuditLog;
import com.platform.audit.Auditable;
import com.platform.recruitment.job.dto.JobPostingDto;
import com.platform.recruitment.job.entity.JobPosting;
import com.platform.recruitment.job.entity.JobPosting.JobStatus;
import com.platform.recruitment.job.repository.JobPostingRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class JobPostingService {

    private final JobPostingRepository repository;

    @Auditable(entity = "JobPosting", action = AuditLog.AuditAction.CREATE)
    public JobPostingDto.Response create(JobPostingDto.CreateRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        JobPosting job = JobPosting.builder()
            .title(req.getTitle()).description(req.getDescription())
            .departmentId(req.getDepartmentId()).branchId(req.getBranchId())
            .designationId(req.getDesignationId()).hiringManagerId(req.getHiringManagerId())
            .openings(req.getOpenings()).employmentType(req.getEmploymentType())
            .status(JobStatus.DRAFT).closingDate(req.getClosingDate())
            .minExperienceYears(req.getMinExperienceYears()).maxExperienceYears(req.getMaxExperienceYears())
            .minSalary(req.getMinSalary()).maxSalary(req.getMaxSalary())
            .build();
        job.setCompanyId(companyId);
        return toResponse(repository.save(job));
    }

    @Transactional(readOnly = true)
    public PagedResponse<JobPostingDto.Response> list(Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return PagedResponse.of(repository.findByCompanyIdAndIsActiveTrue(companyId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public JobPostingDto.Response findById(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .map(this::toResponse)
            .orElseThrow(() -> PlatformException.notFound("JobPosting"));
    }

    @Auditable(entity = "JobPosting", action = AuditLog.AuditAction.UPDATE)
    public JobPostingDto.Response publish(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        JobPosting job = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("JobPosting"));
        job.setStatus(JobStatus.PUBLISHED);
        job.setPostedDate(LocalDate.now());
        return toResponse(repository.save(job));
    }

    @Auditable(entity = "JobPosting", action = AuditLog.AuditAction.UPDATE)
    public JobPostingDto.Response close(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        JobPosting job = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("JobPosting"));
        job.setStatus(JobStatus.CLOSED);
        return toResponse(repository.save(job));
    }

    @Auditable(entity = "JobPosting", action = AuditLog.AuditAction.DELETE)
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        JobPosting job = repository.findByIdAndCompanyIdAndIsActiveTrue(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("JobPosting"));
        job.setIsActive(false);
        repository.save(job);
    }

    private JobPostingDto.Response toResponse(JobPosting j) {
        JobPostingDto.Response r = new JobPostingDto.Response();
        r.setId(j.getId()); r.setTitle(j.getTitle()); r.setDescription(j.getDescription());
        r.setDepartmentId(j.getDepartmentId()); r.setBranchId(j.getBranchId());
        r.setDesignationId(j.getDesignationId()); r.setHiringManagerId(j.getHiringManagerId());
        r.setOpenings(j.getOpenings()); r.setEmploymentType(j.getEmploymentType());
        r.setStatus(j.getStatus()); r.setPostedDate(j.getPostedDate());
        r.setClosingDate(j.getClosingDate()); r.setMinExperienceYears(j.getMinExperienceYears());
        r.setMaxExperienceYears(j.getMaxExperienceYears()); r.setMinSalary(j.getMinSalary());
        r.setMaxSalary(j.getMaxSalary()); r.setCreatedAt(j.getCreatedAt());
        return r;
    }
}
