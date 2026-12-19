-- V19: Complete RBAC — all module permissions + role definitions + role-permission assignments
-- Idempotent: INSERT ... ON CONFLICT DO NOTHING

-- ─── HR Module Permissions ────────────────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('11000000-0000-0000-0000-000000000001', 'EMPLOYEE_READ',        'View employees',              'HR'),
('11000000-0000-0000-0000-000000000002', 'EMPLOYEE_WRITE',       'Create/update employees',     'HR'),
('11000000-0000-0000-0000-000000000003', 'DEPARTMENT_READ',      'View departments',            'HR'),
('11000000-0000-0000-0000-000000000004', 'DEPARTMENT_WRITE',     'Manage departments',          'HR'),
('11000000-0000-0000-0000-000000000005', 'BRANCH_READ',          'View branches',               'HR'),
('11000000-0000-0000-0000-000000000006', 'BRANCH_WRITE',         'Manage branches',             'HR'),
('11000000-0000-0000-0000-000000000007', 'DESIGNATION_READ',     'View designations',           'HR'),
('11000000-0000-0000-0000-000000000008', 'DESIGNATION_WRITE',    'Manage designations',         'HR'),
('11000000-0000-0000-0000-000000000009', 'TEAM_READ',            'View teams',                  'HR'),
('11000000-0000-0000-0000-000000000010', 'TEAM_WRITE',           'Manage teams',                'HR'),
('11000000-0000-0000-0000-000000000011', 'PROBATION_READ',       'View probations',             'HR'),
('11000000-0000-0000-0000-000000000012', 'PROBATION_WRITE',      'Manage probations',           'HR'),
('11000000-0000-0000-0000-000000000013', 'TRANSFER_READ',        'View transfers',              'HR'),
('11000000-0000-0000-0000-000000000014', 'TRANSFER_WRITE',       'Manage transfers',            'HR'),
('11000000-0000-0000-0000-000000000015', 'PROMOTION_READ',       'View promotions',             'HR'),
('11000000-0000-0000-0000-000000000016', 'PROMOTION_WRITE',      'Manage promotions',           'HR'),
('11000000-0000-0000-0000-000000000017', 'ASSET_READ',           'View assets',                 'HR'),
('11000000-0000-0000-0000-000000000018', 'ASSET_WRITE',          'Manage assets',               'HR'),
('11000000-0000-0000-0000-000000000019', 'SKILL_READ',           'View skills',                 'HR'),
('11000000-0000-0000-0000-000000000020', 'SKILL_WRITE',          'Manage skills',               'HR'),
('11000000-0000-0000-0000-000000000021', 'ONBOARDING_READ',      'View onboarding',             'HR'),
('11000000-0000-0000-0000-000000000022', 'ONBOARDING_WRITE',     'Manage onboarding',           'HR'),
('11000000-0000-0000-0000-000000000023', 'OFFBOARDING_READ',     'View offboarding',            'HR'),
('11000000-0000-0000-0000-000000000024', 'OFFBOARDING_WRITE',    'Manage offboarding',          'HR'),
('11000000-0000-0000-0000-000000000025', 'HR_REPORT_EXPORT',     'Export HR reports',           'HR'),
('11000000-0000-0000-0000-000000000026', 'SEPARATION_READ',      'View separations',            'HR'),
('11000000-0000-0000-0000-000000000027', 'SEPARATION_WRITE',     'Manage separations',          'HR'),
('11000000-0000-0000-0000-000000000028', 'ORGCHART_READ',        'View org chart',              'HR'),
('11000000-0000-0000-0000-000000000029', 'POSITION_READ',        'View positions',              'HR'),
('11000000-0000-0000-0000-000000000030', 'POSITION_WRITE',       'Manage positions',            'HR')
ON CONFLICT (name) DO NOTHING;

