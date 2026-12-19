package com.platform.timesheet.approval.service;

import com.platform.api.PlatformException;
import com.platform.api.PagedResponse;
import com.platform.notification.Notification;
import com.platform.notification.NotificationRequest;
import com.platform.notification.NotificationService;
import com.platform.timesheet.approval.dto.TimesheetApprovalDto;
import com.platform.timesheet.approval.entity.TimesheetApproval;
import com.platform.timesheet.approval.entity.TimesheetApproval.ApprovalStatus;
import com.platform.timesheet.approval.repository.TimesheetApprovalRepository;
import com.platform.timesheet.log.repository.TimesheetLogRepository;
import com.platform.security.EmployeeIdentityService;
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
public class TimesheetApprovalService {

    private final TimesheetApprovalRepository repository;
    private final TimesheetLogRepository logRepository;
    private final NotificationService notificationService;
    private final EmployeeIdentityService identityService;

    /**
     * Submit a weekly timesheet for approval.
     * employeeId is resolved from the authenticated JWT by the controller — never from the request body.
     */
    public TimesheetApprovalDto.Response submit(UUID employeeId, TimesheetApprovalDto.SubmitRequest req) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (repository.findByEmployeeIdAndCompanyIdAndWeekStartDate(employeeId, companyId, req.getWeekStartDate()).isPresent())
            throw PlatformException.conflict("Timesheet already submitted for this week");
        Double totalHours = logRepository.sumHoursByEmployeeAndDateRange(
                employeeId, companyId, req.getWeekStartDate(), req.getWeekEndDate());
        TimesheetApproval approval = TimesheetApproval.builder()
            .employeeId(employeeId)
            .weekStartDate(req.getWeekStartDate())
            .weekEndDate(req.getWeekEndDate())
            .totalHours(totalHours != null ? totalHours : 0)
            .status(ApprovalStatus.PENDING).build();
        approval.setCompanyId(companyId);
        return toResponse(repository.save(approval));
    }

    @Transactional(readOnly = true)
    public PagedResponse<TimesheetApprovalDto.Response> pendingApprovals(UUID approverEmployeeId, Pageable pageable) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (identityService.isHrAdmin() || identityService.isHrManager()) {
            return PagedResponse.of(repository
                    .findByCompanyIdAndStatusAndIsActiveTrue(companyId, ApprovalStatus.PENDING, pageable)
                    .map(this::toResponse));
        }
        return PagedResponse.of(repository
                .findPendingForManager(companyId, approverEmployeeId, pageable)
                .map(this::toResponse));
    }

    /**
     * Approve or reject a timesheet.
     * reviewerEmployeeId is the employee UUID of the approver (resolved from JWT by the controller),
     * NOT the Keycloak subject UUID. This ensures approved_by references the employees table.
     */
    public TimesheetApprovalDto.Response review(UUID id, TimesheetApprovalDto.ReviewRequest req,
                                                UUID reviewerEmployeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        TimesheetApproval approval = repository.findByIdAndCompanyId(id, companyId)
            .orElseThrow(() -> PlatformException.notFound("TimesheetApproval"));
        approval.setStatus(req.getStatus());
        approval.setRemarks(req.getRemarks());
        if (req.getStatus() == ApprovalStatus.APPROVED) {
            approval.setApprovedBy(reviewerEmployeeId);
            approval.setApprovedAt(LocalDate.now());
        }
        notificationService.send(NotificationRequest.builder()
            .companyId(companyId)
            .recipientId(approval.getEmployeeId())
            .title("Timesheet " + req.getStatus())
            .message("Your timesheet for week " + approval.getWeekStartDate()
                    + " has been " + req.getStatus().name().toLowerCase())
            .type(Notification.NotificationType.GENERAL)
            .referenceId(id.toString()).referenceType("TIMESHEET").build());
        return toResponse(repository.save(approval));
    }

    private TimesheetApprovalDto.Response toResponse(TimesheetApproval a) {
        TimesheetApprovalDto.Response r = new TimesheetApprovalDto.Response();
        r.setId(a.getId()); r.setEmployeeId(a.getEmployeeId());
        r.setWeekStartDate(a.getWeekStartDate()); r.setWeekEndDate(a.getWeekEndDate());
        r.setTotalHours(a.getTotalHours()); r.setStatus(a.getStatus());
        r.setApprovedBy(a.getApprovedBy()); r.setApprovedAt(a.getApprovedAt());
        r.setRemarks(a.getRemarks()); r.setCreatedAt(a.getCreatedAt());
        return r;
    }
}
