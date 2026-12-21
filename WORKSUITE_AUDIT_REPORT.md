# WorkSuite: Workflow, Architecture and Access-Control Audit

Scope: read-only audit of `D:\Vinit P\VTTHRMS\worksuite`. No source, migration, role or permission was changed. This file is the only file added.
Method: static code and migration reading, plus grep-based cross-checks of backend routes against frontend calls. Nothing was run. Items marked **(verify at runtime)** depend on Keycloak realm configuration or Spring behaviour that is not versioned in the repository.
Secrets: no credentials or tokens are reproduced. Locations of exposed secrets are listed in section 24.

Repository layout actually in use:

| Path | Status |
|---|---|
| `platform/` | Real Spring Boot backend (Maven multi-module: `core/*`, `modules/*`, `app`) |
| `platform/frontend/` | Real React 18 SPA (Create React App, JavaScript, Tailwind, React Query) |
| `hrms-platform/`, `hrms-frontend/` | Empty shells (`hrms-platform` only contains `.mvn`). Ignore. |
| `architecture/`, `platform/ARCHITECTURE.md` | Design docs. They describe a different authentication design from the one implemented (see section 22). |

---

## 1. Executive Summary

WorkSuite today is a **single-realm, shared-schema, multi-company HRMS backend with a good HR/leave/attendance core**. It is **not yet a SaaS platform**. The tenant lifecycle layer that makes a product SaaS does not exist.

What works:
- Tenant isolation by `company_id` column. The tenant comes only from the validated JWT claim `companyId`. No request DTO or header can set it. Most services query with `findByIdAndCompanyId(...)`.
- Authentication through Keycloak (one realm, `vve-platform`). The backend is a stateless JWT resource server.
- Employee, department, branch, designation, team, org chart, onboarding, probation, transfer, promotion, separation, assets, skills.
- Leave (apply, approve, reject, cancel, balance, comp-off, encashment), attendance (clock, regularization, shifts, roster, overtime), timesheets, expenses, helpdesk, announcements, calendar, reminders, chat (REST + STOMP), projects/tasks, recruitment, performance (goals, appraisal, feedback, OKR).
- "My Workspace" self-service (`/me/*`) with a sound identity model (`EmployeeIdentityService`).

What does not exist (verified by searching all Java, SQL and JS):
- **No company registration** of any kind. `SecurityConfig` whitelists `/api/v1/tenants/register`, but no controller serves it. `TenantService.createTenant` has zero callers.
- **No tenant activation, suspension enforcement or subscription.** `TenantService.suspendTenant` has no caller, and nothing reads `tenants.status` on a request. There is no plan, limit or billing table.
- **No platform super-admin**, no company-admin bootstrap, no invitation, no email verification, no bulk import.
- **No user, role, company or audit APIs.** The frontend pages `/users`, `/roles`, `/company`, `/audit` call endpoints that return 404.
- **No payroll** (frontend placeholder only).
- **The Role/Permission tables are dormant.** No repository, service or controller reads them. Real authorization depends on Keycloak realm roles that are configured outside this repo.

Highest-impact security findings (details in section 24):
1. Creating a company, its first admin and its Keycloak users is impossible through the product; it relies on dev seeders and manual Keycloak work. Isolation also depends on a Keycloak `companyId` attribute that nothing in the repo protects.
2. Authority names in `@PreAuthorize` (for example `EMPLOYEE_WRITE`) are never produced by any code in the repo. Seeded users only receive `HR_ADMIN`, `HR_MANAGER`, `MANAGER`, `EMPLOYEE`, `FINANCE_ADMIN`. Without composite roles configured in Keycloak, most HR endpoints would return 403 for those users **(verify at runtime)**.
3. Chat WebSocket: a failed or missing JWT on STOMP CONNECT does not reject the connection, and there is no SUBSCRIBE authorization. Chat message operations by message id (`pin`, `react`, `delete`) do not check tenant or membership.
4. Expense, timesheet, overtime and workflow approvals trust the caller's permission alone. There is no reporting-line check, no self-approval check, and some accept client-supplied employee ids.
5. Workflow engine: `DIRECT_MANAGER`, `DEPARTMENT_HEAD`, `HR_MANAGER` approver types are unimplemented. They fall back to the requester, so the requester becomes their own approver.
6. Frontend ships a Keycloak client secret in the browser bundle (`REACT_APP_KC_CLIENT_SECRET`) and uses the password grant from the SPA. `platform/frontend/.env` and `tmp_tok.txt` are tracked in git.

---

## 2. WorkSuite Business Objective vs Reality

| Objective | Status |
|---|---|
| Multi-tenant, isolated company workspaces | Partial. Row-level isolation exists. No workspace provisioning. |
| Companies of many types onboard themselves | Not implemented. |
| Each company manages employees, departments, teams, HR, attendance, leave, projects, approvals | Largely implemented for HR, leave, attendance, timesheet, expense. |
| Payroll | Not implemented (permissions defined, UI placeholder). |
| Company-level roles and permissions | Not implemented as a feature. Roles are global Keycloak realm roles. |
| Subscription and employee limits | Not implemented. |

---

## 3. Current System Architecture

### 3.1 Stack

| Layer | Implementation | Evidence |
|---|---|---|
| Frontend | React 18 SPA, React Router, React Query, axios, i18n (en, hi, ar), Tailwind | `platform/frontend/src/App.js`, `api/axios.js`, `api/services.js` |
| API | Spring Boot, context path `/api/v1`, port 8081 | `app/src/main/resources/application.yml` |
| Identity | Keycloak, realm `vve-platform`, one realm for all tenants | `application-dev.yml`, `architecture/KEYCLOAK_SETUP.md` |
| AuthN | Stateless JWT. `NimbusJwtDecoder` over the realm JWKS URI | `core-security/.../SecurityConfig.java:112-117` |
| Primary DB | PostgreSQL. Hibernate `ddl-auto: update`. **Flyway is disabled** in every profile. | `application*.yml` |
| Other stores | MongoDB (chat), Valkey/Redis (cache), RabbitMQ, MinIO (files), OpenSearch | `application*.yml`, core modules |
| Schema management | `db/migration/V1..V7, V17, V18, V19, V19b` exist but are not executed. Tables V8 to V16 are missing from the repo. The real schema is whatever Hibernate generated. | `application.yml` `flyway.enabled: false` |

### 3.2 Backend modules (`platform/core/*`, `platform/modules/*`)
Core: `core-api`, `core-security`, `core-tenancy`, `core-audit`, `core-config`, `core-cache`, `core-document`, `core-logging`, `core-messaging`, `core-notification`, `core-search`.
Feature modules: `module-hr`, `-leave`, `-attendance`, `-timesheet`, `-expense`, `-recruitment`, `-performance`, `-projects`, `-helpdesk`, `-announcements`, `-calendar`, `-reminders`, `-chat`, `-workflow`. There is no `module-payroll`, `module-company`, `module-user`, `module-subscription`.

### 3.3 Profiles

| Profile | DB | Auth | Notes |
|---|---|---|---|
| `application.yml` (base) | none | `issuer-uri` not set | `spring.mail` is mis-indented under `minio:` so it is not applied. |
| `dev` | Postgres 5433 | Keycloak | Activates `DevDataSeeder` (2 tenants, 7 users each, creates Keycloak users). |
| `docker` | Postgres, SMTP, Keycloak admin and user-client config | Keycloak | No seeder. Loads `.env` files. Log to file. |
| `local` | H2 in-memory | Excludes OAuth2 auto-config | `SecurityConfig` still injects `${...jwt.issuer-uri}`, which is unset in this profile. Startup likely fails **(verify at runtime)**. |

---

## 4. Company Registration Workflow (actual)

| Question | Finding | Evidence |
|---|---|---|
| Public company registration? | **No.** The path is whitelisted only. | `SecurityConfig.java:58-65` lists `/api/v1/tenants/register`. `grep` finds no controller mapping. |
| Self-service tenant registration? | No. No registration page in the frontend. Public pages are marketing (`HomePage`, `LegalPage`) and the "Demo" modal (`DemoModal.js`), which has no backend. | `pages/public/*`, `components/landing/DemoModal.js` |
| Platform administrator creates tenants? | No API or UI. | none |
| Manual creation? | **Yes, this is the only path.** Tenants are rows inserted by SQL: platform tenant `…0001` in `V4__seed_data.sql`, Acme `…0002` in `V18__test_tenant.sql` and `seed_dev_users.sql`. | those files |
| Invitation? | No. | no code |
| Tenant table | `tenants(id, name, slug, email, phone, logo_path, status, is_active, created_at)` | `V1__core_tables.sql`, `Tenant.java` |
| Tenant id generation | `@GeneratedValue(UUID)` in code. Hard-coded sequential ids in seed SQL. | `Tenant.java`, `V4`, `V18` |
| Tenant status | Enum `ACTIVE, SUSPENDED, TRIAL, CANCELLED` exists. **Never checked** by `JwtAuthFilter`, the interceptor or any service. | grep `TenantStatus`: only `Tenant`, `TenantService` |
| Activation required | No. `createTenant` hard-codes `ACTIVE`. | `TenantService.java:23-32` |
| Subscription validation | None. No plan, subscription, limit or billing table or class. | grep `subscription`: zero hits in code and SQL |
| Link tenant to users | Only through the Keycloak user attribute `companyId` mapped into the JWT claim `companyId`, and `employees.company_id`. The `users`/`user_roles` tables in V1 are unused (Keycloak owns credentials). | `KeycloakUserService.java:51-63`, `JwtAuthFilter.java:49` |