-- ─── Leave Module Permissions ─────────────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('12000000-0000-0000-0000-000000000001', 'LEAVE_READ',           'View leave requests',         'LEAVE'),
('12000000-0000-0000-0000-000000000002', 'LEAVE_WRITE',          'Apply for leave',             'LEAVE'),
('12000000-0000-0000-0000-000000000003', 'LEAVE_APPROVE',        'Approve/reject leave',        'LEAVE'),
('12000000-0000-0000-0000-000000000004', 'LEAVE_TYPE_WRITE',     'Manage leave types',          'LEAVE'),
('12000000-0000-0000-0000-000000000005', 'LEAVE_POLICY_WRITE',   'Manage leave policies',       'LEAVE'),
('12000000-0000-0000-0000-000000000006', 'HOLIDAY_WRITE',        'Manage holidays',             'LEAVE'),
('12000000-0000-0000-0000-000000000007', 'LEAVE_BALANCE_ADJUST', 'Adjust leave balances',       'LEAVE'),
('12000000-0000-0000-0000-000000000008', 'COMPOFF_APPROVE',      'Approve comp-off requests',   'LEAVE'),
('12000000-0000-0000-0000-000000000009', 'ENCASHMENT_APPROVE',   'Approve leave encashment',    'LEAVE')
ON CONFLICT (name) DO NOTHING;

-- ─── Attendance Module Permissions ───────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('13000000-0000-0000-0000-000000000001', 'ATTENDANCE_READ',      'View attendance records',     'ATTENDANCE'),
('13000000-0000-0000-0000-000000000002', 'ATTENDANCE_WRITE',     'Mark/correct attendance',     'ATTENDANCE'),
('13000000-0000-0000-0000-000000000003', 'ATTENDANCE_APPROVE',   'Approve attendance corrections','ATTENDANCE'),
('13000000-0000-0000-0000-000000000004', 'SHIFT_WRITE',          'Manage shifts',               'ATTENDANCE'),
('13000000-0000-0000-0000-000000000005', 'ROSTER_WRITE',         'Manage rosters',              'ATTENDANCE'),
('13000000-0000-0000-0000-000000000006', 'OVERTIME_APPROVE',     'Approve overtime',            'ATTENDANCE'),
('13000000-0000-0000-0000-000000000007', 'ATTENDANCE_POLICY_WRITE','Manage attendance policies','ATTENDANCE')
ON CONFLICT (name) DO NOTHING;

-- ─── Timesheet Module Permissions ────────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('14000000-0000-0000-0000-000000000001', 'TIMESHEET_READ',       'View timesheets',             'TIMESHEET'),
('14000000-0000-0000-0000-000000000002', 'TIMESHEET_WRITE',      'Log timesheet hours',         'TIMESHEET'),
('14000000-0000-0000-0000-000000000003', 'TIMESHEET_APPROVE',    'Approve timesheets',          'TIMESHEET')
ON CONFLICT (name) DO NOTHING;

-- ─── Finance Module Permissions ───────────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('15000000-0000-0000-0000-000000000001', 'PAYROLL_READ',         'View payroll',                'FINANCE'),
('15000000-0000-0000-0000-000000000002', 'PAYROLL_WRITE',        'Process payroll',             'FINANCE'),
('15000000-0000-0000-0000-000000000003', 'PAYSLIP_READ',         'View payslips',               'FINANCE'),
('15000000-0000-0000-0000-000000000004', 'EXPENSE_READ',         'View expenses',               'FINANCE'),
('15000000-0000-0000-0000-000000000005', 'EXPENSE_WRITE',        'Submit expenses',             'FINANCE'),
('15000000-0000-0000-0000-000000000006', 'EXPENSE_APPROVE',      'Approve expenses',            'FINANCE'),
('15000000-0000-0000-0000-000000000007', 'FINANCE_REPORT_EXPORT','Export finance reports',      'FINANCE')
ON CONFLICT (name) DO NOTHING;

-- ─── Recruitment Module Permissions ──────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('16000000-0000-0000-0000-000000000001', 'RECRUITMENT_READ',     'View job postings',           'RECRUITMENT'),
('16000000-0000-0000-0000-000000000002', 'RECRUITMENT_WRITE',    'Manage job postings',         'RECRUITMENT'),
('16000000-0000-0000-0000-000000000003', 'APPLICATION_READ',     'View applications',           'RECRUITMENT'),
('16000000-0000-0000-0000-000000000004', 'APPLICATION_WRITE',    'Manage applications',         'RECRUITMENT'),
('16000000-0000-0000-0000-000000000005', 'INTERVIEW_WRITE',      'Schedule interviews',         'RECRUITMENT')
ON CONFLICT (name) DO NOTHING;

