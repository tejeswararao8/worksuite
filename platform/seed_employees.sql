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
  kc_platform_admin   UUID := 'e41542f0-e935-4241-a1d8-efb181170ce3';
  kc_platform_hr      UUID := '82dbb8bc-c687-4ccd-8b48-38636ae2ec00';
  kc_platform_manager UUID := 'c7dd2164-69f9-4c35-b33f-f252829d1444';
  kc_platform_emp1    UUID := '2c268d0e-2853-4bab-aa6f-ae5e2dbb7ee3';
  kc_platform_emp2    UUID := '0ff51184-b2c6-4dd2-8aba-c66e78b78e92';
  kc_platform_finance UUID := '2f208645-7585-4b23-a725-33422aa0c33b';
  kc_platform_intern  UUID := '807e92bb-c7dd-47ce-9e80-19592fa21123';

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

  kc_acme_admin   UUID := '9ff4a8fb-a156-4e03-8135-18eeaf3fbf31';
  kc_acme_hr      UUID := '3476102e-f695-43c5-bd09-2d911a412c53';
  kc_acme_manager UUID := '8e1c7eb7-3c6c-4023-a73a-10dd72d754aa';
  kc_acme_emp1    UUID := '25771cda-d187-41a2-8d4f-eb559bf19646';
  kc_acme_emp2    UUID := '7e80b23f-c97c-49ed-8f2d-d0f7e2586d92';
  kc_acme_finance UUID := '679293b1-f091-4162-b60e-4eab10000147';
  kc_acme_intern  UUID := '1ae635c4-dd69-4e98-bc08-cb7f258a42e2';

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