**First company administrator:** nothing creates one. For the two dev tenants, `DevDataSeeder.seedTenant` (profile `dev` only) creates an "Alex Admin" employee and a Keycloak user with realm role `HR_ADMIN`, with `companyId` set as a Keycloak attribute (`DevDataSeeder.java:130-135, 309-315`). `seed-keycloak-users.ps1` does the same from PowerShell. There is no credential email, invitation token or email verification. Passwords are set non-temporary at creation.

**Workspace activation:** none automatic. Branches, departments, designations, teams, leave types, holidays and balances for the dev tenants come from `DevDataSeeder`. A new real tenant would start empty, with no default leave types and no default workflow. `EmployeeService.create` does auto-start probation and default onboarding tasks (`EmployeeService.java:56-61`).

Automatic vs manual:

| Item | Automatic | Manual |
|---|---|---|
| Tenant row | no | SQL |
| Keycloak users and role mapping | no (dev seeder only) | Keycloak admin / script |
| `companyId` claim mapper in Keycloak | no | Keycloak realm config (not in repo) |
| Organization data | no (dev seeder only) | HR through UI |
| Leave types, policies, balances | no | HR through UI (`/leave/types`, `/leave/balance/initialize/{employeeId}`) |
| Probation + onboarding tasks for new employee | yes | none |
| Subscription / limits | not present | not present |

---

## 5. Platform Super Admin

**Not implemented.**
- V4 seeds a role `SUPER_ADMIN` and a user `admin@platform.com` in tenant `…0001` ("Platform Admin"). Those rows live in the unused `roles`/`users` tables.
- No Java code references `SUPER_ADMIN`. `KEYCLOAK_SETUP.md` lists it as a realm role, but no `@PreAuthorize` accepts it.
- Permissions `TENANT_READ`, `TENANT_WRITE` exist in V4 but are enforced nowhere.
- Tenant `…0001` is named "Platform Admin" but is used as an ordinary customer tenant (dev users `platform-*@worksuite.test` are normal employees of it). The platform owner and a customer share a tenant.

Missing: tenant CRUD API, activate/suspend, plan assignment, cross-tenant support access, platform configuration UI, subscription monitor.

---

## 6. Company Owner / Company Admin

**No distinct role is implemented.**
- `TENANT_ADMIN` exists in V19 (all permissions, both tenants) and in the frontend nav lists (`navigation.js` `HR_ROLES`, `HR_ADMIN_ROLES`). No backend check mentions `TENANT_ADMIN`. It is not in `setup_roles.js`, `seed-keycloak-users.ps1`, `DevDataSeeder` or `KEYCLOAK_SETUP.md`. The company-admin function is performed by **`HR_ADMIN`** in practice.
- Company profile: `CompanyPage` calls `GET/PUT /companies/{companyId}`. **No such endpoint exists** (404). The page cannot load or save. `Tenant` has no address/industry fields that the form uses (`legalName`, `website`, `industry`, `city`, `country`, `address`).
- User management: `UsersPage` calls `/users`, `/users/{id}/role|activate|deactivate|reset-password`. None exist. `KeycloakUserService` has `updateUser`, `resetPassword`, `disableUser`, `assignRoles` but nothing exposes them, and `OffboardingService` injects the service but never calls it.
- Self-service password change works: `POST /me/change-password` (`PasswordChangeController`).

---

## 7. HR Admin (`HR_ADMIN`)

How the role is granted: Keycloak realm role, assigned by whoever administers Keycloak (dev seeders assign it to EMP-001 of each dev tenant).
Backend usage: hard-coded `hasAuthority('HR_ADMIN')` or `hasAnyAuthority('HR_ADMIN', ...)` on 17 endpoints (bank-detail reveal, asset endpoints, etc.), `EmployeeIdentityService.isHrAdmin()` for tenant-wide approval rights, and the DB matrix in V19 (not enforced).
Capabilities in code: approve any leave, regularization, timesheet in the tenant (`requireApproverFor` and inbox controllers); reveal bank numbers; manage employees, org structure, assets (when the permission authorities are present in the token).
Data scope: whole tenant.

## 8. HR Manager (`HR_MANAGER`)
Treated like `HR_ADMIN` for approvals (`isHrManager()`, tenant-wide pending lists and approve/reject of leave, regularization, timesheet). Differences from HR_ADMIN exist only in the unenforced V19 matrix (no `*_WRITE` on employee/department/branch/designation/team, no payroll, no recruitment write).
**Role mismatch:** the code gives HR_MANAGER the same approval reach as HR_ADMIN, while the DB design intends "read + approvals".

## 9. Manager (`MANAGER`)
Reporting-line scope is implemented for: leave approval (`requireApproverFor`, `findPendingForManager`), regularization, timesheet pending list, attendance/leave-balance viewing of direct reports, notifications to the direct manager on leave/regularization requests.
Hierarchy depth: **direct manager only** (`employees.manager_id`). No skip-level or department-head logic anywhere.
Not scoped to the team: expense, overtime, comp-off and encashment approvals; `GET /hr/employees` and `/hr/employees/{id}` (any holder of `EMPLOYEE_READ` sees every employee in the tenant).

## 10. Finance Admin (`FINANCE_ADMIN`)
Used in: `@PreAuthorize("hasAnyAuthority('HR_ADMIN','FINANCE_ADMIN')")` on bank-detail read/reveal. V19 gives `PAYROLL_*`, `PAYSLIP_READ`, `EXPENSE_*`, report exports. No payroll backend exists. Frontend shows the Payroll menu to `FINANCE_ROLES` and renders a "coming soon" page.

## 11. Employee (`EMPLOYEE`)
Identity link: `EmployeeIdentityService.findCurrentEmployeeId()` matches `employees.id = JWT sub` or `lower(employees.email) = lower(JWT email)` within the tenant (`EmployeeIdentityService.java:29-41`). The email fallback means the link depends on the Keycloak email being unique and verified; Keycloak email verification is not enforced anywhere in the repo.
Self-service: `/me/*` (profile, employment, dashboard, emergency contacts, bank details, documents), `/leave/requests/*`, `/leave/balance/my`, `/attendance/*` clock and corrections, `/timesheet/*`, `/expenses`, `/helpdesk/tickets`, chat, notifications.

---

## 12. Employee Invitation and Onboarding Workflow (actual)

| # | Question | Actual |
|---|---|---|
| 1 | Who can add employees? | Anyone whose token carries authority `EMPLOYEE_WRITE`: `POST /hr/employees` (`EmployeeController.java:34-40`). |
| 2 | HR manual create? | Yes. `EmployeeService.create` (`EmployeeService.java:44-64`). Rejects a duplicate email in the same tenant. Sets status `PROBATION`, generates code `EMP%05d` from max+1 (race condition under concurrent creates). |
| 3 | Invite by email? | **No.** |
| 4 | CSV/XLSX bulk upload? | **No.** No import endpoint or page. |
| 5 | Invitation token | **None.** |
| 6 | Token hashed | n/a |
| 7 | Email verification | None in the repo. |
| 8 | Accept invitation | n/a |
| 9 | Link employee to tenant | `employee.company_id` from `TenantContext`. Login account linkage is by email match to a Keycloak user created separately. |
| 10 | Create login account | **Not done by the employee API.** `KeycloakUserService.createUser` is called only by `DevDataSeeder`. A new employee row has no login until an admin creates the Keycloak user, sets the `companyId` attribute and assigns roles manually. |
| 11 | Assign role | Manual in Keycloak. No API. |
| 12 | Department / manager link | `departmentId`, `branchId`, `teamId`, `designationId`, `managerId` are set from the create request. Request ids are not verified to belong to the caller's tenant (see section 16). |
| 13 | Invitation expiry | n/a |
| 14 | Invitation reuse | n/a |
| 15 | Employee limit enforcement | **None.** |

Side effects that do exist on create: auto probation (`hr.probation.default_days`, default 90) and default onboarding checklist (`OnboardingService.createDefaultTasks`). Onboarding frontend page calls `GET /onboarding` while the backend is `/hr/onboarding/...` (404).
Offboarding: `POST /hr/offboarding/initiate` sets status `RESIGNED`, creates tasks, publishes a RabbitMQ event. The "disable Keycloak on last working day" scheduler `processLastWorkingDay()` is an **empty stub** (`OffboardingService.java:136-142`). A resigned employee still has working credentials and `EmployeeIdentityService` still resolves them (it only checks `is_active`).

---

