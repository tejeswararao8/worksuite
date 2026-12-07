-- seed_employees.sql
-- Run this directly against your PostgreSQL database.
-- Inserts org structure + all 14 employees for both tenants.
-- Fully idempotent: ON CONFLICT DO NOTHING on every insert.
-- Replace the Keycloak UUIDs below with the actual values from your Keycloak users list.

-- ─── STEP 1: Get your Keycloak UUIDs ─────────────────────────────────────────
-- In Keycloak Admin → vve-platform realm → Users → click each user → copy the ID field.
-- Paste them below replacing the placeholder values.

-- ─── TENANT 1: Platform Admin ─────────────────────────────────────────────────
DO $$
DECLARE
  t1 UUID := '00000000-0000-0000-0000-000000000001';

  -- Paste Keycloak user IDs here (Users → click user → ID field at top)
  kc_platform_admin   UUID := 'REPLACE_WITH_KC_UUID_platform-admin';
  kc_platform_hr      UUID := 'REPLACE_WITH_KC_UUID_platform-hr';
  kc_platform_manager UUID := 'REPLACE_WITH_KC_UUID_platform-manager';
  kc_platform_emp1    UUID := 'REPLACE_WITH_KC_UUID_platform-emp1';
  kc_platform_emp2    UUID := 'REPLACE_WITH_KC_UUID_platform-emp2';
  kc_platform_finance UUID := 'REPLACE_WITH_KC_UUID_platform-finance';
  kc_platform_intern  UUID := 'REPLACE_WITH_KC_UUID_platform-intern';

  -- Org structure IDs (auto-generated)
  br_hq   UUID := gen_random_uuid();
  br_auh  UUID := gen_random_uuid();
  dep_eng UUID := gen_random_uuid();
  dep_hr  UUID := gen_random_uuid();
  dep_fin UUID := gen_random_uuid();
  des_cto UUID := gen_random_uuid();
  des_hrd UUID := gen_random_uuid();
  des_se  UUID := gen_random_uuid();
  des_je  UUID := gen_random_uuid();
  des_ba  UUID := gen_random_uuid();
  des_int UUID := gen_random_uuid();
