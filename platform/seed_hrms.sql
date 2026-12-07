-- seed_hrms.sql
-- Target: hrms_db on localhost:5432
-- Company ID: f8f3a6bc-1361-434c-816d-ddeb2d9526b3
-- Run in psql: \i 'D:/Vinit P/VTTHRMS/worksuite/platform/seed_hrms.sql'
--
-- BEFORE RUNNING: Replace every REPLACE_WITH_KC_UUID_xxx below with the
-- actual Keycloak user ID (Users → click user → ID field at top of page).
-- You already know: acme-corp-emp1 = 25771cda-d187-41a2-8d4f-eb559bf19646

DO $$
DECLARE
  cid UUID := 'f8f3a6bc-1361-434c-816d-ddeb2d9526b3';

  -- ── Paste Keycloak UUIDs here ──────────────────────────────────────────
  kc_admin   UUID := 'REPLACE_WITH_KC_UUID_admin';
  kc_hr      UUID := 'REPLACE_WITH_KC_UUID_hr';
  kc_manager UUID := 'REPLACE_WITH_KC_UUID_manager';
  kc_emp1    UUID := '25771cda-d187-41a2-8d4f-eb559bf19646';
  kc_emp2    UUID := 'REPLACE_WITH_KC_UUID_emp2';
  kc_finance UUID := 'REPLACE_WITH_KC_UUID_finance';
  kc_intern  UUID := 'REPLACE_WITH_KC_UUID_intern';
  -- ───────────────────────────────────────────────────────────────────────

  br_hq   UUID;
  br_auh  UUID;
  dep_eng UUID;
  dep_hr  UUID;
  dep_fin UUID;
  des_cto UUID;
  des_hrd UUID;
  des_se  UUID;
  des_je  UUID;
  des_ba  UUID;
  des_int UUID;