## 13. RBAC Architecture

### 13.1 Two models that do not connect
1. **Enforced model (runtime):** Keycloak realm role names become Spring authorities verbatim, no `ROLE_` prefix (`SecurityConfig.jwtAuthenticationConverter`, reading `realm_access.roles`). Controllers use `@PreAuthorize("hasAnyAuthority('X')")`, where X is either a role-like name (`HR_ADMIN`) or a permission-like name (`EMPLOYEE_WRITE`). `@EnableMethodSecurity` is on.
2. **Designed model (DB):** `roles`, `permissions`, `role_permissions`, `users`, `user_roles` (V1), with seeds in V4/V19/V19b. The JPA entities `Role`, `Permission` exist (`core-security/.../rbac`). **No repository, service, controller or query uses them.** Flyway is disabled so even the seeds are not applied. `Role` extends `BaseEntity`, so it is per-company (`UNIQUE(name, company_id)`), which would give tenant-scoped roles if it were wired.

### 13.2 Where permission authorities would come from
`setup_roles.js` creates permission-named realm roles and assigns them directly to one test user. `seed-keycloak-users.ps1` and `DevDataSeeder` assign only the five role names. **Nothing in the repo maps `HR_ADMIN` to `EMPLOYEE_WRITE`** (no composite-role definition, no JSON realm export, no mapper code). Either the realm has composite roles configured by hand, or most `@PreAuthorize` checks deny the seeded users **(verify at runtime)**.

### 13.3 Components

| Component | Behaviour | Reference |
|---|---|---|
| `JwtAuthFilter` | Decodes the bearer token, sets authentication, sets `TenantContext` from claim `companyId`, always clears the context in `finally`. A decode failure is swallowed, then the request continues unauthenticated. | `JwtAuthFilter.java:36-76` |
| `SecurityConfig` | `anyRequest().authenticated()`; CSRF off; stateless; CORS allows only `http://localhost:3000`; and a second CORS mapping in `WebMvcConfig` allows `allowedOriginPatterns("*")` with credentials. | `SecurityConfig.java:70-106`, `WebMvcConfig.java` |
| `UserPrincipal` | Static helpers: `currentUserId()` (JWT `sub`), `currentCompanyId()` (TenantContext), `currentEmail()`, `currentRoles()`, `hasRole()`. | `UserPrincipal.java` |
| `@CurrentUser` | Injects Keycloak `sub` as UUID. | `CurrentUserArgumentResolver` |
| `@CurrentEmployee` | Injects the employee id in the current tenant; 404 if no employee is linked. | `CurrentEmployeeArgumentResolver`, `EmployeeIdentityService` |
| `EmployeeIdentityService.requireApproverFor` | Allows HR_ADMIN, HR_MANAGER, or the employee's direct manager. Blocks self-approval. | `EmployeeIdentityService.java:107-116` |
| Error mapping | `AccessDeniedException` to 403, authentication failure to 401, missing tenant claim to 401. | `SecurityExceptionHandler`, `GlobalExceptionHandler` |
| Frontend `AuthContext` | Decodes the access token client-side, stores `roles`, `companyId`, `email` in `localStorage`. | `context/AuthContext.js` |
| Frontend nav filtering | `NAV_MODULES` entries have `roles` arrays. Cosmetic only. | `constants/navigation.js:22-126` |
| Frontend route guard | `ProtectedRoute` checks only `isAuthenticated`. There is no per-route role guard. | `App.js:64-67` |

### 13.4 Roles that appear in code or docs

| Role | In KC docs | In seed/dev users | In V19 DB | In backend checks | In frontend nav |
|---|---|---|---|---|---|
| `SUPER_ADMIN` | yes | no | V4 (tenant `…0001`) | **no** | no |
| `TENANT_ADMIN` | no | no | V19 | **no** | yes |
| `HR_ADMIN` | yes | yes | yes | yes | yes |
| `HR_MANAGER` | yes | yes | yes | yes (identity service, hasAny) | yes |
| `MANAGER` | yes | yes | yes | **no direct check** (relies on `manager_id`) | yes |
| `FINANCE_ADMIN` | yes | yes | yes | yes (bank details) | yes |
| `EMPLOYEE` | yes | yes | yes | **no direct check** | yes |
| `PROJECT_MANAGER`, `SUPPORT_AGENT`, `IT_ADMIN` | yes | no | no | no | no |
| `ADMIN` | no | no | no | **yes, 11 `@PreAuthorize` uses** (workflow definitions CRUD, several leave approvals, `PAYROLL_WRITE/ADMIN`) | no |

`ADMIN` is enforced but defined nowhere in the repo. As a result, workflow definition create/update/delete is unreachable unless a realm role named `ADMIN` exists.

### 13.5 Who creates, assigns and changes roles
- Create role: Keycloak administrator (manual, or `setup_roles.js`). No product UI. `RolesPage` is read-only and calls `GET /roles` (404).
- Assign role: Keycloak administrator, or `DevDataSeeder`. `UsersPage` "change role" calls a non-existent endpoint.
- Modify permissions: Keycloak composite configuration, or SQL on a table nobody reads.
- Roles are **global to the realm, not per company.** A company cannot define its own roles.

---

## 14. Actual Role-Permission Matrix

Two matrices are needed because the design and the enforcement do not meet.

### 14.1 Designed matrix (V19 / V19b, unenforced DB data; same set mirrored for tenant 2)
`●` full, `R` read/limited, `-` none.

| Module (permissions) | HR_ADMIN | HR_MANAGER | MANAGER | FINANCE_ADMIN | EMPLOYEE | TENANT_ADMIN |
|---|---|---|---|---|---|---|
| Employee, dept, branch, designation, team (READ/WRITE) | ● | R (read only) | R | R (employee/dept/branch) | - | ● |
| Probation, transfer, promotion (R/W) | ● | ● | - | - | - | ● |
| Assets, skills | ● | R assets, ● skills | - | - | skills R/W | ● |
| Onboarding / offboarding / separation | ● | ● (separation read) | - | - | - | ● |
| Org chart, positions | ● | R | org chart R | - | org chart R | ● |
| Leave (READ/WRITE/APPROVE) | ● + type/policy/holiday/balance/encash | R/W/approve, holiday, comp-off | R/W/approve | R | R/W | ● |
| Attendance (R/W/APPROVE, shift, roster, policy) | ● | R/W/approve, overtime | R/W/approve, overtime | R | R/W | ● |
| Timesheet | ● | ● | ● | R | R/W | ● |
| Payroll / payslip | payslip R | payslip R | - | `PAYROLL_READ/WRITE`, payslip | payslip R | ● |
| Expense | R/W/approve | R/W/approve | R/W/approve | R/W/approve | R/W | ● |
| Recruitment | ● | R | - | - | - | ● |
| Performance (goal, appraisal, feedback, OKR) | ● | goal/appraisal/feedback R/W, OKR R | goal/appraisal/feedback R/W | - | goal/feedback/OKR R/W | ● |
| Projects / tasks | ● | R, task R/W | ● | - | project R, task R/W | ● |
| Communication (announcement, chat, calendar) | ● | R | R | R | R | ● |
| Helpdesk | ● + manage | R/W | R/W | R/W | R/W | ● |
| Company / role / audit / workflow / config | ● | company R, audit R | - | audit R | - | ● |
| Tenant admin (`TENANT_READ/WRITE`) | - | - | - | - | - | ● |

### 14.2 Enforced matrix (what controllers actually require)
99 permission names are defined in V4/V19. 51 distinct authority strings appear in `@PreAuthorize`.

- **Defined but never enforced (about 55 of 99):** `LEAVE_READ`, `LEAVE_WRITE`, `LEAVE_TYPE_WRITE`, `LEAVE_POLICY_WRITE`, `HOLIDAY_WRITE`, `LEAVE_BALANCE_ADJUST`, `COMPOFF_APPROVE`, `ENCASHMENT_APPROVE`, `TIMESHEET_READ/WRITE`, `OVERTIME_APPROVE`, `SHIFT_WRITE`, `ROSTER_WRITE`, `ATTENDANCE_POLICY_WRITE`, `PAYROLL_READ`, `PAYSLIP_READ`, `EXPENSE_READ`, `FINANCE_REPORT_EXPORT`, `REPORT_EXPORT`, `APPLICATION_READ/WRITE`, `INTERVIEW_WRITE`, `GOAL_READ/WRITE`, `APPRAISAL_READ/WRITE`, `FEEDBACK_READ/WRITE`, `OKR_READ/WRITE`, `TASK_READ/WRITE`, `ANNOUNCEMENT_READ`, `CALENDAR_READ`, `CHAT_ACCESS`, `HELPDESK_MANAGE`, `ORGCHART_READ`, `POSITION_READ/WRITE`, `COMPANY_READ/WRITE`, `WORKFLOW_READ/WRITE/CONFIGURE`, `CONFIG_READ/WRITE`, `AUDIT_READ`, `DOCUMENT_READ`, `NOTIFICATION_READ`, `ROLE_READ/WRITE`, `USER_READ/WRITE`, `TENANT_READ/WRITE`.
- **Enforced but not defined in any migration (7):** `ADMIN`, `PERFORMANCE_READ`, `PERFORMANCE_WRITE`, `SEPARATION_APPROVE` (plus role names `HR_ADMIN`, `HR_MANAGER`, `FINANCE_ADMIN` used as authorities). `PERFORMANCE_*` guard 17 endpoints (appraisal, feedback, goals, OKR). `SEPARATION_APPROVE` guards 3.
- **Duplicates:** none by name across V4 and V19. Role-like and permission-like authorities are mixed in one namespace, so `HR_ADMIN` doubles as a permission string.
- **Controllers with no `@PreAuthorize` at all** (authenticated users only): `LeaveRequestController`, `RegularizationController`, `ShiftController`, `NotificationController`, all chat controllers, `WorkflowInstanceController`, `ReportAnalyticsController` (17 analytics endpoints under `/hr/reports/analytics/*`), `PasswordChangeController`. Some rely on service-level checks (leave, regularization). Others rely on nothing (see section 24).

