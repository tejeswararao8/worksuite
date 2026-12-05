-- V17: My Workspace (Phase 2.5)
-- Additive and idempotent: safe on databases where Hibernate (ddl-auto=update) already created
-- some of these objects. No data is dropped or rewritten.

-- Holidays: optional branch applicability (NULL = all branches)
ALTER TABLE holidays ADD COLUMN IF NOT EXISTS branch_id UUID;
CREATE INDEX IF NOT EXISTS idx_holidays_company_date ON holidays (company_id, date);

-- Attendance corrections: decision audit
ALTER TABLE attendance_regularizations ADD COLUMN IF NOT EXISTS reviewed_at        TIMESTAMP(6);
ALTER TABLE attendance_regularizations ADD COLUMN IF NOT EXISTS previous_clock_in  TIME(6);
ALTER TABLE attendance_regularizations ADD COLUMN IF NOT EXISTS previous_clock_out TIME(6);
CREATE INDEX IF NOT EXISTS idx_att_reg_company_employee_date
    ON attendance_regularizations (company_id, employee_id, date);
CREATE INDEX IF NOT EXISTS idx_att_reg_company_status
    ON attendance_regularizations (company_id, status);

-- Leave balance adjustments: immutable audit of manual allocation changes
CREATE TABLE IF NOT EXISTS leave_balance_adjustments (
    id                  UUID PRIMARY KEY,
    company_id          UUID         NOT NULL,
    employee_id         UUID         NOT NULL,
    leave_type_id       UUID         NOT NULL,
    year                INTEGER      NOT NULL,
    delta_days          DOUBLE PRECISION NOT NULL,
    previous_total_days DOUBLE PRECISION NOT NULL,
    new_total_days      DOUBLE PRECISION NOT NULL,
    reason              VARCHAR(500) NOT NULL,
    adjusted_by         UUID,
    is_active           BOOLEAN      NOT NULL DEFAULT TRUE,
    version             BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMP(6) NOT NULL DEFAULT now(),
    created_by          VARCHAR(255),
    updated_at          TIMESTAMP(6),
    updated_by          VARCHAR(255)
);
CREATE INDEX IF NOT EXISTS idx_leave_bal_adj_employee
    ON leave_balance_adjustments (company_id, employee_id, created_at DESC);

-- Query paths used by My Workspace
CREATE INDEX IF NOT EXISTS idx_leave_requests_company_employee_status
    ON leave_requests (company_id, employee_id, status);
CREATE INDEX IF NOT EXISTS idx_leave_requests_company_status
    ON leave_requests (company_id, status);
CREATE INDEX IF NOT EXISTS idx_notifications_recipient
    ON notifications (company_id, recipient_id, is_read);
CREATE INDEX IF NOT EXISTS idx_documents_entity
    ON documents (company_id, entity_type, entity_id);
-- Employee <-> signed-in user linking by e-mail (EmployeeIdentityService)
CREATE INDEX IF NOT EXISTS idx_employees_company_lower_email
    ON employees (company_id, lower(email));
CREATE INDEX IF NOT EXISTS idx_employees_company_manager
    ON employees (company_id, manager_id);