BEGIN

  -- Branches
  INSERT INTO branches (id,company_id,name,code,city,country,is_head_office,is_active,created_at,version)
  VALUES (br_hq, t1,'Head Office','HQ','Dubai','AE',true,true,NOW(),0)
  ON CONFLICT (code,company_id) DO UPDATE SET id=branches.id RETURNING id INTO br_hq;

  INSERT INTO branches (id,company_id,name,code,city,country,is_head_office,is_active,created_at,version)
  VALUES (br_auh,t1,'Abu Dhabi Office','AUH','Abu Dhabi','AE',false,true,NOW(),0)
  ON CONFLICT (code,company_id) DO UPDATE SET id=branches.id RETURNING id INTO br_auh;

  -- Departments
  INSERT INTO departments (id,company_id,name,code,is_active,created_at,version)
  VALUES (dep_eng,t1,'Engineering','ENG',true,NOW(),0)
  ON CONFLICT (code,company_id) DO UPDATE SET id=departments.id RETURNING id INTO dep_eng;

  INSERT INTO departments (id,company_id,name,code,is_active,created_at,version)
  VALUES (dep_hr,t1,'Human Resources','HR',true,NOW(),0)
  ON CONFLICT (code,company_id) DO UPDATE SET id=departments.id RETURNING id INTO dep_hr;

  INSERT INTO departments (id,company_id,name,code,is_active,created_at,version)
  VALUES (dep_fin,t1,'Finance','FIN',true,NOW(),0)
  ON CONFLICT (code,company_id) DO UPDATE SET id=departments.id RETURNING id INTO dep_fin;

  -- Designations
  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (des_cto,t1,'Chief Technology Officer',1,'C',true,NOW(),0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_cto FROM designations WHERE company_id=t1 AND title='Chief Technology Officer';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (des_hrd,t1,'HR Director',2,'D',true,NOW(),0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_hrd FROM designations WHERE company_id=t1 AND title='HR Director';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (des_se,t1,'Senior Engineer',4,'L4',true,NOW(),0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_se FROM designations WHERE company_id=t1 AND title='Senior Engineer';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (des_je,t1,'Junior Engineer',6,'L6',true,NOW(),0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_je FROM designations WHERE company_id=t1 AND title='Junior Engineer';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (des_ba,t1,'Business Analyst',5,'L5',true,NOW(),0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_ba FROM designations WHERE company_id=t1 AND title='Business Analyst';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (des_int,t1,'Intern',8,'L8',true,NOW(),0)
  ON CONFLICT DO NOTHING;
  SELECT id INTO des_int FROM designations WHERE company_id=t1 AND title='Intern';

  -- Employees (id = Keycloak UUID so both lookup paths work)
  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_platform_admin,t1,'EMP-001','Alex','Admin','platform-admin@worksuite.test',br_hq,dep_eng,des_cto,'ACTIVE','FULL_TIME','2022-01-15','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_platform_hr,t1,'EMP-002','Hannah','HR','platform-hr@worksuite.test',br_hq,dep_hr,des_hrd,kc_platform_admin,'ACTIVE','FULL_TIME','2022-03-01','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_platform_manager,t1,'EMP-003','Mike','Manager','platform-manager@worksuite.test',br_hq,dep_eng,des_se,kc_platform_admin,'ACTIVE','FULL_TIME','2022-06-01','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_platform_emp1,t1,'EMP-004','Emma','Engineer','platform-emp1@worksuite.test',br_hq,dep_eng,des_je,kc_platform_manager,'ACTIVE','FULL_TIME','2023-01-10','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_platform_emp2,t1,'EMP-005','David','Dev','platform-emp2@worksuite.test',br_auh,dep_eng,des_je,kc_platform_manager,'PROBATION','FULL_TIME','2024-06-01','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_platform_finance,t1,'EMP-006','Fiona','Finance','platform-finance@worksuite.test',br_hq,dep_fin,des_ba,kc_platform_admin,'ACTIVE','FULL_TIME','2022-09-15','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_platform_intern,t1,'EMP-007','Ivan','Intern','platform-intern@worksuite.test',br_hq,dep_eng,des_int,kc_platform_manager,'PROBATION','INTERN','2025-01-06','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

END $$;

-- ─── TENANT 2: Acme Corp ──────────────────────────────────────────────────────
DO $$
DECLARE
  t2 UUID := '00000000-0000-0000-0000-000000000002';

  kc_acme_admin   UUID := 'REPLACE_WITH_KC_UUID_acme-corp-admin';
  kc_acme_hr      UUID := 'REPLACE_WITH_KC_UUID_acme-corp-hr';
  kc_acme_manager UUID := 'REPLACE_WITH_KC_UUID_acme-corp-manager';
  kc_acme_emp1    UUID := 'REPLACE_WITH_KC_UUID_acme-corp-emp1';
  kc_acme_emp2    UUID := 'REPLACE_WITH_KC_UUID_acme-corp-emp2';
  kc_acme_finance UUID := 'REPLACE_WITH_KC_UUID_acme-corp-finance';
  kc_acme_intern  UUID := 'REPLACE_WITH_KC_UUID_acme-corp-intern';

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

  INSERT INTO branches (id,company_id,name,code,city,country,is_head_office,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Head Office','HQ','Dubai','AE',true,true,NOW(),0)
  ON CONFLICT (code,company_id) DO NOTHING;
  SELECT id INTO br_hq FROM branches WHERE company_id=t2 AND code='HQ';

  INSERT INTO branches (id,company_id,name,code,city,country,is_head_office,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Abu Dhabi Office','AUH','Abu Dhabi','AE',false,true,NOW(),0)
  ON CONFLICT (code,company_id) DO NOTHING;
  SELECT id INTO br_auh FROM branches WHERE company_id=t2 AND code='AUH';

  INSERT INTO departments (id,company_id,name,code,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Engineering','ENG',true,NOW(),0)
  ON CONFLICT (code,company_id) DO NOTHING;
  SELECT id INTO dep_eng FROM departments WHERE company_id=t2 AND code='ENG';

  INSERT INTO departments (id,company_id,name,code,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Human Resources','HR',true,NOW(),0)
  ON CONFLICT (code,company_id) DO NOTHING;
  SELECT id INTO dep_hr FROM departments WHERE company_id=t2 AND code='HR';

  INSERT INTO departments (id,company_id,name,code,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Finance','FIN',true,NOW(),0)
  ON CONFLICT (code,company_id) DO NOTHING;
  SELECT id INTO dep_fin FROM departments WHERE company_id=t2 AND code='FIN';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Chief Technology Officer',1,'C',true,NOW(),0) ON CONFLICT DO NOTHING;
  SELECT id INTO des_cto FROM designations WHERE company_id=t2 AND title='Chief Technology Officer';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'HR Director',2,'D',true,NOW(),0) ON CONFLICT DO NOTHING;
  SELECT id INTO des_hrd FROM designations WHERE company_id=t2 AND title='HR Director';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Senior Engineer',4,'L4',true,NOW(),0) ON CONFLICT DO NOTHING;
  SELECT id INTO des_se FROM designations WHERE company_id=t2 AND title='Senior Engineer';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Junior Engineer',6,'L6',true,NOW(),0) ON CONFLICT DO NOTHING;
  SELECT id INTO des_je FROM designations WHERE company_id=t2 AND title='Junior Engineer';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Business Analyst',5,'L5',true,NOW(),0) ON CONFLICT DO NOTHING;
  SELECT id INTO des_ba FROM designations WHERE company_id=t2 AND title='Business Analyst';

  INSERT INTO designations (id,company_id,title,level,grade,is_active,created_at,version)
  VALUES (gen_random_uuid(),t2,'Intern',8,'L8',true,NOW(),0) ON CONFLICT DO NOTHING;
  SELECT id INTO des_int FROM designations WHERE company_id=t2 AND title='Intern';

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_acme_admin,t2,'EMP-001','Alex','Admin','acme-corp-admin@worksuite.test',br_hq,dep_eng,des_cto,'ACTIVE','FULL_TIME','2022-01-15','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_acme_hr,t2,'EMP-002','Hannah','HR','acme-corp-hr@worksuite.test',br_hq,dep_hr,des_hrd,kc_acme_admin,'ACTIVE','FULL_TIME','2022-03-01','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_acme_manager,t2,'EMP-003','Mike','Manager','acme-corp-manager@worksuite.test',br_hq,dep_eng,des_se,kc_acme_admin,'ACTIVE','FULL_TIME','2022-06-01','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_acme_emp1,t2,'EMP-004','Emma','Engineer','acme-corp-emp1@worksuite.test',br_hq,dep_eng,des_je,kc_acme_manager,'ACTIVE','FULL_TIME','2023-01-10','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_acme_emp2,t2,'EMP-005','David','Dev','acme-corp-emp2@worksuite.test',br_auh,dep_eng,des_je,kc_acme_manager,'PROBATION','FULL_TIME','2024-06-01','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_acme_finance,t2,'EMP-006','Fiona','Finance','acme-corp-finance@worksuite.test',br_hq,dep_fin,des_ba,kc_acme_admin,'ACTIVE','FULL_TIME','2022-09-15','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

  INSERT INTO employees (id,company_id,employee_code,first_name,last_name,email,branch_id,department_id,designation_id,manager_id,employment_status,employment_type,joining_date,nationality,is_active,created_at,version)
  VALUES (kc_acme_intern,t2,'EMP-007','Ivan','Intern','acme-corp-intern@worksuite.test',br_hq,dep_eng,des_int,kc_acme_manager,'PROBATION','INTERN','2025-01-06','AE',true,NOW(),0)
  ON CONFLICT (email,company_id) DO NOTHING;

END $$;