Enforced authority counts (top): `isAuthenticated()` 47 endpoints, `PERFORMANCE_WRITE` 11, `EMPLOYEE_WRITE` 10, `HR_ADMIN` 17, `RECRUITMENT_WRITE` 9, `LEAVE_APPROVE`/`ADMIN` 6, `PROJECT_WRITE` 7, `ASSET_WRITE` 7.

### 14.3 Privilege escalation vectors
- Whoever controls the Keycloak `companyId` attribute or realm roles controls everything. The product has no guardrail.
- `ADMIN` / `SUPER_ADMIN` / `TENANT_ADMIN` semantics are undefined, so assigning them has an unpredictable effect.
- Approval endpoints lacking hierarchy checks (section 24).

---

## 15. Multi-Tenant Architecture

Model: **shared database, shared schema, discriminator column `company_id`**, one Keycloak realm.
- Every entity extends `BaseEntity` (`id`, `company_id` non-updatable, audit fields, `@Version`, `is_active` soft delete). `@PrePersist` fills `companyId` from `TenantContext` if unset.
- There is **no automatic query filter** (no Hibernate `@Filter`, no `@TenantId`, no row-level security in Postgres). Isolation depends on every query remembering `company_id`.
- `TenantInterceptor` is registered for `/api/**` but the app runs under context path `/api/v1`, so MVC path patterns are relative to `/` and the interceptor probably never matches **(verify at runtime)**. This does not break isolation because `JwtAuthFilter` sets `TenantContext` directly.
- `PUBLIC_URLS` ("`/api/v1/auth/**`") has the same context-path mismatch, but no such controllers exist.
- Tenant context is a `ThreadLocal`. It is cleared in `JwtAuthFilter.finally` and in the interceptor's `afterCompletion`. Async work (`@Async` notification and audit writers) receives `companyId` as a parameter instead of reading the thread local (`AuditService` documents this).

---

## 16. Tenant Data Isolation Audit

### 16.1 Chain actually implemented
`Authorization: Bearer` → `JwtAuthFilter` (`jwt.getClaimAsString("companyId")` → `TenantContext.setTenantId`) → `SecurityContext` (JWT authorities from `realm_access.roles`) → controller (`@PreAuthorize`, `@CurrentUser`, `@CurrentEmployee`) → service (`TenantContext.requireTenantId()`) → repository method with `...AndCompanyId...` → PostgreSQL.
A token without `companyId` yields `TenantException` → HTTP 401 (`GlobalExceptionHandler.java:53-57`).

### 16.2 Answers to the checklist

| # | Question | Answer |
|---|---|---|
| 1 | How is tenant id extracted? | JWT claim `companyId` (`JwtAuthFilter.java:49`). |
| 2 | Where stored? | `TenantContext` ThreadLocal. |
| 3 | Cleared? | Yes, `finally` in the filter. Interceptor too. |
| 4 | Applied to queries? | Manually, per repository method or JPA `Specification` (for example `EmployeeSpecification.filter(companyId, ...)`). |
| 5 | Repositories tenant-aware? | By convention only. |
| 6 | Services validate ownership? | Mostly yes via `findByIdAndCompanyId`. Exceptions below. |
| 7 | Read another tenant's employee? | Blocked for `GET /hr/employees/{id}` (`findByIdAndCompanyIdAndIsActiveTrue`). |
| 8 | Approve another tenant's leave? | Blocked: `LeaveRequestService.find()` uses `findByIdAndCompanyId`, and `requireApproverFor` re-checks `employees.company_id`. |
| 9 | Manipulate records via API? | Tenant id never comes from the client. DTO scan found no `companyId`/`tenantId` request fields. |
| 10 | Background jobs tenant-aware? | Partly. Jobs enumerate `companyId`s from table data and process per company (`OnboardingService.remindOverdueTasks`). They load whole tables via `findAll()`, which will not scale. `ReminderService`, `ScheduledMessageService`, `CompOffService`, `TransferService` schedulers not individually traced. |
| 11 | File upload/download isolated? | Object key is prefixed with tenant id (`MinioStorageService.store`). `load`/`getPresignedUrl` take a raw object name and do not verify the prefix. Ownership relies on the DB record lookup. |
| 12 | Caches tenant-specific? | `ConfigService` cache key includes `TenantContext.getTenantId()`. Other caches not observed. |

### 16.3 Scenario tests

**A. Company A employee reads Company B employee.** Prevented for the employee endpoint. Employee ids from B are looked up with `company_id = A` and return 404. Residual leak: `employeeRepository.findById(...)` is used unscoped for display-name resolution in about 40 places (`TransferService:244-263`, `HrReportService`, `TeamService`, `DepartmentService`, `PromotionService`). If a user with write rights submits a B employee/department/manager id in a create request (for example `toManagerId`), the name may be resolved and returned. Create requests do not validate that referenced ids belong to the tenant. **Medium, needs a test.**

**B. Company A HR admin updates Company B employee.** Prevented. `EmployeeService.update` and `delete` use `findByIdAndCompanyIdAndIsActiveTrue`.

**C. Company A manager approves Company B leave.** Prevented. Leave lookup is tenant-scoped, and the manager check queries `employees` with `company_id`. Other approval types:
- Expense approve/reject/reimburse: `findByIdAndCompanyId` (tenant safe), but **no reporting-line check** inside the tenant.
- Timesheet review: `findByIdAndCompanyId` (tenant safe), no ownership check, no status guard.
- Workflow approve: tenant-scoped instance, approver id must equal caller's Keycloak `sub`.

**D. Company A user manipulates tenant id.** Not possible by request parameters or headers. Only possible by altering the token (signature protects it) or by altering the Keycloak `companyId` user attribute. If Keycloak's user profile allows users to edit unmanaged attributes, a user could change it themselves **(verify in the realm: Keycloak 24+ user-profile "unmanaged attributes" policy and the `companyId` protocol mapper)**. `JwtDecoder` validates signature and expiry only. It does not validate issuer or audience (`NimbusJwtDecoder.withJwkSetUri(...)` with no validators).

### 16.4 Confirmed isolation defects

| ID | Defect | Reference | Impact |
|---|---|---|---|
| T1 | Chat REST by message id has no tenant or membership check: `delete`, `react`, `pin`, `edit`, `forward`, saved-message use `messageRepository.findById(messageId)` | `MessageService.java:136-180, 243, 253`, `SavedMessageService:26` | Any authenticated user (any tenant) who knows a Mongo message id can react, pin, "delete for me" or edit-path probe. Ids are ObjectIds, not secret. |
| T2 | STOMP: CONNECT with a bad or missing JWT is not rejected; no SUBSCRIBE authorization; `/ws-chat/**` is `permitAll`. `/topic/conversation.{id}` is open to any connected client. | `ChatWebSocketConfig.java:80-120`, `SecurityConfig.java:64` | Real-time message leak across conversations and tenants when a conversation id is known or guessed. |
| T3 | `ConversationService.getById/getNonMutedMemberIds/updateLastMessage` use unscoped `findById`. | `ConversationService.java:144-163` | Cross-tenant read of conversation metadata where callers do not re-check. |
| T4 | `/reminders/my/{ownerId}`, `/expenses/my/{employeeId}`, `/timesheet/logs/employee/{id}`, `/hr/assets/employee/{id}`, `/hr/offboarding/employees/{id}/tasks` take an employee id from the path with only `isAuthenticated()` or a broad authority. | controllers listed | Intra-tenant IDOR: any employee can read colleagues' expenses and reminders. Cross-tenant is still blocked by the company filter. |
| T5 | `OrgDocumentService.findActive` compares `d.getCompanyId().equals(TenantContext.requireTenantId())`. `getCompanyId()` is `UUID`, the right side is `String`, so the comparison is always false. | `OrgDocumentService.java:78-83` | Fails closed: view-url and delete of org documents always return 404. Functional bug, not a leak. |
| T6 | Scheduled jobs load entire tables with `findAll()` to discover tenants. | `OnboardingService.java:159`, `OffboardingService.java:148` | Memory and tenant-fairness issue at scale. |
| T7 | No tenant status check on any request. A suspended or cancelled tenant keeps full access. | `Tenant.java`, `TenantService.java` | Cannot enforce non-payment or abuse. |

