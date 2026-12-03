package com.platform.timesheet.log.entity;

import com.platform.tenancy.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "timesheet_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TimesheetLog extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "task_id")
    private UUID taskId;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "hours_logged", nullable = false)
    private Double hoursLogged;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_type", nullable = false)
    private WorkType workType = WorkType.REGULAR;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LogStatus status = LogStatus.DRAFT;

    public enum WorkType { REGULAR, OVERTIME, BILLABLE, NON_BILLABLE }
    public enum LogStatus { DRAFT, SUBMITTED, APPROVED, REJECTED }
}