-- ─── Performance Module Permissions ──────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('17000000-0000-0000-0000-000000000001', 'GOAL_READ',            'View goals',                  'PERFORMANCE'),
('17000000-0000-0000-0000-000000000002', 'GOAL_WRITE',           'Manage goals',                'PERFORMANCE'),
('17000000-0000-0000-0000-000000000003', 'APPRAISAL_READ',       'View appraisals',             'PERFORMANCE'),
('17000000-0000-0000-0000-000000000004', 'APPRAISAL_WRITE',      'Manage appraisals',           'PERFORMANCE'),
('17000000-0000-0000-0000-000000000005', 'FEEDBACK_READ',        'View feedback',               'PERFORMANCE'),
('17000000-0000-0000-0000-000000000006', 'FEEDBACK_WRITE',       'Submit feedback',             'PERFORMANCE'),
('17000000-0000-0000-0000-000000000007', 'OKR_READ',             'View OKRs',                   'PERFORMANCE'),
('17000000-0000-0000-0000-000000000008', 'OKR_WRITE',            'Manage OKRs',                 'PERFORMANCE')
ON CONFLICT (name) DO NOTHING;

-- ─── Projects Module Permissions ─────────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('18000000-0000-0000-0000-000000000001', 'PROJECT_READ',         'View projects',               'PROJECTS'),
('18000000-0000-0000-0000-000000000002', 'PROJECT_WRITE',        'Manage projects',             'PROJECTS'),
('18000000-0000-0000-0000-000000000003', 'TASK_READ',            'View tasks',                  'PROJECTS'),
('18000000-0000-0000-0000-000000000004', 'TASK_WRITE',           'Manage tasks',                'PROJECTS')
ON CONFLICT (name) DO NOTHING;

-- ─── Communication Module Permissions ────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('19000000-0000-0000-0000-000000000001', 'ANNOUNCEMENT_READ',    'View announcements',          'COMMUNICATION'),
('19000000-0000-0000-0000-000000000002', 'ANNOUNCEMENT_WRITE',   'Create announcements',        'COMMUNICATION'),
('19000000-0000-0000-0000-000000000003', 'CHAT_ACCESS',          'Access chat',                 'COMMUNICATION'),
('19000000-0000-0000-0000-000000000004', 'CALENDAR_READ',        'View calendar',               'COMMUNICATION'),
('19000000-0000-0000-0000-000000000005', 'CALENDAR_WRITE',       'Manage calendar events',      'COMMUNICATION')
ON CONFLICT (name) DO NOTHING;

-- ─── Helpdesk Module Permissions ─────────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('20000000-0000-0000-0000-000000000001', 'HELPDESK_READ',        'View helpdesk tickets',       'HELPDESK'),
('20000000-0000-0000-0000-000000000002', 'HELPDESK_WRITE',       'Create helpdesk tickets',     'HELPDESK'),
('20000000-0000-0000-0000-000000000003', 'HELPDESK_MANAGE',      'Assign/resolve tickets',      'HELPDESK')
ON CONFLICT (name) DO NOTHING;

-- ─── Admin Module Permissions ─────────────────────────────────────────────────
INSERT INTO permissions (id, name, description, module) VALUES
('21000000-0000-0000-0000-000000000001', 'COMPANY_READ',         'View company settings',       'ADMIN'),
('21000000-0000-0000-0000-000000000002', 'COMPANY_WRITE',        'Manage company settings',     'ADMIN'),
('21000000-0000-0000-0000-000000000003', 'WORKFLOW_CONFIGURE',   'Configure workflows',         'ADMIN')
ON CONFLICT (name) DO NOTHING;