---

## 17. Organization Hierarchy

Actual representation (all rows carry `company_id`):

| Concept | Table / entity | Link |
|---|---|---|
| Tenant / Company | `tenants` (`Tenant`) | `id` is used as `company_id` everywhere. Only name, slug, email, phone, logo. |
| Branch | `Branch` (`/hr/branches`) | HQ flag, address, city, country. |
| Department | `Department` (`/hr/departments`) | `parentDepartmentId` (tree), `headEmployeeId`. `/hr/departments/org-chart`. |
| Designation | `Designation` | title, level, grade. |
| Team | `Team`, members | `departmentId`, `leadEmployeeId`. |
| Position | `Position` | open and fill (headcount planning). |
| Employee | `Employee` | `branchId`, `departmentId`, `teamId`, `designationId`, `managerId`, `employmentStatus`, `employmentType`. IDs are plain UUID columns with no foreign keys declared in entities. |
| Reporting manager | `employees.manager_id` | One level. Used for approvals. |
| Org chart | `/hr/org-chart/tree|flat|direct-reports/{managerId}` | Built from `manager_id`. |

Assessment against the expected hierarchy:
- WorkSuite Platform > Company > Department > Employee: represented, except the platform level (no platform entity, no platform admin).
- "Company Administrator", "Managers", "Team Leaders": not first-class. A manager is any employee referenced by `manager_id`. Team leader is `Team.leadEmployeeId` and not used in approvals.
- No cross-field consistency checks (an employee's department can differ from the manager's department).
- No FK or tenant validation on referenced ids, so a client can store ids belonging to another tenant (see 16.3 A).
- A company can have only one branch/department tree. No company hierarchy (holding or subsidiaries).

---

## 18. Approval Workflow

### 18.1 Two approval mechanisms coexist

**(a) Hard-coded, per module (the ones actually used):**

| Flow | Request | Approver rule | Notification | Where decided |
|---|---|---|---|---|
| Leave | `POST /leave/requests` | Direct manager (`manager_id`) OR HR_ADMIN OR HR_MANAGER. Single level. Self-approval blocked. | Manager notified on apply. Employee notified on decision. | `LeaveRequestService.apply/approve/reject` + `EmployeeIdentityService.requireApproverFor` |
| Attendance correction | `POST /attendance/corrections` | Same rule | Manager notified | `RegularizationService` |
| Timesheet | `POST /timesheet/approvals`, `PUT /timesheet/approvals/{id}/review` | Pending list scoped: HR sees all, others see direct reports. **`review` has no approver check.** | Employee notified | `TimesheetApprovalService` |
| Expense | `POST /expenses`, `PUT /expenses/{id}/approve|reject|reimburse` | Any holder of `EXPENSE_APPROVE`; tenant-wide; `reject` skips the status guard | Employee notified | `ExpenseService` |
| Overtime | `PUT /attendance/overtime/{id}/approve` | `OVERTIME_APPROVE`-style authority | not traced | `OvertimeController` |
| Comp-off | `/leave/comp-off/{id}/approve|reject` | `LEAVE_APPROVE` or `ADMIN` | not traced | `CompOffController`, `CompOffService` |
| Leave encashment | `/leave/encashments/{id}/approve|reject|process` | `LEAVE_APPROVE` or `ADMIN` | not traced | `LeaveEncashmentController` |
| Promotion / Transfer | `POST /hr/promotions`, `/hr/transfers`; approve/reject by authority | Transfer and promotion call the workflow engine (below), and also expose direct approve endpoints. | | `PromotionService:82`, `TransferService:77` |
| Separation, probation, asset | Authority-based | | | |

**(b) Generic workflow engine** (`module-workflow`): `workflow_definitions`/`steps`, `workflow_instances`, `workflow_approvals`. Endpoints `/workflow/definitions` and `/workflow/instances/{start,approve,reject,delegate,my-approvals,entity}`.
- Configurable in principle: ordered steps, approver type enum `SPECIFIC_USER, ROLE, DIRECT_MANAGER, DEPARTMENT_HEAD, HR_MANAGER`, timeouts, escalation field.
- **Only Promotion and Transfer call `startWorkflow`.** Leave, attendance, timesheet, expense, comp-off and encashment do not use it.
- `resolveApprover` implements only `SPECIFIC_USER`. Every other type falls back to `step.approverId`, else the initiator (`WorkflowEngineService.java:202-209`, comment: "placeholder"). `ROLE`, `DIRECT_MANAGER`, `DEPARTMENT_HEAD`, `HR_MANAGER` never resolve a real person. The requester can approve their own request.
- Approver identity is the Keycloak `sub`, while other modules use the employee id. Mixed identifiers.
- `POST /workflow/instances/start` has no authorization and accepts any `entityType` and `entityId` (no check that the entity exists, belongs to the caller, or that the caller is the owner).
- `delegate` does not verify that the delegate target is in the same tenant or is an eligible approver. `escalation_days`, `timeout_hours`, `escalate_to_id` are stored but no scheduler acts on them.
- Definition CRUD requires authority `ADMIN`, which is not defined anywhere (see 13.4). GET definitions has no authorization.
- `ApprovalsPage` (frontend, 434 lines) uses `/approvals/inbox/*` (leave, attendance, timesheet, expense, overtime), which is a read aggregation per module, not the workflow engine. `WorkflowPage` manages definitions.
- Delegation: engine-only. Leave has no delegation or out-of-office routing.
- Multi-level (manager then HR) for leave: **not implemented** (single decision). To get "manager then HR" a tenant would need leave wired to the engine, which is not done.

Routing is therefore **hard-coded** for all common requests (rule in `EmployeeIdentityService.requireApproverFor`), with an unfinished configurable engine on the side.

---

## 19. Module-by-Module Status

Classification: **F** fully implemented, **P** partial, **B** backend only, **FE** frontend only, **M** placeholder/mock, **N** not implemented.

| Module | Status | Backend controllers (examples) | Tables (inferred from entities) | Frontend page | Notes |
|---|---|---|---|---|---|
| Employee / HR core | P | `EmployeeController` (`/hr/employees`) | `employees` | `EmployeesPage`, `EmployeeDetailPage` | No login provisioning, no import, no limits. |
| Organization (branch, dept, designation, team, position, org chart) | F | `Branch/Department/Designation/Team/Position/OrgChartController` | `branches`, `departments`, `designations`, `teams`, `positions` | `BranchesPage`, `DepartmentsPage`, `DesignationsPage`, `TeamsPage`, `OrgChartPage` | No positions UI observed. |
| Company profile | FE (broken) | none | `tenants` (minimal) | `CompanyPage` | Calls `/companies/{id}` (404). |
| Users / Roles / Audit UI | FE (broken) | none (`AuditAspect` writes audit rows; no read API) | `audit_logs` | `UsersPage`, `RolesPage`, `AuditPage` | All calls 404. |
| Onboarding | P | `OnboardingController` `/hr/onboarding` | `onboarding_checklist` | `OnboardingPage` | Page uses `/onboarding` (wrong path). |
| Offboarding / Separation | P | `OffboardingController`, `SeparationController` | `offboarding_checklist`, `separations` | `OffboardingPage`, `SeparationPage` | Access revocation is a stub. Page uses `/offboarding` (wrong path). |
| Probation | P | `ProbationController` | `probations` | `ProbationPage` | Page uses `/probations`, backend is `/hr/probations`. |
| Transfer / Promotion | F | `TransferController`, `PromotionController` | `transfers`, `promotions` | `TransfersPage`, `PromotionsPage` | Uses workflow engine with placeholder routing. |
| Assets, skills, documents | F | `AssetController`, `SkillController`, `OrgDocumentController`, `/me/documents` | `assets`, `skills`, `documents` | `AssetsPage`, `SkillsPage`, `DocumentsPage` | Org-document view/delete broken (T5). `POST /hr/org-documents` flagged unmatched in diff (mapping string defect). |
| Leave | F | `LeaveRequest`, `LeaveType`, `LeavePolicy`, `LeaveBalance`, `Holiday`, `CompOff`, `LeaveEncashment`, `CarryForward` | `leave_requests`, `leave_types`, `leave_balances`, `leave_balance_adjustments`, `holidays`, comp-off, encashment | `LeavePage` + workspace components | Single-level approval. |
| Attendance | F | `Attendance`, `Regularization`, `Shift`, `Roster`, `AttendancePolicy`, `Overtime` | `attendance_logs`, `attendance_regularizations`, shifts, rosters | `AttendancePage`, `OvertimePage` | |
| Timesheet | P | `TimesheetLog`, `TimesheetApproval` | `timesheet_logs`, `timesheet_approvals` | `TimesheetPage` | Review lacks authorization. |
| Expense | P | `Expense`, `ExpenseCategory` | `expenses`, `expense_categories` | `ExpensePage` | Client-supplied employeeId, no hierarchy. |
| Payroll / payslips | **M/N** | none | none | `PayrollPage`, `PayslipsPage` (11 lines, "coming soon") | Permissions seeded only. |
| Recruitment | F | `JobPosting`, `Application`, `Interview` | job/application/interview tables | `RecruitmentPage` | No public careers page, no applicant portal. |
| Performance | P | `Goal`, `Appraisal`, `Feedback`, `Okr` | goals, appraisals, feedback, OKR | `PerformancePage`, `FeedbackPage`, `OkrPage` | Enforced authorities `PERFORMANCE_*` not defined in DB seeds. |
| Projects & tasks | F | `Project`, `Task` | projects, tasks | `ProjectsPage` | |
| Helpdesk | F | `Ticket`, `TicketComment` | tickets, comments | `HelpdeskPage` | |
| Communication (announcements, calendar, reminders, notifications) | F | corresponding controllers | corresponding tables | pages | `/me/*` and notifications scoped by tenant and user. |
| Chat | P | REST (`Conversation`, `Message`, `Channel`, `Presence`, `SavedMessage`) + STOMP `/ws-chat` | MongoDB `conversations`, `messages`, `saved_messages` | `ChatPage` | Isolation defects T1 to T3. Missing endpoints: `GET /chat/channels`, `/chat/search/conversations`. |
| Workflow engine | P | `WorkflowDefinition`, `WorkflowInstance` | `workflow_definitions`, `workflow_steps`, `workflow_instances`, `workflow_approvals` | `WorkflowPage`, `ApprovalsPage` | See 18. |
| Reports / analytics | P | `HrReportController`, `ReportAnalyticsController` | read-only SQL | `ReportsPage` | Analytics endpoints have no authorization annotation. `/hr/reports/branches|departments` called by UI not found. |
| My Workspace (self-service) | F | `SelfServiceController` (`/me/*`), `MyWorkspaceService` | employees, leave, attendance, documents | `ProfilePage`, `DashboardPage`, `components/workspace/*` | Best-built area. Uses `EmployeeIdentityService`. |
| Tenant / subscription / billing / platform admin | **N** | none | `tenants` only | none | |
| Public website | FE | none | none | `HomePage`, `LegalPage`, `DemoModal` | No sign-up or lead capture backend. |

