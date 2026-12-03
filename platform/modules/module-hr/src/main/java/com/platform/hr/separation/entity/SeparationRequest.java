package com.platform.hr.separation.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "separation_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SeparationRequest extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "separation_type", nullable = false)
    private SeparationType separationType;

    @Column(name = "resignation_date", nullable = false)
    private LocalDate resignationDate;

    @Column(name = "last_working_day")
    private LocalDate lastWorkingDay;

    @Column(name = "notice_period_days")
    private Integer noticePeriodDays;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SeparationStatus status = SeparationStatus.SUBMITTED;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "hr_remarks", columnDefinition = "TEXT")
    private String hrRemarks;

    // Exit Interview fields
    @Column(name = "exit_interview_done")
    private Boolean exitInterviewDone = false;

    @Column(name = "exit_interviewer_id")
    private UUID exitInterviewerId;

    @Column(name = "exit_interview_date")
    private LocalDate exitInterviewDate;

    @Column(name = "overall_experience_rating")
    private Integer overallExperienceRating;

    @Column(name = "would_recommend_company")
    private Boolean wouldRecommendCompany;

    @Column(name = "exit_feedback", columnDefinition = "TEXT")
    private String exitFeedback;

    // Full & Final Settlement
    @Column(name = "fnf_status")
    @Enumerated(EnumType.STRING)
    private FnFStatus fnfStatus = FnFStatus.PENDING;

    @Column(name = "fnf_processed_by")
    private UUID fnfProcessedBy;

    @Column(name = "fnf_processed_date")
    private LocalDate fnfProcessedDate;

    // Notice Period Buyout
    @Column(name = "notice_buyout_requested")
    private Boolean noticeBuyoutRequested = false;

    @Column(name = "notice_buyout_days")
    private Integer noticeBuyoutDays;

    @Column(name = "notice_buyout_amount")
    private Double noticeBuyoutAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "notice_buyout_status")
    private NoticeBuyoutStatus noticeBuyoutStatus;

    @Column(name = "notice_buyout_approved_by")
    private UUID noticeBuyoutApprovedBy;

    public enum SeparationType { RESIGNATION, TERMINATION, RETIREMENT, CONTRACT_END, ABSCONDING }
    public enum SeparationStatus { SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, WITHDRAWN, COMPLETED }
    public enum FnFStatus { PENDING, IN_PROGRESS, COMPLETED }
    public enum NoticeBuyoutStatus { REQUESTED, APPROVED, REJECTED }
}