-- ─── Tenant 1 Roles ───────────────────────────────────────────────────────────
-- HR_ADMIN role for tenant 1
INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('22000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000001',
        'HR_ADMIN', 'HR Administrator — full HR access', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

-- HR_MANAGER role for tenant 1
INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('22000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000001',
        'HR_MANAGER', 'HR Manager — HR read + approvals', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

-- MANAGER role for tenant 1
INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('22000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000001',
        'MANAGER', 'Line Manager — team oversight + approvals', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

-- FINANCE_ADMIN role for tenant 1
INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('22000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000001',
        'FINANCE_ADMIN', 'Finance Administrator — payroll + expenses', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

-- EMPLOYEE role for tenant 1
INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('22000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000001',
        'EMPLOYEE', 'Employee — self-service only', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

-- TENANT_ADMIN role for tenant 1
INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('22000000-0000-0000-0000-000000000006', '00000000-0000-0000-0000-000000000001',
        'TENANT_ADMIN', 'Tenant Administrator — full tenant access', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

-- ─── Tenant 2 Roles ───────────────────────────────────────────────────────────
INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('23000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002',
        'HR_ADMIN', 'HR Administrator', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('23000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000002',
        'HR_MANAGER', 'HR Manager', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('23000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000002',
        'MANAGER', 'Line Manager', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('23000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000002',
        'FINANCE_ADMIN', 'Finance Administrator', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('23000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000002',
        'EMPLOYEE', 'Employee', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

INSERT INTO roles (id, company_id, name, description, is_system_role, is_active, created_at, version)
VALUES ('23000000-0000-0000-0000-000000000006', '00000000-0000-0000-0000-000000000002',
        'TENANT_ADMIN', 'Tenant Administrator', TRUE, TRUE, NOW(), 0)
ON CONFLICT (name, company_id) DO NOTHING;

-- ─── HR_ADMIN permissions (tenant 1) — full HR + leave + attendance + timesheet + reports ──
INSERT INTO role_permissions (role_id, permission_id)
SELECT '22000000-0000-0000-0000-000000000001', id FROM permissions
WHERE name IN (
  'EMPLOYEE_READ','EMPLOYEE_WRITE','DEPARTMENT_READ','DEPARTMENT_WRITE',
  'BRANCH_READ','BRANCH_WRITE','DESIGNATION_READ','DESIGNATION_WRITE',
  'TEAM_READ','TEAM_WRITE','PROBATION_READ','PROBATION_WRITE',
  'TRANSFER_READ','TRANSFER_WRITE','PROMOTION_READ','PROMOTION_WRITE',
  'ASSET_READ','ASSET_WRITE','SKILL_READ','SKILL_WRITE',
  'ONBOARDING_READ','ONBOARDING_WRITE','OFFBOARDING_READ','OFFBOARDING_WRITE',
  'HR_REPORT_EXPORT','SEPARATION_READ','SEPARATION_WRITE','ORGCHART_READ',
  'POSITION_READ','POSITION_WRITE',
  'LEAVE_READ','LEAVE_WRITE','LEAVE_APPROVE','LEAVE_TYPE_WRITE','LEAVE_POLICY_WRITE',
  'HOLIDAY_WRITE','LEAVE_BALANCE_ADJUST','COMPOFF_APPROVE','ENCASHMENT_APPROVE',
  'ATTENDANCE_READ','ATTENDANCE_WRITE','ATTENDANCE_APPROVE','SHIFT_WRITE',
  'ROSTER_WRITE','OVERTIME_APPROVE','ATTENDANCE_POLICY_WRITE',
  'TIMESHEET_READ','TIMESHEET_WRITE','TIMESHEET_APPROVE',
  'PAYSLIP_READ','EXPENSE_READ','EXPENSE_WRITE','EXPENSE_APPROVE',
  'RECRUITMENT_READ','RECRUITMENT_WRITE','APPLICATION_READ','APPLICATION_WRITE','INTERVIEW_WRITE',
  'GOAL_READ','GOAL_WRITE','APPRAISAL_READ','APPRAISAL_WRITE',
  'FEEDBACK_READ','FEEDBACK_WRITE','OKR_READ','OKR_WRITE',
  'PROJECT_READ','PROJECT_WRITE','TASK_READ','TASK_WRITE',
  'ANNOUNCEMENT_READ','ANNOUNCEMENT_WRITE','CHAT_ACCESS','CALENDAR_READ','CALENDAR_WRITE',
  'HELPDESK_READ','HELPDESK_WRITE','HELPDESK_MANAGE',
  'COMPANY_READ','COMPANY_WRITE','WORKFLOW_CONFIGURE',
  'ROLE_READ','ROLE_WRITE','AUDIT_READ','REPORT_EXPORT','DOCUMENT_READ','DOCUMENT_WRITE',
  'WORKFLOW_READ','WORKFLOW_WRITE','CONFIG_READ','CONFIG_WRITE','NOTIFICATION_READ'
)
ON CONFLICT DO NOTHING;

-- ─── HR_MANAGER permissions (tenant 1) ───────────────────────────────────────
INSERT INTO role_permissions (role_id, permission_id)
SELECT '22000000-0000-0000-0000-000000000002', id FROM permissions
WHERE name IN (
  'EMPLOYEE_READ','DEPARTMENT_READ','BRANCH_READ','DESIGNATION_READ',
  'TEAM_READ','PROBATION_READ','PROBATION_WRITE','TRANSFER_READ','TRANSFER_WRITE',
  'PROMOTION_READ','PROMOTION_WRITE','ASSET_READ','SKILL_READ','SKILL_WRITE',
  'ONBOARDING_READ','ONBOARDING_WRITE','OFFBOARDING_READ','OFFBOARDING_WRITE',
  'SEPARATION_READ','ORGCHART_READ','POSITION_READ',
  'LEAVE_READ','LEAVE_WRITE','LEAVE_APPROVE','HOLIDAY_WRITE','COMPOFF_APPROVE',
  'ATTENDANCE_READ','ATTENDANCE_WRITE','ATTENDANCE_APPROVE','OVERTIME_APPROVE',
  'TIMESHEET_READ','TIMESHEET_WRITE','TIMESHEET_APPROVE',
  'PAYSLIP_READ','EXPENSE_READ','EXPENSE_WRITE','EXPENSE_APPROVE',
  'RECRUITMENT_READ','APPLICATION_READ',
  'GOAL_READ','GOAL_WRITE','APPRAISAL_READ','APPRAISAL_WRITE',
  'FEEDBACK_READ','FEEDBACK_WRITE','OKR_READ',
  'PROJECT_READ','TASK_READ','TASK_WRITE',
  'ANNOUNCEMENT_READ','CHAT_ACCESS','CALENDAR_READ',
  'HELPDESK_READ','HELPDESK_WRITE',
  'COMPANY_READ','AUDIT_READ','DOCUMENT_READ','NOTIFICATION_READ'
)
ON CONFLICT DO NOTHING;

-- ─── MANAGER permissions (tenant 1) ──────────────────────────────────────────
INSERT INTO role_permissions (role_id, permission_id)
SELECT '22000000-0000-0000-0000-000000000003', id FROM permissions
WHERE name IN (
  'EMPLOYEE_READ','DEPARTMENT_READ','BRANCH_READ','DESIGNATION_READ',
  'TEAM_READ','ORGCHART_READ',
  'LEAVE_READ','LEAVE_WRITE','LEAVE_APPROVE',
  'ATTENDANCE_READ','ATTENDANCE_WRITE','ATTENDANCE_APPROVE','OVERTIME_APPROVE',
  'TIMESHEET_READ','TIMESHEET_WRITE','TIMESHEET_APPROVE',
  'EXPENSE_READ','EXPENSE_WRITE','EXPENSE_APPROVE',
  'GOAL_READ','GOAL_WRITE','APPRAISAL_READ','APPRAISAL_WRITE',
  'FEEDBACK_READ','FEEDBACK_WRITE',
  'PROJECT_READ','PROJECT_WRITE','TASK_READ','TASK_WRITE',
  'ANNOUNCEMENT_READ','CHAT_ACCESS','CALENDAR_READ',
  'HELPDESK_READ','HELPDESK_WRITE',
  'DOCUMENT_READ','NOTIFICATION_READ'
)
ON CONFLICT DO NOTHING;

-- ─── FINANCE_ADMIN permissions (tenant 1) ────────────────────────────────────
INSERT INTO role_permissions (role_id, permission_id)
SELECT '22000000-0000-0000-0000-000000000004', id FROM permissions
WHERE name IN (
  'EMPLOYEE_READ','DEPARTMENT_READ','BRANCH_READ',
  'PAYROLL_READ','PAYROLL_WRITE','PAYSLIP_READ',
  'EXPENSE_READ','EXPENSE_WRITE','EXPENSE_APPROVE',
  'FINANCE_REPORT_EXPORT','HR_REPORT_EXPORT','REPORT_EXPORT',
  'LEAVE_READ','ATTENDANCE_READ','TIMESHEET_READ',
  'ANNOUNCEMENT_READ','CHAT_ACCESS','CALENDAR_READ',
  'HELPDESK_READ','HELPDESK_WRITE',
  'DOCUMENT_READ','NOTIFICATION_READ','AUDIT_READ'
)
ON CONFLICT DO NOTHING;

-- ─── EMPLOYEE permissions (tenant 1) ─────────────────────────────────────────
INSERT INTO role_permissions (role_id, permission_id)
SELECT '22000000-0000-0000-0000-000000000005', id FROM permissions
WHERE name IN (
  'LEAVE_READ','LEAVE_WRITE',
  'ATTENDANCE_READ','ATTENDANCE_WRITE',
  'TIMESHEET_READ','TIMESHEET_WRITE',
  'EXPENSE_READ','EXPENSE_WRITE',
  'PAYSLIP_READ',
  'GOAL_READ','GOAL_WRITE','FEEDBACK_READ','FEEDBACK_WRITE','OKR_READ','OKR_WRITE',
  'PROJECT_READ','TASK_READ','TASK_WRITE',
  'ANNOUNCEMENT_READ','CHAT_ACCESS','CALENDAR_READ',
  'HELPDESK_READ','HELPDESK_WRITE',
  'DOCUMENT_READ','NOTIFICATION_READ','ORGCHART_READ',
  'SKILL_READ','SKILL_WRITE'
)
ON CONFLICT DO NOTHING;

-- ─── TENANT_ADMIN permissions (tenant 1) — same as HR_ADMIN + company config ─
INSERT INTO role_permissions (role_id, permission_id)
SELECT '22000000-0000-0000-0000-000000000006', id FROM permissions
ON CONFLICT DO NOTHING;

-- ─── Mirror same permission sets for Tenant 2 roles ──────────────────────────
-- HR_ADMIN tenant 2
INSERT INTO role_permissions (role_id, permission_id)
SELECT '23000000-0000-0000-0000-000000000001', permission_id
FROM role_permissions WHERE role_id = '22000000-0000-0000-0000-000000000001'
ON CONFLICT DO NOTHING;

-- HR_MANAGER tenant 2
INSERT INTO role_permissions (role_id, permission_id)
SELECT '23000000-0000-0000-0000-000000000002', permission_id
FROM role_permissions WHERE role_id = '22000000-0000-0000-0000-000000000002'
ON CONFLICT DO NOTHING;

-- MANAGER tenant 2
INSERT INTO role_permissions (role_id, permission_id)
SELECT '23000000-0000-0000-0000-000000000003', permission_id
FROM role_permissions WHERE role_id = '22000000-0000-0000-0000-000000000003'
ON CONFLICT DO NOTHING;

-- FINANCE_ADMIN tenant 2
INSERT INTO role_permissions (role_id, permission_id)
SELECT '23000000-0000-0000-0000-000000000004', permission_id
FROM role_permissions WHERE role_id = '22000000-0000-0000-0000-000000000004'
ON CONFLICT DO NOTHING;

-- EMPLOYEE tenant 2
INSERT INTO role_permissions (role_id, permission_id)
SELECT '23000000-0000-0000-0000-000000000005', permission_id
FROM role_permissions WHERE role_id = '22000000-0000-0000-0000-000000000005'
ON CONFLICT DO NOTHING;

-- TENANT_ADMIN tenant 2
INSERT INTO role_permissions (role_id, permission_id)
SELECT '23000000-0000-0000-0000-000000000006', permission_id
FROM role_permissions WHERE role_id = '22000000-0000-0000-0000-000000000006'
ON CONFLICT DO NOTHING;