---

## 20. Authentication and JWT Workflow

Actual flow:
1. `LoginPage` posts email and password to `authApi.login` (`api/services.js:17-29`). That calls Keycloak's token endpoint directly with **grant_type=password**, `client_id` and **`client_secret` from `REACT_APP_KC_CLIENT_SECRET`** (compiled into the browser bundle). Keycloak URL is checked against an allow-list `['http://localhost:8080','https://auth.yourdomain.com']`. A real production hostname would throw at load.
2. Keycloak returns access and refresh tokens. `AuthContext.login` stores both in `localStorage` and decodes the access token client-side to extract `sub`, `companyId`, `email`, realm roles (filtering `default-roles-*`, `offline_access`, `uma_authorization`).
3. `axios` request interceptor adds `Authorization: Bearer <token>` to every call to `http://localhost:8081/api/v1` (env override `REACT_APP_API_BASE_URL`).
4. Backend: `JwtAuthFilter` decodes (JWKS from Keycloak) and sets `TenantContext`. Spring's resource-server filter validates again. Authorities from `realm_access.roles`. `@PreAuthorize` evaluates authority names.
5. Expiry: on a 401, the axios response interceptor posts to **`${API_BASE}/auth/refresh`** with `{refreshToken}` and reads `data.data.accessToken`. **That endpoint does not exist** and the real refresh helper `authApi.refresh` (Keycloak) is never called. The result is a forced logout whenever the access token expires, instead of a silent refresh.
6. Logout: `AuthContext.logout` clears `localStorage` and navigates to login. **The Keycloak session and refresh token are not revoked.** No `end_session` call.
7. Unauthorized API calls: backend 401/403 JSON via `SecurityExceptionHandler`. For missing tenant claim, 401.
8. Route protection: authenticated-only `ProtectedRoute`; nav filtering is cosmetic; an authenticated user can open any URL. Backend must protect (and often does not, see section 24).
9. WebSocket: token passed as a query parameter on the SockJS handshake and again on STOMP `CONNECT`. Query-string tokens appear in logs and proxies.

Profiles: `dev`/`docker` use Keycloak; `local` disables the OAuth2 auto-config but `SecurityConfig` still needs `issuer-uri`, so it is likely broken. There is no profile that supports a non-Keycloak login. `ARCHITECTURE.md` section 4 documents `POST /auth/login`, a Caffeine token blacklist and 24h/7d local tokens. **None of that exists.**

Other authentication facts:
- Admin password defaults are embedded as `@Value` fallbacks in `KeycloakUserService` (`keycloak.admin.password:admin123`) and in `MinioStorageService` defaults. Documented default admin credentials appear in `KEYCLOAK_SETUP.md` and `seed-keycloak-users.ps1`.
- `KeycloakUserService.createUser` sets the password as non-temporary and uses the Keycloak master-realm admin user with the password grant.

---

## 21. Subscription and Tenant Lifecycle

| Capability | Status |
|---|---|
| Company registration | Not implemented |
| Plans (free/paid), plan assignment | Not implemented |
| Employee limit | Not implemented |
| Limit exceeded behaviour | n/a |
| Tenant activation | `status`/`is_active` columns only; not read |
| Tenant suspension | `TenantService.suspendTenant` exists, unreferenced; no effect on access |
| Subscription expiry | Not implemented |
| Trial | Enum value `TRIAL` only |
| Billing, invoices, payments | Not implemented |
| Tenant offboarding / data export | Not implemented |

---

## 22. Frontend and Backend Integration

Method: extracted 348 backend route mappings and compared against `api/services.js` plus page-level `api.*` calls.

Frontend calls with no backend route (will return 404):

| Frontend call | Page |
|---|---|
| `GET/POST /users`, `GET /users/{id}`, `PUT /users/{id}/role|activate|deactivate`, `POST /users/{id}/reset-password` | `UsersPage` |
| `GET/POST /roles`, `GET /roles/{id}`, `PUT /roles/{id}/permissions`, `GET /roles/permissions` | `RolesPage`, `UsersPage` |
| `GET/PUT /companies/{id}` | `CompanyPage` |
| `GET /audit-logs`, `/audit-logs/entity/{name}`, `/audit-logs/record/{id}` | `AuditPage` |
| `GET /onboarding`, `GET /offboarding`, `GET /probations`, `POST /hr/probations` | `OnboardingPage`, `OffboardingPage`, `ProbationPage` (backend base is `/hr/...`) |
| `GET /chat/channels`, `GET /chat/search/conversations` | `ChatPage` |
| `GET /hr/reports/branches`, `/hr/reports/departments` | `ReportsPage` |
| `POST /auth/refresh` | `api/axios.js` |

Backend APIs without frontend integration (not exhaustive): workflow instance `start` and `delegate`, most `/hr/reports/analytics/*` (only partially used), `PUT /hr/positions/*`, `/hr/org-documents` upload (route-string issue), `POST /leave/carry-forward/run`.

Other observations:
- Duplicate authentication logic: JWT decoded in three places (`JwtAuthFilter`, Spring resource server, STOMP interceptor) and in two frontend places (`AuthContext`, `utils/tokenInfo.js`). `canApproveRequests()` hard-codes `HR_ADMIN` only (`tokenInfo.js:16`), which disagrees with backend rules that also allow HR_MANAGER and direct managers.
- Role handling is inconsistent: frontend nav uses `TENANT_ADMIN` that the backend does not know; the backend uses `ADMIN` that the frontend does not know.
- Error handling: central `toastError` helper exists. Pages call `.mutate` with `onError: toastError`. No global handling for 403.
- Payroll and payslip pages are placeholders. I did not audit every page for mock data, so other mock usage is not excluded.
- Token storage in `localStorage` exposes tokens to any XSS.

---

## 23. Missing or Incomplete Implementations
1. Tenant registration, provisioning, activation, suspension, status enforcement.
2. Platform super-admin console and role.
3. Company-admin bootstrap (first user, credentials, forced password change, email verification).
4. Invitation flow, bulk import, employee-to-login provisioning, account disable on exit.
5. Subscription, plans, limits, billing.
6. User, role and permission management API/UI; company profile API; audit-log read API.
7. Permission-to-role mapping that reaches the JWT (composite roles or custom authorities loader).
8. Per-company custom roles (the `Role` entity is per-company but unused).
9. Payroll.
10. Workflow engine approver resolution, escalation, timeouts, use by leave/expense/timesheet.
11. Refresh-token flow and Keycloak logout.
12. Schema migrations (Flyway disabled, V8-V16 missing, `ddl-auto: update` in all real profiles).
13. Automated tenant-isolation tests (only 3 security unit tests exist).

---

## 24. Security Vulnerabilities and Access-Control Gaps

