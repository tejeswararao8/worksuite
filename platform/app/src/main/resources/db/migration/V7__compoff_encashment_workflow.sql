-- V7: Comp-off, Leave Encashment, Workflow Engine

-- ─── COMP-OFF ────────────────────────────────────────────────────────────────
CREATE TABLE comp_off_requests (
    id              CHAR(36)     NOT NULL PRIMARY KEY,
    company_id      CHAR(36)     NOT NULL,
    employee_id     CHAR(36)     NOT NULL,
    work_date       DATE         NOT NULL,
    hours_worked    DOUBLE PRECISION NOT NULL,
    days_credited   DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    reason          TEXT,
    status          VARCHAR(50)  NOT NULL DEFAULT 'PENDING',
    approved_by     CHAR(36),
    approved_at     TIMESTAMP,
    expiry_date     DATE,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      VARCHAR(255),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by      VARCHAR(255),
    updated_at      TIMESTAMP,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_compoff_employee ON comp_off_requests(employee_id, company_id);
CREATE INDEX idx_compoff_status   ON comp_off_requests(status);

-- ─── LEAVE ENCASHMENT ────────────────────────────────────────────────────────
CREATE TABLE leave_encashments (
    id              CHAR(36)         NOT NULL PRIMARY KEY,
    company_id      CHAR(36)         NOT NULL,
    employee_id     CHAR(36)         NOT NULL,
    leave_type_id   CHAR(36)         NOT NULL,
    leave_type_name VARCHAR(255),
    year            INT              NOT NULL,
    days_encashed   DOUBLE PRECISION NOT NULL,
    amount_per_day  DOUBLE PRECISION NOT NULL,
    total_amount    DOUBLE PRECISION NOT NULL,
    currency        VARCHAR(10)      NOT NULL DEFAULT 'AED',
    status          VARCHAR(50)      NOT NULL DEFAULT 'PENDING',
    approved_by     CHAR(36),
    approved_at     TIMESTAMP,
    processed_at    TIMESTAMP,
    remarks         TEXT,
    is_active       BOOLEAN          NOT NULL DEFAULT TRUE,
    created_by      VARCHAR(255),
    created_at      TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by      VARCHAR(255),
    updated_at      TIMESTAMP,
    version         BIGINT           NOT NULL DEFAULT 0
);

CREATE INDEX idx_encashment_employee ON leave_encashments(employee_id, company_id);
CREATE INDEX idx_encashment_status   ON leave_encashments(status);

-- ─── WORKFLOW ENGINE ─────────────────────────────────────────────────────────
CREATE TABLE workflow_definitions (
    id              CHAR(36)     NOT NULL PRIMARY KEY,
    company_id      CHAR(36)     NOT NULL,
    name            VARCHAR(255) NOT NULL,
    module          VARCHAR(100) NOT NULL,
    entity_type     VARCHAR(100) NOT NULL,
    description     TEXT,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      VARCHAR(255),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by      VARCHAR(255),
    updated_at      TIMESTAMP,
    version         BIGINT       NOT NULL DEFAULT 0,
    UNIQUE (company_id, entity_type)
);

CREATE TABLE workflow_steps (
    id                  CHAR(36)     NOT NULL PRIMARY KEY,
    company_id          CHAR(36)     NOT NULL,
    definition_id       CHAR(36)     NOT NULL,
    step_order          INT          NOT NULL,
    step_name           VARCHAR(255) NOT NULL,
    approver_type       VARCHAR(50)  NOT NULL,
    approver_id         CHAR(36),
    approver_role       VARCHAR(100),
    is_mandatory        BOOLEAN      NOT NULL DEFAULT TRUE,
    timeout_hours       INT,
    escalate_to_id      CHAR(36),
    is_active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by          VARCHAR(255),
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          VARCHAR(255),
    updated_at          TIMESTAMP,
    version             BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE workflow_instances (
    id              CHAR(36)     NOT NULL PRIMARY KEY,
    company_id      CHAR(36)     NOT NULL,
    definition_id   CHAR(36)     NOT NULL,
    entity_type     VARCHAR(100) NOT NULL,
    entity_id       CHAR(36)     NOT NULL,
    initiated_by    CHAR(36)     NOT NULL,
    current_step    INT          NOT NULL DEFAULT 1,
    total_steps     INT          NOT NULL,
    status          VARCHAR(50)  NOT NULL DEFAULT 'IN_PROGRESS',
    completed_at    TIMESTAMP,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      VARCHAR(255),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by      VARCHAR(255),
    updated_at      TIMESTAMP,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE workflow_approvals (
    id              CHAR(36)     NOT NULL PRIMARY KEY,
    company_id      CHAR(36)     NOT NULL,
    instance_id     CHAR(36)     NOT NULL,
    step_id         CHAR(36)     NOT NULL,
    step_order      INT          NOT NULL,
    approver_id     CHAR(36)     NOT NULL,
    status          VARCHAR(50)  NOT NULL DEFAULT 'PENDING',
    action_at       TIMESTAMP,
    remarks         TEXT,
    delegated_to    CHAR(36),
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      VARCHAR(255),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by      VARCHAR(255),
    updated_at      TIMESTAMP,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_wf_def_company    ON workflow_definitions(company_id, entity_type);
CREATE INDEX idx_wf_step_def       ON workflow_steps(definition_id);
CREATE INDEX idx_wf_inst_entity    ON workflow_instances(entity_id, entity_type);
CREATE INDEX idx_wf_inst_company   ON workflow_instances(company_id, status);
CREATE INDEX idx_wf_approval_inst  ON workflow_approvals(instance_id);
CREATE INDEX idx_wf_approval_appr  ON workflow_approvals(approver_id, status);
