-- V6: New Modules — Recruitment, Performance, Projects, Helpdesk, Timesheet, Expense, Announcements, Reminders, Calendar

-- ─── RECRUITMENT ─────────────────────────────────────────────────────────────

CREATE TABLE job_postings (
    id                   CHAR(36)     NOT NULL PRIMARY KEY,
    company_id           CHAR(36)     NOT NULL,
    title                VARCHAR(255) NOT NULL,
    description          TEXT,
    department_id        CHAR(36),
    branch_id            CHAR(36),
    designation_id       CHAR(36),
    hiring_manager_id    CHAR(36),
    openings             INT          NOT NULL DEFAULT 1,
    employment_type      VARCHAR(50),
    status               VARCHAR(50)  NOT NULL DEFAULT 'DRAFT',
    posted_date          DATE,
    closing_date         DATE,
    min_experience_years INT,
    max_experience_years INT,
    min_salary           DOUBLE PRECISION,
    max_salary           DOUBLE PRECISION,
    is_active            BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by           VARCHAR(255),
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by           VARCHAR(255),
    updated_at           TIMESTAMP,
    version              BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE job_applications (
    id                 CHAR(36)     NOT NULL PRIMARY KEY,
    company_id         CHAR(36)     NOT NULL,
    job_posting_id     CHAR(36)     NOT NULL,
    candidate_name     VARCHAR(255) NOT NULL,
    candidate_email    VARCHAR(255) NOT NULL,
    candidate_phone    VARCHAR(50),
    resume_url         VARCHAR(500),
    cover_letter       TEXT,
    experience_years   INT,
    current_company    VARCHAR(255),
    current_ctc        DOUBLE PRECISION,
    expected_ctc       DOUBLE PRECISION,
    notice_period_days INT,
    stage              VARCHAR(50)  NOT NULL DEFAULT 'APPLIED',
    status             VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    applied_date       DATE         NOT NULL,
    source             VARCHAR(100),
    is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by         VARCHAR(255),
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by         VARCHAR(255),
    updated_at         TIMESTAMP,
    version            BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE interviews (
    id               CHAR(36)    NOT NULL PRIMARY KEY,
    company_id       CHAR(36)    NOT NULL,
    application_id   CHAR(36)    NOT NULL,
    interviewer_id   CHAR(36)    NOT NULL,
    scheduled_at     TIMESTAMP   NOT NULL,
    duration_minutes INT         NOT NULL DEFAULT 60,
    mode             VARCHAR(50) NOT NULL,
    meeting_link     VARCHAR(500),
    location         VARCHAR(255),
    round            VARCHAR(50) NOT NULL,
    status           VARCHAR(50) NOT NULL DEFAULT 'SCHEDULED',
    feedback         TEXT,
    rating           DOUBLE PRECISION,
    recommendation   VARCHAR(50),
    is_active        BOOLEAN     NOT NULL DEFAULT TRUE,
    created_by       VARCHAR(255),
    created_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by       VARCHAR(255),
    updated_at       TIMESTAMP,
    version          BIGINT      NOT NULL DEFAULT 0
);

CREATE INDEX idx_job_company    ON job_postings(company_id);
CREATE INDEX idx_job_status     ON job_postings(status);
CREATE INDEX idx_app_job        ON job_applications(job_posting_id);
CREATE INDEX idx_app_company    ON job_applications(company_id);
CREATE INDEX idx_app_stage      ON job_applications(stage);
CREATE INDEX idx_interview_app  ON interviews(application_id);

-- ─── PERFORMANCE ─────────────────────────────────────────────────────────────

CREATE TABLE performance_goals (
    id              CHAR(36)     NOT NULL PRIMARY KEY,
    company_id      CHAR(36)     NOT NULL,
    employee_id     CHAR(36)     NOT NULL,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    target_value    DOUBLE PRECISION,
    achieved_value  DOUBLE PRECISION,
    start_date      DATE         NOT NULL,
    due_date        DATE         NOT NULL,
    status          VARCHAR(50)  NOT NULL DEFAULT 'IN_PROGRESS',
    category        VARCHAR(50),
    cycle_year      INT          NOT NULL,
    cycle_quarter   INT,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      VARCHAR(255),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by      VARCHAR(255),
    updated_at      TIMESTAMP,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE appraisals (
    id                CHAR(36)    NOT NULL PRIMARY KEY,
    company_id        CHAR(36)    NOT NULL,
    employee_id       CHAR(36)    NOT NULL,
    reviewer_id       CHAR(36)    NOT NULL,
    cycle_name        VARCHAR(255) NOT NULL,
    cycle_year        INT         NOT NULL,
    cycle_type        VARCHAR(50) NOT NULL,
    review_start_date DATE        NOT NULL,
    review_end_date   DATE        NOT NULL,
    self_rating       DOUBLE PRECISION,
    manager_rating    DOUBLE PRECISION,
    final_rating      DOUBLE PRECISION,
    self_comments     TEXT,
    manager_comments  TEXT,
    status            VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    increment_percent DOUBLE PRECISION,
    is_active         BOOLEAN     NOT NULL DEFAULT TRUE,
    created_by        VARCHAR(255),
    created_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by        VARCHAR(255),
    updated_at        TIMESTAMP,
    version           BIGINT      NOT NULL DEFAULT 0
);

CREATE INDEX idx_goal_employee   ON performance_goals(employee_id, company_id);
CREATE INDEX idx_appraisal_emp   ON appraisals(employee_id, company_id);
CREATE INDEX idx_appraisal_cycle ON appraisals(cycle_year, cycle_type);

-- ─── PROJECTS ────────────────────────────────────────────────────────────────

CREATE TABLE projects (
    id          CHAR(36)     NOT NULL PRIMARY KEY,
    company_id  CHAR(36)     NOT NULL,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    owner_id    CHAR(36)     NOT NULL,
    start_date  DATE,
    end_date    DATE,
    status      VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    priority    VARCHAR(50)  NOT NULL DEFAULT 'MEDIUM',
    color       VARCHAR(20),
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by  VARCHAR(255),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by  VARCHAR(255),
    updated_at  TIMESTAMP,
    version     BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE project_tasks (
    id               CHAR(36)     NOT NULL PRIMARY KEY,
    company_id       CHAR(36)     NOT NULL,
    project_id       CHAR(36)     NOT NULL,
    parent_task_id   CHAR(36),
    title            VARCHAR(255) NOT NULL,
    description      TEXT,
    assignee_id      CHAR(36),
    reporter_id      CHAR(36)     NOT NULL,
    status           VARCHAR(50)  NOT NULL DEFAULT 'TODO',
    priority         VARCHAR(50)  NOT NULL DEFAULT 'MEDIUM',
    type             VARCHAR(50)  NOT NULL DEFAULT 'TASK',
    due_date         DATE,
    estimated_hours  DOUBLE PRECISION,
    logged_hours     DOUBLE PRECISION DEFAULT 0,
    story_points     INT,
    sprint_id        CHAR(36),
    is_active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by       VARCHAR(255),
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by       VARCHAR(255),
    updated_at       TIMESTAMP,
    version          BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_project_company ON projects(company_id);
CREATE INDEX idx_task_project    ON project_tasks(project_id);
CREATE INDEX idx_task_assignee   ON project_tasks(assignee_id);
CREATE INDEX idx_task_status     ON project_tasks(status);

-- ─── HELPDESK ────────────────────────────────────────────────────────────────

CREATE TABLE helpdesk_tickets (
    id               CHAR(36)     NOT NULL PRIMARY KEY,
    company_id       CHAR(36)     NOT NULL,
    ticket_number    VARCHAR(20)  NOT NULL,
    subject          VARCHAR(255) NOT NULL,
    description      TEXT,
    raised_by        CHAR(36)     NOT NULL,
    assigned_to      CHAR(36),
    category         VARCHAR(50)  NOT NULL,
    priority         VARCHAR(50)  NOT NULL DEFAULT 'MEDIUM',
    status           VARCHAR(50)  NOT NULL DEFAULT 'OPEN',
    due_at           TIMESTAMP,
    resolved_at      TIMESTAMP,
    closed_at        TIMESTAMP,
    resolution_notes TEXT,
    is_active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by       VARCHAR(255),
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by       VARCHAR(255),
    updated_at       TIMESTAMP,
    version          BIGINT       NOT NULL DEFAULT 0,
    UNIQUE (ticket_number, company_id)
);

CREATE TABLE ticket_comments (
    id          CHAR(36)  NOT NULL PRIMARY KEY,
    company_id  CHAR(36)  NOT NULL,
    ticket_id   CHAR(36)  NOT NULL,
    author_id   CHAR(36)  NOT NULL,
    content     TEXT      NOT NULL,
    is_internal BOOLEAN   NOT NULL DEFAULT FALSE,
    is_active   BOOLEAN   NOT NULL DEFAULT TRUE,
    created_by  VARCHAR(255),
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by  VARCHAR(255),
    updated_at  TIMESTAMP,
    version     BIGINT    NOT NULL DEFAULT 0
);

CREATE INDEX idx_ticket_company  ON helpdesk_tickets(company_id);
CREATE INDEX idx_ticket_status   ON helpdesk_tickets(status);
CREATE INDEX idx_ticket_raised   ON helpdesk_tickets(raised_by);
CREATE INDEX idx_comment_ticket  ON ticket_comments(ticket_id);

-- ─── TIMESHEET ───────────────────────────────────────────────────────────────

CREATE TABLE timesheet_logs (
    id          CHAR(36)         NOT NULL PRIMARY KEY,
    company_id  CHAR(36)         NOT NULL,
    employee_id CHAR(36)         NOT NULL,
    project_id  CHAR(36),
    task_id     CHAR(36),
    log_date    DATE             NOT NULL,
    hours_logged DOUBLE PRECISION NOT NULL,
    description TEXT,
    work_type   VARCHAR(50)      NOT NULL DEFAULT 'REGULAR',
    status      VARCHAR(50)      NOT NULL DEFAULT 'DRAFT',
    is_active   BOOLEAN          NOT NULL DEFAULT TRUE,
    created_by  VARCHAR(255),
    created_at  TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by  VARCHAR(255),
    updated_at  TIMESTAMP,
    version     BIGINT           NOT NULL DEFAULT 0
);

CREATE TABLE timesheet_approvals (
    id              CHAR(36)         NOT NULL PRIMARY KEY,
    company_id      CHAR(36)         NOT NULL,
    employee_id     CHAR(36)         NOT NULL,
    week_start_date DATE             NOT NULL,
    week_end_date   DATE             NOT NULL,
    total_hours     DOUBLE PRECISION NOT NULL DEFAULT 0,
    status          VARCHAR(50)      NOT NULL DEFAULT 'PENDING',
    approved_by     CHAR(36),
    approved_at     DATE,
    remarks         VARCHAR(500),
    is_active       BOOLEAN          NOT NULL DEFAULT TRUE,
    created_by      VARCHAR(255),
    created_at      TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by      VARCHAR(255),
    updated_at      TIMESTAMP,
    version         BIGINT           NOT NULL DEFAULT 0
);

CREATE INDEX idx_tslog_employee  ON timesheet_logs(employee_id, company_id);
CREATE INDEX idx_tslog_date      ON timesheet_logs(log_date);
CREATE INDEX idx_tsapproval_emp  ON timesheet_approvals(employee_id, company_id);
CREATE INDEX idx_tsapproval_week ON timesheet_approvals(week_start_date);

-- ─── EXPENSE ─────────────────────────────────────────────────────────────────

CREATE TABLE expense_categories (
    id                  CHAR(36)     NOT NULL PRIMARY KEY,
    company_id          CHAR(36)     NOT NULL,
    name                VARCHAR(255) NOT NULL,
    description         VARCHAR(500),
    max_amount_per_claim DOUBLE PRECISION,
    requires_receipt    BOOLEAN      NOT NULL DEFAULT TRUE,
    is_active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by          VARCHAR(255),
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          VARCHAR(255),
    updated_at          TIMESTAMP,
    version             BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE expenses (
    id                 CHAR(36)         NOT NULL PRIMARY KEY,
    company_id         CHAR(36)         NOT NULL,
    employee_id        CHAR(36)         NOT NULL,
    category_id        CHAR(36)         NOT NULL,
    category_name      VARCHAR(255),
    title              VARCHAR(255)     NOT NULL,
    description        TEXT,
    amount             DOUBLE PRECISION NOT NULL,
    currency           VARCHAR(10)      NOT NULL DEFAULT 'AED',
    expense_date       DATE             NOT NULL,
    receipt_url        VARCHAR(500),
    status             VARCHAR(50)      NOT NULL DEFAULT 'PENDING',
    approved_by        CHAR(36),
    approved_at        DATE,
    rejection_remarks  TEXT,
    reimbursed_at      DATE,
    is_active          BOOLEAN          NOT NULL DEFAULT TRUE,
    created_by         VARCHAR(255),
    created_at         TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by         VARCHAR(255),
    updated_at         TIMESTAMP,
    version            BIGINT           NOT NULL DEFAULT 0
);

CREATE INDEX idx_expense_employee ON expenses(employee_id, company_id);
CREATE INDEX idx_expense_status   ON expenses(status);
CREATE INDEX idx_expcat_company   ON expense_categories(company_id);

-- ─── ANNOUNCEMENTS ───────────────────────────────────────────────────────────

CREATE TABLE announcements (
    id            CHAR(36)     NOT NULL PRIMARY KEY,
    company_id    CHAR(36)     NOT NULL,
    title         VARCHAR(255) NOT NULL,
    content       TEXT         NOT NULL,
    author_id     CHAR(36)     NOT NULL,
    audience      VARCHAR(50)  NOT NULL DEFAULT 'ALL',
    department_id CHAR(36),
    branch_id     CHAR(36),
    publish_date  DATE         NOT NULL,
    expiry_date   DATE,
    is_pinned     BOOLEAN      NOT NULL DEFAULT FALSE,
    priority      VARCHAR(50)  NOT NULL DEFAULT 'NORMAL',
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by    VARCHAR(255),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by    VARCHAR(255),
    updated_at    TIMESTAMP,
    version       BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_announce_company ON announcements(company_id);
CREATE INDEX idx_announce_expiry  ON announcements(expiry_date);
CREATE INDEX idx_announce_pinned  ON announcements(is_pinned);

-- ─── REMINDERS ───────────────────────────────────────────────────────────────

CREATE TABLE reminders (
    id             CHAR(36)    NOT NULL PRIMARY KEY,
    company_id     CHAR(36)    NOT NULL,
    owner_id       CHAR(36)    NOT NULL,
    title          VARCHAR(255) NOT NULL,
    description    TEXT,
    remind_at      TIMESTAMP   NOT NULL,
    repeat_type    VARCHAR(50) NOT NULL DEFAULT 'NONE',
    reference_type VARCHAR(50),
    reference_id   CHAR(36),
    is_sent        BOOLEAN     NOT NULL DEFAULT FALSE,
    is_active      BOOLEAN     NOT NULL DEFAULT TRUE,
    created_by     VARCHAR(255),
    created_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by     VARCHAR(255),
    updated_at     TIMESTAMP,
    version        BIGINT      NOT NULL DEFAULT 0
);

CREATE INDEX idx_reminder_owner    ON reminders(owner_id, company_id);
CREATE INDEX idx_reminder_due      ON reminders(remind_at, is_sent);

-- ─── CALENDAR ────────────────────────────────────────────────────────────────

CREATE TABLE calendar_events (
    id            CHAR(36)    NOT NULL PRIMARY KEY,
    company_id    CHAR(36)    NOT NULL,
    title         VARCHAR(255) NOT NULL,
    description   TEXT,
    event_date    DATE        NOT NULL,
    end_date      DATE,
    start_time    TIME,
    end_time      TIME,
    event_type    VARCHAR(50) NOT NULL,
    is_all_day    BOOLEAN     NOT NULL DEFAULT TRUE,
    is_public     BOOLEAN     NOT NULL DEFAULT TRUE,
    owner_id      CHAR(36),
    department_id CHAR(36),
    color         VARCHAR(20),
    is_active     BOOLEAN     NOT NULL DEFAULT TRUE,
    created_by    VARCHAR(255),
    created_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by    VARCHAR(255),
    updated_at    TIMESTAMP,
    version       BIGINT      NOT NULL DEFAULT 0
);

CREATE INDEX idx_cal_company   ON calendar_events(company_id);
CREATE INDEX idx_cal_date      ON calendar_events(event_date);
CREATE INDEX idx_cal_type      ON calendar_events(event_type);