Severity reflects current code. "Verify" means dependent on Keycloak config.

| ID | Severity | Finding | Reference | Impact |
|---|---|---|---|---|
| S1 | Critical | No tenant lifecycle or subscription enforcement. Suspended or unpaid tenants keep access. | `Tenant.java`, `TenantService` | Cannot operate as SaaS. |
| S2 | Critical | Isolation relies on a Keycloak user attribute and mapper not in the repo; no issuer/audience validation in `NimbusJwtDecoder`. | `SecurityConfig.java:112-117`, `KeycloakUserService.java:51-63` | If users can edit their `companyId` attribute, full cross-tenant access. **Verify.** |
| S3 | Critical | Chat STOMP connect not rejected on invalid JWT, no subscribe authorization, endpoint `permitAll`. | `ChatWebSocketConfig.java`, `SecurityConfig.java:64` | Unauthenticated or cross-tenant eavesdropping on chat topics given conversation ids. |
| S4 | High | Chat message operations by id lack tenant and membership checks. | `MessageService.java:136-253` | Cross-tenant tampering by id. |
| S5 | High | Authority names enforced in code are not generated by any repo code; `ADMIN`, `PERFORMANCE_*`, `SEPARATION_APPROVE` undefined. | section 14.2 | Either broad 403s or over-granting through hand-built Keycloak roles. **Verify.** |
| S6 | High | Workflow engine: requester becomes approver for non-`SPECIFIC_USER` steps; `start` unauthenticated beyond login; no entity validation. | `WorkflowEngineService.java:202-209`, `WorkflowInstanceController` | Self-approval of promotions/transfers; bogus instances. |
| S7 | High | Timesheet `review` has no approver, ownership or status check; accepts arbitrary status. | `TimesheetApprovalService.java:70-90` | Any holder of `TIMESHEET_APPROVE` can approve anyone's or their own timesheet. |
| S8 | High | Expense: employeeId taken from request body; `/expenses/my/{employeeId}` unrestricted; approve has no self-approval or hierarchy check; reject has no status guard. | `ExpenseService.java:33-91`, `ExpenseController.java:37-68` | Fraud (self-approval, claims in another employee's name), data exposure within tenant. |
| S9 | High | Offboarding does not revoke access. Resigned users keep login. | `OffboardingService.java:136-142` | Ex-employees retain access. |
| S10 | High | Secrets in the repo: `platform/frontend/.env` and `tmp_tok.txt` are tracked by git; frontend bundle holds a Keycloak client secret; `.env`, `backend.log` files exist under `platform/app`. Default admin credential fallbacks in `KeycloakUserService` and `MinioStorageService`; default seed passwords in docs/scripts. | `git ls-files`, `services.js:15`, `.env.local.example` | Secret exposure; rotate and purge from history. |
| S11 | Medium | Password grant with client secret from SPA; tokens in `localStorage`; no revocation on logout; WebSocket token in query string. | `services.js`, `storageService.js`, `ChatWebSocketConfig` | XSS token theft, long-lived sessions. Move to Authorization Code + PKCE (public client). |
| S12 | Medium | Intra-tenant IDOR on employee-id path endpoints (expenses, reminders, timesheet logs, assets, onboarding tasks). `EMPLOYEE_READ` shows all employees to managers. | see T4 | Peer data exposure. |
| S13 | Medium | Cross-tenant ids accepted in create/update requests; unscoped `findById` for names. | 16.3 A | Name leak, dangling references. |
| S14 | Medium | `ReportAnalyticsController` (17 endpoints) has no `@PreAuthorize`. Any authenticated user can read company headcount, attrition, diversity, expense, leave, performance distributions. | `ReportAnalyticsController` | Sensitive aggregate disclosure inside tenant. |
| S15 | Medium | CORS: `WebMvcConfig` allows any origin pattern with credentials in addition to the strict Security config. `PATCH` allowed in MVC but not Security config. | `WebMvcConfig.java` | Weakens origin control. |
| S16 | Medium | Unfinished or wrong configuration: Flyway off, Hibernate `update` in prod-like profiles; `spring.mail` mis-nested; `local` profile likely cannot boot. | `application*.yml` | Uncontrolled schema drift. |
| S17 | Low | `generateCode` uses max+1 (race). Scheduler `findAll()` scans. Employees' `company_id` is `updatable=false` (good). | `EmployeeService.java:118` | Duplicate codes, scale. |
| S18 | Low | Legacy `users.password_hash` column and seeded bcrypt hash for `admin@platform.com` in V4 for a default password. | `V1`, `V4` | Dormant, but dangerous if the table is ever reused. |
| S19 | Low | `org-documents` always 404 (T5). | `OrgDocumentService.java:78-83` | Functional bug. |

---

## 25. Business Workflow Gaps
- A new company cannot sign up, pay, be activated, receive an admin, or be configured without engineering help.
- HR cannot invite or provision a login for an employee. Employee records and accounts are separate and linked only by matching email.
- Company admin cannot see or manage users, roles, company profile or audit trail (UI exists, API does not).
- Leave and other approvals have exactly one level. "Manager then HR" requires engineering work.
- No payroll cycle, so Finance has expense approval and bank detail access only.
- Resignation does not end access.
- No leave type, holiday or workflow defaults for a new company, so first-day experience is empty.
- No department-head, skip-level or delegate-while-away approval.

---

## 26. Recommended Enterprise SaaS Architecture

1. **Control plane vs tenant plane.** Add a platform module (`module-platform`) with `Tenant`, `Plan`, `Subscription`, `TenantUsage`, `TenantStatusHistory`, a `PLATFORM_ADMIN` role, and APIs under `/platform/**` that are allowed only for that role. Never reuse a customer tenant as the platform tenant.
2. **Tenant gate.** One filter after JWT validation that loads the tenant (cached) and rejects `SUSPENDED/CANCELLED/expired` with 403 `TENANT_INACTIVE`. Validate issuer and audience in the JWT decoder.
3. **Registration and bootstrap.** Public `POST /public/tenants` (rate-limited, captcha, email verification) creating tenant (`TRIAL`), default org data, default leave types, default workflows, the first `COMPANY_OWNER` user (Keycloak user created through admin API with required actions `VERIFY_EMAIL`, `UPDATE_PASSWORD`), all in one saga with compensation if Keycloak fails.
4. **Identity model.** Keep one realm with a protected `companyId` attribute (managed attribute, admin-only edit) or move to realm-per-tenant or Keycloak Organizations for stronger isolation. Add a first-class `app_users` table (user id, tenant id, employee id, status) so identity does not depend on matching emails.
5. **Authorization.** Make the DB `roles`/`permissions` tables the source of truth. Load permissions per request or per token into authorities with a custom `JwtAuthenticationConverter`, scoped by tenant. Keep Keycloak roles coarse (platform admin, company owner, user). Expose `/roles`, `/users`, `/roles/permissions` with `ROLE_WRITE`/`USER_WRITE`. Seed per-tenant system roles at registration. Remove `ADMIN`, resolve `TENANT_ADMIN` vs `HR_ADMIN` with a documented hierarchy, and add scope (`SELF`, `TEAM`, `DEPARTMENT`, `COMPANY`) to each permission.
6. **Data-layer isolation.** Add Hibernate `@TenantId` (or `@Filter`) on `BaseEntity` and PostgreSQL Row-Level Security using `SET LOCAL app.tenant_id`, so a missing `company_id` predicate cannot leak. Add an ArchUnit or test rule that every repository method on tenant entities is tenant-scoped. Make cross-entity id references validated in services.
7. **Approvals.** Finish `resolveApprover` (direct manager from `manager_id`, department head, role members), put leave/expense/timesheet/comp-off/encashment on the engine with per-company definitions and default templates, add delegation/out-of-office, escalation scheduler, and self-approval prevention in the engine.
8. **Onboarding.** `Invitation` entity with random 256-bit token, SHA-256 hash stored, expiry, single-use, tenant and employee link, status. Endpoints to create, resend, revoke, accept. CSV/XLSX import job with per-row validation. Enforce plan limits transactionally on employee create and invite.
9. **Lifecycle.** Offboarding must disable the Keycloak user and revoke sessions on the last working day (implement the stub), keyed by tenant and a stored last-working-day.
10. **Frontend.** Authorization Code + PKCE with a public client; keep tokens in memory with silent refresh; implement role-aware route guards driven by a `/me/permissions` response, not hard-coded role lists; remove the client secret from the bundle.
11. **Operations.** Enable Flyway as the single schema authority (recover V8-V16 from a live DB dump), `ddl-auto: validate`, secrets from a vault or env, remove tracked secrets from history, per-tenant rate limits, tenant id in logs and metrics, per-tenant object-storage prefix enforcement in `MinioStorageService`.
12. **Tests.** Contract tests for scenarios A to D with two tenants, run in CI; a permission matrix test that asserts every endpoint has an explicit authorization annotation.

---

## 27. Priority-Wise Recommendations

**P0: before any external customer**
1. Rotate and remove tracked secrets (`tmp_tok.txt`, `platform/frontend/.env`, default admin credential fallbacks); remove the client secret from the SPA.
2. Lock the Keycloak `companyId` attribute against self-edit and validate the mapper; validate issuer and audience in the decoder.
3. Fix chat: reject STOMP CONNECT without a valid JWT, authorize SUBSCRIBE by membership and tenant, scope message and conversation lookups by tenant and membership.
4. Add `@PreAuthorize` or service checks to `WorkflowInstanceController.start`, `ReportAnalyticsController`, expense/timesheet approvals; block self-approval; remove client-supplied employee ids in expense create.
5. Tenant status gate (403 for suspended or cancelled).

**P1: to become a real SaaS**
6. Tenant registration, platform admin, plans and employee limits.
7. First-admin bootstrap and invitation flow; Keycloak provisioning from the employee screen.
8. Make DB RBAC authoritative and expose `/users`, `/roles`, `/companies`, `/audit-logs`; fix frontend path mismatches.
9. Enable Flyway and recover missing migrations.
10. Finish workflow approver resolution and move leave/expense/timesheet onto it.

**P2: hardening and quality**
11. Hibernate `@TenantId` or RLS plus tenancy tests.
12. Implement refresh and logout via Keycloak; Authorization Code + PKCE.
13. Offboarding access revocation.
14. Fix `OrgDocumentService` UUID/String comparison; employee code sequence; scheduler `findAll()`.
15. Unify CORS configuration.

**P3**
16. Payroll module, per-company custom roles, organization hierarchy extensions, bulk import.

---

## 28. Final Conclusion

WorkSuite is a capable single-realm HRMS with disciplined tenant scoping in most services and a well-designed self-service layer. It is **not yet a multi-tenant SaaS product**. Registration, activation, subscriptions, platform administration, user and role management, and invitation-based onboarding do not exist in code. The documented RBAC database is not connected to runtime authorization, and the real permission model lives in unversioned Keycloak configuration. Approval routing is hard-coded and the configurable workflow engine is unfinished. Cross-tenant data access through the main HR and leave APIs is blocked, but chat, WebSocket and a handful of approval endpoints have gaps that must be closed first.

### Answers to the "most important" questions

| Question | Current answer |
|---|---|
| Who owns the platform? | Whoever administers the Keycloak realm and the database. There is no in-product owner role. |
| Who creates a new company? | An engineer, by inserting a `tenants` row. |
| Who activates it? | Nobody. It is created `ACTIVE`, and the status is never checked. |
| Who is the first company administrator? | A Keycloak user created by hand (or the dev seeder) with realm role `HR_ADMIN` and a `companyId` attribute. |
| Who creates HR administrators? | A Keycloak administrator. |
| Who creates employees? | A user whose token has `EMPLOYEE_WRITE` creates the employee record. The login account is created separately in Keycloak. |
| Who assigns managers? | Whoever sets `managerId` when creating or updating the employee (also transfers and promotions). |
| Who grants permissions? | Keycloak administrator (realm roles). The DB role/permission tables are not used. |
| Who controls module access? | Keycloak role contents plus `@PreAuthorize`. The frontend menu filtering is cosmetic. |
| How is isolation kept? | `company_id` column on every row, tenant taken only from the JWT claim, and per-query filters written by hand. |
| How do employee, manager, HR and finance work together? | Employee submits (leave, correction, timesheet, expense); direct manager or HR decides leave and corrections; HR sees everything in the tenant; Finance approves expenses and reads bank details; there is no payroll stage yet. |

---

## Appendix A. End-to-End Business Workflow (current implementation, with gaps marked)

```
 WorkSuite engineering / Keycloak admin (manual)
        |
        |  [MANUAL] INSERT tenants row (SQL)                      <-- no registration page, no API
        |  [MANUAL] create Keycloak user + attribute companyId    <-- DevDataSeeder/ps1 for dev only
        |  [MANUAL] map companyId claim, assign realm roles       <-- config not in repo
        v
 Company A  (tenant row, status never checked, no plan, no limits)
        |
        v
 First admin logs in (HR_ADMIN)  -- no invitation, no email verification
        |
        |  [MANUAL via UI] branches, departments, designations, teams,
        |                  leave types, holidays, leave balances
        v
 HR (HR_ADMIN / HR_MANAGER)
        |  POST /hr/employees  --> employee row (PROBATION) + probation record + onboarding tasks
        |  [MANUAL] create Keycloak login for the employee (same email) + role + companyId
        v
 Employee (EMPLOYEE)  -- linked to employee row by JWT sub or email
        |
        +--> Leave apply ----------> direct manager (manager_id)  OR  HR_ADMIN/HR_MANAGER ---> decision ---> employee notified
        +--> Attendance correction -> direct manager OR HR ---------------------------------> decision ---> notified
        +--> Timesheet submit ------> (pending list: manager's reports / HR all) review [no approver check]
        +--> Expense submit --------> anyone with EXPENSE_APPROVE [tenant-wide] --> reimburse (FINANCE/HR)
        +--> Helpdesk, chat, projects, announcements, calendar, reminders
        |
 Transfers / Promotions ---> workflow engine (approver resolves to requester unless SPECIFIC_USER)
        |
 Offboarding: HR initiates -> status RESIGNED + tasks + event  --> [STUB] Keycloak disable not performed
```

## Appendix B. Technical Authentication and Authorization Flow (current implementation)

```
Browser (React SPA)
  |  1. POST {KC}/realms/vve-platform/protocol/openid-connect/token
  |     grant_type=password, client_id, client_secret(from bundle), username, password
  v
Keycloak (single realm)  --->  access_token (JWT: sub, email, companyId, realm_access.roles), refresh_token
  |
  |  2. SPA stores tokens in localStorage, decodes JWT for roles/companyId (UI only)
  |  3. axios: Authorization: Bearer <access_token>  ->  http://host:8081/api/v1/...
  v
Spring Boot  (context path /api/v1, stateless)
  |
  +-- JwtAuthFilter
  |     decode via Keycloak JWKS (signature + exp only; issuer/audience not checked)
  |     jwtAuthenticationConverter: authorities = realm_access.roles (no ROLE_ prefix)
  |     TenantContext.setTenantId(claim "companyId")      [ThreadLocal]
  |     invalid token -> swallowed, then resource-server filter returns 401
  |
  +-- SecurityFilterChain: anyRequest().authenticated()
  |
  +-- Controller
  |     @PreAuthorize("hasAnyAuthority('EMPLOYEE_WRITE')" | 'HR_ADMIN' | 'ADMIN' | isAuthenticated())
  |     @CurrentUser   -> JWT sub
  |     @CurrentEmployee -> EmployeeIdentityService: employees WHERE company_id=? AND (id=sub OR lower(email)=lower(JWT email))
  |
  +-- Service
  |     TenantContext.requireTenantId()  (missing claim -> 401)
  |     repo.findByIdAndCompanyId(id, tenant)         <-- tenant filter written per query
  |     approvals: EmployeeIdentityService.requireApproverFor(employeeId)
  |        = HR_ADMIN | HR_MANAGER | employees.manager_id == me   (self-approval blocked)
  |
  +-- PostgreSQL (shared schema, company_id column)   MongoDB (chat)   MinIO (tenant-prefixed keys)
  |
  +-- finally: TenantContext.clear()

401 -> axios interceptor -> POST /api/v1/auth/refresh (does not exist) -> forced logout (localStorage cleared; Keycloak session not revoked)

STOMP /ws-chat:  handshake permitAll, token in query string; CONNECT JWT failure is only logged;
                 no SUBSCRIBE authorization.
```

## Appendix C. Key file references

| Topic | File |
|---|---|
| JWT filter | `platform/core/core-security/src/main/java/com/platform/security/jwt/JwtAuthFilter.java` |
| Security config | `.../security/SecurityConfig.java` |
| Identity and approver rule | `.../security/EmployeeIdentityService.java` |
| Keycloak admin client | `.../security/user/KeycloakUserService.java` |
| Tenant | `platform/core/core-tenancy/src/main/java/com/platform/tenancy/{Tenant,TenantContext,TenantInterceptor,TenantService,BaseEntity}.java` |
| Employee create | `platform/modules/module-hr/.../employee/service/EmployeeService.java` |
| Leave approval | `platform/modules/module-leave/.../request/service/LeaveRequestService.java` |
| Workflow engine | `platform/modules/module-workflow/.../instance/service/WorkflowEngineService.java` |
| Chat WebSocket | `platform/modules/module-chat/.../config/ChatWebSocketConfig.java` |
| RBAC seeds | `platform/app/src/main/resources/db/migration/V4, V19, V19b` |
| Dev seeding | `platform/app/src/main/java/com/platform/seed/DevDataSeeder.java`, `platform/seed-keycloak-users.ps1`, `setup_roles.js` |
| Frontend auth | `platform/frontend/src/context/AuthContext.js`, `api/services.js`, `api/axios.js` |
| Frontend nav | `platform/frontend/src/constants/navigation.js` |