BEGIN

  -- ── Branches ────────────────────────────────────────────────────────────
  INSERT INTO branches (id, company_id, name, code, city, country, is_head_office, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Head Office', 'HQ', 'Dubai', 'AE', true, true, NOW(), 0)
  ON CONFLICT (code, company_id) DO NOTHING;
  SELECT id INTO br_hq FROM branches WHERE company_id = cid AND code = 'HQ';

  INSERT INTO branches (id, company_id, name, code, city, country, is_head_office, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Abu Dhabi Office', 'AUH', 'Abu Dhabi', 'AE', false, true, NOW(), 0)
  ON CONFLICT (code, company_id) DO NOTHING;
  SELECT id INTO br_auh FROM branches WHERE company_id = cid AND code = 'AUH';

  -- ── Departments ─────────────────────────────────────────────────────────
  INSERT INTO departments (id, company_id, name, code, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Engineering', 'ENG', true, NOW(), 0)
  ON CONFLICT (code, company_id) DO NOTHING;
  SELECT id INTO dep_eng FROM departments WHERE company_id = cid AND code = 'ENG';

  INSERT INTO departments (id, company_id, name, code, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Human Resources', 'HR', true, NOW(), 0)
  ON CONFLICT (code, company_id) DO NOTHING;
  SELECT id INTO dep_hr FROM departments WHERE company_id = cid AND code = 'HR';

  INSERT INTO departments (id, company_id, name, code, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Finance', 'FIN', true, NOW(), 0)
  ON CONFLICT (code, company_id) DO NOTHING;
  SELECT id INTO dep_fin FROM departments WHERE company_id = cid AND code = 'FIN';

  -- ── Designations ────────────────────────────────────────────────────────
  INSERT INTO designations (id, company_id, title, level, grade, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Chief Technology Officer', 1, 'C', true, NOW(), 0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_cto FROM designations WHERE company_id = cid AND title = 'Chief Technology Officer';

  INSERT INTO designations (id, company_id, title, level, grade, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'HR Director', 2, 'D', true, NOW(), 0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_hrd FROM designations WHERE company_id = cid AND title = 'HR Director';

  INSERT INTO designations (id, company_id, title, level, grade, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Senior Engineer', 4, 'L4', true, NOW(), 0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_se FROM designations WHERE company_id = cid AND title = 'Senior Engineer';

  INSERT INTO designations (id, company_id, title, level, grade, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Junior Engineer', 6, 'L6', true, NOW(), 0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_je FROM designations WHERE company_id = cid AND title = 'Junior Engineer';

  INSERT INTO designations (id, company_id, title, level, grade, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Business Analyst', 5, 'L5', true, NOW(), 0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_ba FROM designations WHERE company_id = cid AND title = 'Business Analyst';

  INSERT INTO designations (id, company_id, title, level, grade, is_active, created_at, version)
  VALUES (gen_random_uuid(), cid, 'Intern', 8, 'L8', true, NOW(), 0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_int FROM designations WHERE company_id = cid AND title = 'Intern';

  -- ── Employees (id = Keycloak UUID) ──────────────────────────────────────
  INSERT INTO employees (id, company_id, employee_code, first_name, last_name, email,
    branch_id, department_id, designation_id,
    employment_status, employment_type, joining_date, nationality, is_active, created_at, version)
  VALUES (kc_admin, cid, 'EMP-001', 'Alex', 'Admin', 'acme-corp-admin@worksuite.test',
    br_hq, dep_eng, des_cto, 'ACTIVE', 'FULL_TIME', '2022-01-15', 'AE', true, NOW(), 0)
  ON CONFLICT (email, company_id) DO NOTHING;

  INSERT INTO employees (id, company_id, employee_code, first_name, last_name, email,
    branch_id, department_id, designation_id, manager_id,
    employment_status, employment_type, joining_date, nationality, is_active, created_at, version)
  VALUES (kc_hr, cid, 'EMP-002', 'Hannah', 'HR', 'acme-corp-hr@worksuite.test',
    br_hq, dep_hr, des_hrd, kc_admin, 'ACTIVE', 'FULL_TIME', '2022-03-01', 'AE', true, NOW(), 0)
  ON CONFLICT (email, company_id) DO NOTHING;

  INSERT INTO employees (id, company_id, employee_code, first_name, last_name, email,
    branch_id, department_id, designation_id, manager_id,
    employment_status, employment_type, joining_date, nationality, is_active, created_at, version)
  VALUES (kc_manager, cid, 'EMP-003', 'Mike', 'Manager', 'acme-corp-manager@worksuite.test',
    br_hq, dep_eng, des_se, kc_admin, 'ACTIVE', 'FULL_TIME', '2022-06-01', 'AE', true, NOW(), 0)
  ON CONFLICT (email, company_id) DO NOTHING;

  INSERT INTO employees (id, company_id, employee_code, first_name, last_name, email,
    branch_id, department_id, designation_id, manager_id,
    employment_status, employment_type, joining_date, nationality, is_active, created_at, version)
  VALUES (kc_emp1, cid, 'EMP-004', 'Emma', 'Engineer', 'acme-corp-emp1@worksuite.test',
    br_hq, dep_eng, des_je, kc_manager, 'ACTIVE', 'FULL_TIME', '2023-01-10', 'AE', true, NOW(), 0)
  ON CONFLICT (email, company_id) DO NOTHING;

  INSERT INTO employees (id, company_id, employee_code, first_name, last_name, email,
    branch_id, department_id, designation_id, manager_id,
    employment_status, employment_type, joining_date, nationality, is_active, created_at, version)
  VALUES (kc_emp2, cid, 'EMP-005', 'David', 'Dev', 'acme-corp-emp2@worksuite.test',
    br_auh, dep_eng, des_je, kc_manager, 'ACTIVE', 'FULL_TIME', '2024-06-01', 'AE', true, NOW(), 0)
  ON CONFLICT (email, company_id) DO NOTHING;

  INSERT INTO employees (id, company_id, employee_code, first_name, last_name, email,
    branch_id, department_id, designation_id, manager_id,
    employment_status, employment_type, joining_date, nationality, is_active, created_at, version)
  VALUES (kc_finance, cid, 'EMP-006', 'Fiona', 'Finance', 'acme-corp-finance@worksuite.test',
    br_hq, dep_fin, des_ba, kc_admin, 'ACTIVE', 'FULL_TIME', '2022-09-15', 'AE', true, NOW(), 0)
  ON CONFLICT (email, company_id) DO NOTHING;

  INSERT INTO employees (id, company_id, employee_code, first_name, last_name, email,
    branch_id, department_id, designation_id, manager_id,
    employment_status, employment_type, joining_date, nationality, is_active, created_at, version)
  VALUES (kc_intern, cid, 'EMP-007', 'Ivan', 'Intern', 'acme-corp-intern@worksuite.test',
    br_hq, dep_eng, des_int, kc_manager, 'ACTIVE', 'INTERN', '2025-01-06', 'AE', true, NOW(), 0)
  ON CONFLICT (email, company_id) DO NOTHING;

END $$;

-- Verify
SELECT employee_code, first_name, last_name, email, employment_status FROM employees ORDER BY employee_code;
