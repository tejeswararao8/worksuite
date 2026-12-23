# WorkSuite — Complete Enterprise SaaS Gap Analysis and Dynamic Configuration Audit

**Scope:** Read-only investigation of `D:\Vinit P\VTTHRMS\worksuite\platform\`.
**Method:** Direct source reading of all key Java services, controllers, security config, migration SQL, frontend API layer, and seeder. No code was modified.
**Keycloak position:** Retained as the identity and authentication provider throughout all recommendations.

---

## Classification Key

| Label | Meaning |
|---|---|
| **A** | Already implemented and working |
| **B** | Partially implemented — exists in code but incomplete or broken |
| **C** | Completely missing — no code, no table, no endpoint |
| **D** | Implemented but architecturally incorrect |
| **E** | Recommended future improvement |

---

# SECTION 1 — KEYCLOAK INTEGRATION AUDIT

## 1.1 Existing Keycloak Architecture

**Realm:** Single realm `vve-platform` shared by all tenants. All companies, all users, all roles live in one realm.

**Client type:** Confidential client. The SPA uses `grant_type=password` with `client_id` and `client_secret` sent from the browser.

**JWT claim flow:**
```
Keycloak issues JWT
  → sub          = Keycloak user UUID (used as userId)
  → email        = user email
  → companyId    = custom user attribute mapped via a protocol mapper (NOT in repo)
  → realm_access.roles = list of realm role names assigned to the user
```

**Backend JWT validation** (`SecurityConfig.java:112-117`):
```java
NimbusJwtDecoder.withJwkSetUri(issuerUri + "/protocol/openid-connect/certs").build()
```
Only signature and expiry are validated. Issuer and audience are not validated.

**Authority extraction** (`SecurityConfig.jwtAuthenticationConverter`):
Reads `realm_access.roles`, maps each role name to a `SimpleGrantedAuthority` with no `ROLE_` prefix. So `@PreAuthorize("hasAuthority('HR_ADMIN')")` checks for the literal string `HR_ADMIN`.

**companyId claim:** Set as a Keycloak user attribute `companyId` and mapped into the JWT via a protocol mapper. This mapper configuration is **not versioned in the repository**. It must be configured manually in the Keycloak admin console.

## 1.2 Keycloak Operations — Implementation Status

| Operation | Status | File / Evidence |
|---|---|---|
| Realm configuration | **B** — single realm exists, mapper not in repo | `application-dev.yml`, `KEYCLOAK_SETUP.md` |
| Client configuration | **D** — confidential client used from SPA (wrong grant type) | `services.js:15-28` |
| User creation via Admin API | **A** — `KeycloakUserService.createUser` works | `KeycloakUserService.java:44-75` |
| User attributes (companyId) | **A** — set on create via `attributes: {companyId: [value]}` | `KeycloakUserService.java:51` |
| companyId JWT claim mapper | **C** — not in repo, must be done manually in Keycloak | no file |
| Realm roles | **A** — assigned on user create via `assignRoles` | `KeycloakUserService.java:77-110` |
| Client roles | **C** — not used anywhere | none |
| Role mapping (realm roles → Spring authorities) | **A** — `jwtAuthenticationConverter` reads `realm_access.roles` | `SecurityConfig.java:100-115` |
| JWT validation (signature + expiry) | **A** | `SecurityConfig.java:112` |
| JWT issuer validation | **C** — `NimbusJwtDecoder` built with no validators | `SecurityConfig.java:112-117` |
| JWT audience validation | **C** | same |
| User provisioning on employee create | **D** — `KeycloakUserService.createUser` exists but is called only by `DevDataSeeder`, never by `EmployeeService` | `EmployeeService.java`, `DevDataSeeder.java:309` |
| Account activation / email verification | **C** — passwords set non-temporary, no required actions set | `KeycloakUserService.java:57` |
| Email verification enforcement | **C** | none |
| Password reset via Admin API | **A** — `KeycloakUserService.resetPassword` exists | `KeycloakUserService.java:82-97` |
| Password reset exposed via API | **B** — `POST /me/change-password` works; admin reset endpoint does not exist | `PasswordChangeController` |
| MFA | **C** — not configured or enforced anywhere | none |
| Token expiration | **A** — Keycloak handles it; backend validates `exp` | Keycloak |
| Refresh token (silent refresh) | **D** — `authApi.refresh` exists in `services.js` but the axios interceptor calls a non-existent backend endpoint `/auth/refresh` instead | `axios.js`, `services.js:30-42` |
| Logout (Keycloak session revocation) | **C** — `AuthContext.logout` only clears localStorage; no `end_session` call to Keycloak | `AuthContext.js:16-20` |
| Session management | **C** — stateless backend; no session tracking; Keycloak sessions not revoked on logout | none |
| User suspension / disable | **A** — `KeycloakUserService.disableUser` exists | `KeycloakUserService.java:99-108` |
| User suspension called on offboarding | **C** — `OffboardingService.processLastWorkingDay` is an empty stub | `OffboardingService.java:136-142` |
| User deletion | **C** — no `deleteUser` method in `KeycloakUserService` | none |
| Keycloak Admin API integration | **A** — `RestTemplate`-based, password grant on master realm | `KeycloakUserService.java:112-130` |
| Keycloak event listeners | **C** — no event listener, no webhook, no Keycloak SPI | none |
| Role assignment via product UI | **C** — `UsersPage` calls `/users/{id}/role` which returns 404 | `services.js:userApi` |
| companyId attribute protection | **C** — nothing prevents a user from editing their own `companyId` attribute in Keycloak if unmanaged attributes are allowed | Keycloak realm config |

## 1.3 Source of Truth for Each Concern

| Concern | Actual Source of Truth | Correct Source of Truth |
|---|---|---|
| User identity (credentials, password) | Keycloak ✓ | Keycloak |
| User UUID | Keycloak JWT `sub` ✓ | Keycloak |
| Tenant membership (companyId) | Keycloak user attribute → JWT claim | Should be a managed/admin-only attribute in Keycloak |
| Realm roles (coarse) | Keycloak realm roles ✓ | Keycloak |
| Fine-grained permissions | DB `roles`/`permissions` tables — **but never read at runtime** | DB, loaded into JWT or per-request |
| Employee profile | PostgreSQL `employees` table ✓ | PostgreSQL |
| Employee ↔ Keycloak user link | Email match or UUID match in `EmployeeIdentityService` — fragile | Dedicated `keycloak_user_id` column on `employees` |

**Critical gap:** The `Employee` entity has no `keycloakUserId` column. The link between a Keycloak user and an employee record depends on email matching (`lower(email) = lower(JWT email)`). If emails differ or are not verified, the link breaks silently.

---

# SECTION 2 — USER LIFECYCLE MANAGEMENT

## 2.1 Complete Lifecycle — Current State

```
Step                          | Status  | Notes
─────────────────────────────────────────────────────────────────────────────
1. User registration          | C       | No self-service, no invitation
2. Identity creation          | B       | DevDataSeeder only; no product flow
3. Email verification         | C       | Not enforced in Keycloak or backend
4. Tenant assignment          | D       | Via Keycloak attribute, not in repo
5. Role assignment            | D       | Manual in Keycloak; no product API
6. Employee profile creation  | A       | POST /hr/employees works
7. Account activation         | C       | No activation step; created ACTIVE
8. Login                      | A       | Keycloak password grant
9. Permission updates         | C       | No API; manual Keycloak change
10. Account suspension        | C       | disableUser exists but never called
11. Offboarding               | B       | Tasks created; Keycloak disable is stub
```

## 2.2 Synchronization Failures

| Failure | Root Cause | Impact |
|---|---|---|
| Employee created with no Keycloak account | `EmployeeService.create` never calls `KeycloakUserService` | Employee row exists, no login possible |
| Keycloak user created with no employee row | Dev seeder creates both; production has no such flow | Login works but `/me/*` returns 404 |
| Email mismatch breaks identity link | `EmployeeIdentityService` falls back to email; Keycloak email not verified | Wrong employee record resolved |
| Resigned employee retains login | `processLastWorkingDay` is empty stub | Ex-employees keep full access |
| Role change in Keycloak not reflected in DB | DB roles/permissions never read | DB RBAC is always stale |
| No `keycloakUserId` on `Employee` | No column defined | Cannot reliably call `disableUser` on offboarding |

## 2.3 Orphaned Users and Duplicate Accounts

- **Orphaned Keycloak users:** If `EmployeeService.create` fails after a Keycloak user is created (in a future implementation), there is no compensation. No saga or rollback exists.
- **Orphaned employee rows:** An employee row with no Keycloak user is the current production state for any employee created through the UI.
- **Duplicate accounts:** No guard prevents creating two Keycloak users with the same email in different tenants (same realm). The `companyId` attribute differentiates them, but the email uniqueness constraint in Keycloak would block it at the realm level.

---

# SECTION 3 — DYNAMIC ROLE AND PERMISSION MANAGEMENT

## 3.1 Current RBAC Architecture

Two disconnected models exist simultaneously:

**Model 1 — Enforced at runtime (Keycloak realm roles):**
- Roles are global realm roles: `HR_ADMIN`, `HR_MANAGER`, `MANAGER`, `FINANCE_ADMIN`, `EMPLOYEE`
- Assigned manually in Keycloak or by `DevDataSeeder`
- Extracted from `realm_access.roles` in the JWT
- Used directly in `@PreAuthorize("hasAuthority('HR_ADMIN')")`
- **Not per-tenant.** Every company shares the same role names.

**Model 2 — Designed but dormant (DB tables):**
- `permissions` table: 99 permission records seeded in V4 + V19
- `roles` table: per-tenant (`UNIQUE(name, company_id)`), 6 roles per tenant seeded in V19
- `role_permissions` table: full matrix seeded in V19b
- `Role.java` and `Permission.java` JPA entities exist in `core-security`
- **Zero repositories, services, or controllers read these tables at runtime**
- Flyway is disabled, so even the seeds are not applied in production

## 3.2 Dynamic RBAC Capability Check

| Capability | Status | Evidence |
|---|---|---|
| Custom roles per tenant | **B** — DB schema supports it (`UNIQUE(name, company_id)`); no API | `roles` table, `Role.java` |
| Custom permissions | **C** — permissions are platform-wide, not tenant-configurable | `permissions` table |
| Module-based permissions | **B** — `permissions.module` column exists; not used at runtime | V19 SQL |
| Action-level permissions | **B** — defined in DB (e.g. `EMPLOYEE_READ`, `EMPLOYEE_WRITE`); not enforced | V19 SQL |
| Role assignment via API | **C** — no `/roles`, `/users/{id}/role` endpoint exists | `services.js` calls 404 |
| Permission revocation | **C** | none |
| Multiple roles per user | **C** — DB has `user_roles` join table but it is unused; Keycloak supports multiple realm roles | `V1__core_tables.sql` |
| Tenant-scoped roles | **B** — DB schema is correct; runtime is not | `Role.java` |
| Permission inheritance | **C** | none |
| Temporary access / expiration | **C** | none |
| Permission audit history | **C** | none |

## 3.3 The Core Problem

`@PreAuthorize` checks authority strings that come **only from Keycloak realm roles**. The DB permission names (e.g. `EMPLOYEE_WRITE`) are never in the JWT unless a Keycloak composite role or custom mapper puts them there. The `setup_roles.js` script creates permission-named realm roles and assigns them to one test user, but `DevDataSeeder` and `seed-keycloak-users.ps1` assign only the five coarse role names. Whether `EMPLOYEE_WRITE` is in any real user's token is unknown without inspecting the live Keycloak realm.

## 3.4 Recommended Dynamic RBAC Architecture

**Keep Keycloak for:** authentication, coarse platform roles (`PLATFORM_ADMIN`, `COMPANY_OWNER`, `USER`), token issuance.

**Move to DB for:** all fine-grained permissions, tenant-specific custom roles, role-permission assignments.

**Bridge mechanism — custom `JwtAuthenticationConverter`:**
```
JWT arrives with realm roles (e.g. HR_ADMIN)
    ↓
Custom converter looks up DB: roles WHERE company_id=? AND name IN (realm roles)
    ↓
Loads all permissions for those roles from role_permissions JOIN permissions
    ↓
Adds each permission name as a SimpleGrantedAuthority
    ↓
@PreAuthorize("hasAuthority('EMPLOYEE_WRITE')") now works correctly
```

This approach:
- Does not replace Keycloak
- Does not duplicate authentication
- Makes permissions tenant-scoped and DB-driven
- Allows company admins to create custom roles and assign permissions via API
- Requires one DB query per request (cacheable in Valkey with TTL ~5 min, evicted on role change)

**New tables needed:**
```sql
-- app_users: first-class link between Keycloak identity and tenant
CREATE TABLE app_users (
    id                UUID PRIMARY KEY,
    company_id        UUID NOT NULL REFERENCES tenants(id),
    keycloak_user_id  VARCHAR(255) NOT NULL UNIQUE,
    employee_id       UUID,  -- nullable until employee profile created
    email             VARCHAR(255) NOT NULL,
    status            VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at        TIMESTAMP NOT NULL,
    UNIQUE (keycloak_user_id, company_id)
);

-- user_roles: many-to-many, DB-driven
CREATE TABLE user_roles (
    user_id    UUID NOT NULL REFERENCES app_users(id),
    role_id    UUID NOT NULL REFERENCES roles(id),
    granted_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP,  -- for temporary access
    PRIMARY KEY (user_id, role_id)
);
```

---

# SECTION 4 — DYNAMIC ORGANIZATION MANAGEMENT

## 4.1 Current Organization Structure

| Entity | Table | API | Configurable per tenant | Notes |
|---|---|---|---|---|
| Tenant / Company | `tenants` | None (404) | No | Minimal fields only |
| Branch | `branches` | `/hr/branches` CRUD | **Yes** | HQ flag, address, city, country |
| Department | `departments` | `/hr/departments` CRUD | **Yes** | Parent dept (tree), head employee |
| Designation | `designations` | `/hr/designations` CRUD | **Yes** | Title, level, grade |
| Team | `teams` | `/hr/teams` CRUD | **Yes** | Dept link, lead employee |
| Position | `positions` | `/hr/positions` CRUD | **Yes** | Open/filled headcount |
| Reporting manager | `employees.manager_id` | Set on employee create/update | **Yes** | Single level only |
| Org chart | computed | `/hr/org-chart/tree|flat` | n/a | Built from `manager_id` |
| Employment type | `employees.employment_type` enum | Set on employee | **Yes** | FULL_TIME, PART_TIME, CONTRACT, INTERN |
| Employment status | `employees.employment_status` enum | Set on employee | **Yes** | ACTIVE, PROBATION, etc. |
| Working schedules / shifts | `shifts` | `/attendance/shifts` CRUD | **Yes** | Shift entity exists |
| Attendance policy | `attendance_policies` | `/attendance/policies` CRUD | **Yes** | Policy entity exists |
| Job levels | `designations.level` integer | Part of designation | **Yes** | Numeric level |

## 4.2 What Is Configurable vs Hardcoded

**Configurable (per tenant, via UI):**
- All org structure entities above
- Leave types, leave policies, holidays
- Shifts, rosters, attendance policies
- Expense categories
- Workflow definitions (partially — engine is incomplete)
- Platform config key/value pairs via `ConfigService`

**Hardcoded in Java (not configurable without code change):**
- Approval routing: `EmployeeIdentityService.requireApproverFor` — always `HR_ADMIN OR HR_MANAGER OR direct manager`. Cannot be changed per company.
- Onboarding default tasks: `OnboardingService.DEFAULT_TASKS` — hardcoded list of 10 tasks.
- Offboarding default tasks: `OffboardingService.DEFAULT_TASKS` — hardcoded list of 10 tasks.
- Employee code format: `"EMP%05d"` — not configurable.
- Probation default days: reads `ConfigService` (`hr.probation.default_days`, default 90) — **this one is configurable**.
- Leave approval levels: always single-level. Multi-level requires code change.
- Expense approval: any holder of `EXPENSE_APPROVE` tenant-wide — no hierarchy.

## 4.3 Missing Organization Features

| Feature | Status |
|---|---|
| Company profile (legal name, address, industry, logo, website) | **C** — `Tenant` has only name/slug/email/phone/logo_path; `CompanyPage` calls 404 |
| Multiple company hierarchy (holding/subsidiaries) | **C** |
| Skip-level reporting | **C** — only `manager_id` (one level) |
| Department head approval routing | **C** — `DEPARTMENT_HEAD` approver type in workflow engine is unimplemented |
| Job bands / salary grades | **C** — `designations.grade` is a string, no salary range |
| Cost centers | **C** |
| Work locations beyond branch | **B** — `employees.work_location` is a free-text string |

---

# SECTION 5 — DYNAMIC BUSINESS RULES

## 5.1 Leave Policies

| Rule | Configurable | How |
|---|---|---|
| Leave types (name, days, carry-forward, encashment) | **Yes** | `LeaveType` entity, `/leave/types` CRUD |
| Leave policies | **Yes** | `LeavePolicy` entity, `/leave/policies` CRUD |
| Holiday calendar | **Yes** | `Holiday` entity, `/leave/holidays` CRUD |
| Leave balance initialization | **Yes** | `POST /leave/balance/initialize/{employeeId}` |
| Carry-forward run | **B** | `POST /leave/carry-forward/run` exists; no frontend |
| Approval levels for leave | **No** — hardcoded single-level | `LeaveRequestService`, `EmployeeIdentityService` |
| Leave accrual rules | **C** — no accrual engine | none |
| Leave encashment rate | **C** — no rate field | none |
| Gender-specific leave (maternity/paternity) | **B** — `LeaveType.applicableGender` enum exists | `LeaveType.java` |
| Minimum notice days | **B** — `LeaveType.minNoticeDays` exists | `LeaveType.java` |

## 5.2 Attendance Policies

| Rule | Configurable | How |
|---|---|---|
| Shift definitions | **Yes** | `Shift` entity, `/attendance/shifts` CRUD |
| Shift roster assignment | **Yes** | `/attendance/roster/assign` |
| Attendance policy (grace period, etc.) | **Yes** | `AttendancePolicy` entity |
| Overtime rules | **B** — `OvertimeRequest` entity exists; approval works; rate not configurable | `OvertimeRequest.java` |
| Late arrival threshold | **C** — `isLate` flag set in seeder with hardcoded 10-min threshold | `DevDataSeeder.java` |
| Working hours per day | **C** — no configurable standard hours | none |
| Weekend definition | **C** — hardcoded Fri/Sat in seeder | `DevDataSeeder.java` |

## 5.3 Expense Policies

| Rule | Configurable | How |
|---|---|---|
| Expense categories | **Yes** | `ExpenseCategory` entity, `/expenses/categories` CRUD |
| Expense limits per category | **C** — no limit field on category | none |
| Multi-currency | **B** — `expenses.currency` column exists; no conversion | `Expense.java` |
| Receipt requirement | **C** — no `requiresReceipt` flag | none |
| Approval hierarchy | **No** — any `EXPENSE_APPROVE` holder, tenant-wide | `ExpenseService.java` |

## 5.4 Workflow / Approval Policies

| Rule | Configurable | How |
|---|---|---|
| Workflow definitions (steps, approver type) | **B** — engine exists; `DIRECT_MANAGER`, `DEPARTMENT_HEAD`, `HR_MANAGER` types unimplemented | `WorkflowEngineService.java:202-209` |
| Escalation days | **B** — field stored; no scheduler acts on it | `WorkflowDefinition.java` |
| Delegation | **B** — `delegate` endpoint exists; no tenant/eligibility check | `WorkflowEngineService.java:130-165` |
| Self-approval prevention | **A** in leave/attendance; **C** in workflow engine | `EmployeeIdentityService.requireApproverFor` |
| Out-of-office routing | **C** | none |

## 5.5 Onboarding / Offboarding Rules

| Rule | Configurable | How |
|---|---|---|
| Onboarding task templates | **C** — `OnboardingService.DEFAULT_TASKS` is a hardcoded Java list | `OnboardingService.java` |
| Offboarding task templates | **C** — `OffboardingService.DEFAULT_TASKS` is a hardcoded Java list | `OffboardingService.java` |
| Custom tasks per employee | **A** — `addTask` endpoint exists | `OnboardingController`, `OffboardingController` |
| Task assignment to department | **C** — tasks have `assignedTo` (employee UUID) but no department-based auto-assignment | none |

## 5.6 Payroll Policies

**Status: C — Not implemented.** No payroll module, no salary table, no payslip generation, no payroll cycle. Frontend shows "coming soon". Permissions are seeded but no backend exists.

## 5.7 Recommendation: Making Business Rules Configurable

The correct approach is a **policy table pattern** using the existing `platform_configs` table for simple key/value rules, and dedicated policy entities for complex rules:

```
Simple rules  → platform_configs (key/value, per tenant, cached in Valkey)
               e.g. hr.leave.approval_levels = "2"
                    hr.attendance.late_threshold_minutes = "15"
                    hr.expense.require_receipt_above = "500"

Complex rules → dedicated policy entities (already partially done for leave, attendance)
               LeavePolicy, AttendancePolicy — extend these
               Add WorkflowPolicy to replace hardcoded approval routing
```

The hardcoded `requireApproverFor` in `EmployeeIdentityService` must be replaced by a lookup against the tenant's workflow definition for the entity type being approved.

---

# SECTION 6 — TENANT LIFECYCLE

## 6.1 Current Lifecycle Status

| Stage | Status | Evidence |
|---|---|---|
| Registration (self-service) | **C** | No controller at `/api/v1/tenants/register` despite being whitelisted |
| Registration (platform admin) | **C** | No platform admin role or console |
| Email verification of company | **C** | None |
| Tenant activation | **C** | `createTenant` hardcodes `ACTIVE`; status never checked |
| Trial period | **C** | `TenantStatus.TRIAL` enum value exists; never used |
| Subscription / plan | **C** | No plan, subscription, or billing table |
| Employee limits | **C** | No limit enforcement anywhere |
| Suspension | **C** | `TenantService.suspendTenant` exists but has zero callers; status never checked on requests |
| Reactivation | **C** | No method |
| Subscription expiry | **C** | None |
| Company closure / cancellation | **C** | `TenantStatus.CANCELLED` exists; never used |
| Data retention policy | **C** | None |
| Data export (tenant offboarding) | **C** | None |
| Tenant deletion | **C** | No method |
| Default data provisioning on signup | **C** | Only `DevDataSeeder` does this; no production equivalent |

## 6.2 Missing Tenant Lifecycle — What Must Be Built

**Registration saga (atomic):**
1. Validate company name, slug, email uniqueness
2. Create `tenants` row (status = `TRIAL`)
3. Create Keycloak user for first admin (required actions: `VERIFY_EMAIL`, `UPDATE_PASSWORD`)
4. Seed default org data (one branch, default leave types, default holidays, default workflow definitions)
5. Send welcome email with login link
6. On email verification: status → `ACTIVE`
7. Compensate (delete tenant row, delete Keycloak user) if any step fails

**Tenant gate filter (must be added to `JwtAuthFilter`):**
```java
Tenant tenant = tenantService.getById(companyId);  // cached
if (tenant.getStatus() == SUSPENDED || tenant.getStatus() == CANCELLED) {
    throw new TenantException("Tenant is not active");  // → HTTP 403
}
```

**Missing tables:**
```sql
CREATE TABLE plans (id, name, max_employees, price_monthly, features_json, ...);
CREATE TABLE subscriptions (id, tenant_id, plan_id, status, start_date, end_date, ...);
CREATE TABLE tenant_usage (id, tenant_id, employee_count, storage_bytes, updated_at);
```

---

# SECTION 7 — ENTERPRISE FEATURES

## 7.1 Feature Inventory

| Feature | Status | Evidence |
|---|---|---|
| Audit logging (write) | **A** — `@Auditable` AOP writes to `audit_logs` async | `AuditAspect.java`, `AuditService.java` |
| Audit log read API | **C** — no controller; `AuditPage` calls 404 | `auditApi` in `services.js` |
| In-app notifications | **A** — `NotificationService`, `/notifications` endpoints | `NotificationService.java` |
| Email notifications | **B** — `JavaMailSender` wired; `spring.mail` mis-nested in base `application.yml` so SMTP config not applied | `application.yml` |
| File storage (MinIO) | **A** — `MinioStorageService` works; tenant-prefixed paths | `MinioStorageService.java` |
| File access authorization | **B** — path prefix is tenant-scoped on write; `load` and `getPresignedUrl` do not verify prefix ownership | `MinioStorageService.java` |
| Document expiry reminders | **A** — `DocumentExpiryScheduler` runs daily | `DocumentExpiryScheduler.java` |
| Backup and restore | **C** | None |
| API rate limiting | **C** — `CacheService.isRateLimited` exists but is not wired to any endpoint | `CacheService.java` |
| Monitoring / metrics | **B** — Actuator health/info/metrics exposed; no APM, no tenant-scoped metrics | `application.yml` |
| Feature flags | **C** — `ConfigService` could serve this purpose but no feature-flag pattern is implemented | none |
| Localization (i18n) | **B** — frontend has en/hi/ar via i18n; backend returns English strings only | `frontend/src/i18n/` |
| Multiple time zones | **C** — all dates stored as `LocalDate`/`LocalDateTime` with no timezone; no per-tenant timezone config | entities |
| Multiple currencies | **B** — `expenses.currency` column exists; no conversion or per-tenant default | `Expense.java` |
| External integrations | **C** — RabbitMQ consumers are not implemented for external systems | none |
| Data export (reports) | **A** — `ReportService` produces XLSX/CSV/PDF; HR report endpoints exist | `ReportService.java`, `HrReportController.java` |
| Privacy / data retention | **C** | None |
| Administrative access history | **B** — audit logs capture admin actions; no dedicated admin access log | `AuditLog.java` |
| Request tracing | **A** — `MdcFilter` injects `traceId`, `tenantId`, `userId` into every log line | `MdcFilter.java` |
| Structured logging | **A** — `LoggingAspect` logs every service method with timing | `LoggingAspect.java` |
| Caching | **A** — Valkey via `CacheService`; `@Cacheable` on config | `CacheService.java`, `ValkeyConfig.java` |
| Full-text search | **A** — OpenSearch `SearchService` exists; HR module indexes employees | `SearchService.java` |
| Real-time messaging | **A** — STOMP WebSocket + Valkey pub/sub | `ChatWebSocketConfig.java`, `PubSubService.java` |
| Async background jobs | **A** — RabbitMQ `MessagingService`; consumers not all implemented | `MessagingService.java` |

---

---

# SECTION 8 — SECURITY AND ACCESS CONTROL

## 8.1 Cross-Tenant Access

| Vector | Status | Evidence |
|---|---|---|
| Employee read across tenants | Blocked — `findByIdAndCompanyId` | `EmployeeService.java` |
| Leave approval across tenants | Blocked — tenant-scoped lookup + `requireApproverFor` | `LeaveRequestService.java` |
| Chat message by ID (no tenant check) | **OPEN** — `MessageService.findById` unscoped | `MessageService.java:136-253` |
| Chat conversation by ID (no tenant check) | **OPEN** — `ConversationService.getById` unscoped | `ConversationService.java:144` |
| STOMP subscribe to any topic | **OPEN** — no subscribe authorization | `ChatWebSocketConfig.java` |
| File download by path (no ownership check) | **OPEN** — `storageService.load(path)` takes raw path | `MinioStorageService.java` |
| Workflow instance start (no entity ownership) | **OPEN** — accepts any entityType/entityId | `WorkflowInstanceController` |
| Referenced IDs in create requests (dept, manager) | **OPEN** — not validated to belong to caller's tenant | `EmployeeService.create` |

## 8.2 Privilege Escalation

| Vector | Status |
|---|---|
| Keycloak `companyId` attribute self-edit | **Unknown** — depends on Keycloak realm user-profile policy (not in repo). If unmanaged attributes are allowed, a user can change their own tenant. |
| JWT issuer not validated | **OPEN** — a token from another realm with the same JWKS URI structure could be accepted |
| `ADMIN` role enforced but never defined | **OPEN** — whoever gets a realm role named `ADMIN` gets workflow definition CRUD and several approval endpoints |
| `TENANT_ADMIN` in frontend nav, not in backend | Inconsistency — frontend shows menu items; backend has no check |

## 8.3 Self-Approval

| Flow | Self-approval blocked? |
|---|---|
| Leave | Yes — `requireApproverFor` checks `me.equals(employeeId)` |
| Attendance correction | Yes — same check |
| Expense | No — any `EXPENSE_APPROVE` holder including the submitter |
| Timesheet | No — `review` has no approver check at all |
| Workflow engine | No — `DIRECT_MANAGER` falls back to `initiatedBy` (the requester) |
| Comp-off | Not traced — `LEAVE_APPROVE or ADMIN` only |

## 8.4 WebSocket Authorization

| Check | Status |
|---|---|
| STOMP CONNECT rejected on invalid JWT | No — `JwtChannelInterceptor` logs a warning and returns the message unchanged |
| STOMP CONNECT rejected on missing JWT | No — falls through with no authentication set |
| SUBSCRIBE authorization by conversation membership | No — no interceptor checks membership |
| `/ws-chat/**` in `SecurityConfig.PUBLIC_URLS` | Yes — explicitly `permitAll` |
| Token passed as query string (visible in logs) | Yes — `JwtHandshakeInterceptor` reads `?token=` |

## 8.5 API Authorization Gaps

| Endpoint group | Issue |
|---|---|
| `GET /hr/reports/analytics/*` (17 endpoints) | No `@PreAuthorize` — any authenticated user reads company-wide analytics |
| `POST /workflow/instances/start` | No authorization beyond `isAuthenticated()` |
| `PUT /timesheet/approvals/{id}/review` | No approver identity check |
| `GET /expenses/my/{employeeId}` | Path param `employeeId` not verified to match caller |
| `GET /reminders/my/{ownerId}` | Path param `ownerId` not verified to match caller |
| `GET /timesheet/logs/employee/{id}` | No ownership check |
| `GET /hr/assets/employee/{id}` | No ownership check |

## 8.6 Secrets in Repository

| Secret | Location | Action Required |
|---|---|---|
| Keycloak client secret | `platform/frontend/.env` tracked in git | Rotate, add to `.gitignore`, purge from git history |
| Access token | `platform/app/tmp_tok.txt` tracked in git | Delete, purge from git history |
| Default admin password fallback `admin123` | `KeycloakUserService.java:35` `@Value` default | Remove default; require env var |
| Default MinIO credentials | `application.yml` defaults | Remove defaults; require env var |
| Seed passwords in log output | `DevDataSeeder.printAccountSummary` logs passwords | Remove password from log output |
| BCrypt hash of `Admin@1234` | `V4__seed_data.sql` | Acceptable in dev seed; ensure not in production DB |

---

# SECTION 9 — DATABASE IMPROVEMENTS

## 9.1 Schema Management

| Issue | Current State | Recommendation |
|---|---|---|
| Flyway disabled | `flyway.enabled: false` in all profiles | Enable Flyway; set `ddl-auto: validate` |
| Missing migrations V8–V16 | Not in repo | Recover from live DB dump using `flyway repair` |
| `ddl-auto: update` in dev and docker profiles | Schema drifts silently | `validate` in all non-local profiles |
| `spring.mail` mis-nested under `minio:` in base `application.yml` | SMTP never configured from base | Fix YAML indentation |

## 9.2 Missing Columns

| Table | Missing Column | Purpose |
|---|---|---|
| `employees` | `keycloak_user_id VARCHAR(255) UNIQUE` | Reliable link to Keycloak; needed for `disableUser` on offboarding |
| `employees` | `last_working_day DATE` | Required for offboarding scheduler |
| `tenants` | `legal_name`, `address`, `city`, `country`, `industry`, `website`, `timezone`, `currency` | Company profile page |
| `tenants` | `plan_id UUID`, `subscription_status VARCHAR(50)` | Subscription enforcement |
| `workflow_definitions` | `timeout_hours INT` | Escalation scheduler |
| `workflow_steps` | `due_at TIMESTAMP` | Per-step deadline |

## 9.3 Missing Tables

```sql
-- Platform control plane
CREATE TABLE plans (
    id UUID PRIMARY KEY, name VARCHAR(100), max_employees INT,
    price_monthly DECIMAL(10,2), features_json TEXT,
    is_active BOOLEAN DEFAULT TRUE, created_at TIMESTAMP
);

CREATE TABLE subscriptions (
    id UUID PRIMARY KEY, tenant_id UUID REFERENCES tenants(id),
    plan_id UUID REFERENCES plans(id), status VARCHAR(50),
    start_date DATE, end_date DATE, trial_end_date DATE,
    created_at TIMESTAMP
);

-- First-class user identity link
CREATE TABLE app_users (
    id UUID PRIMARY KEY, company_id UUID REFERENCES tenants(id),
    keycloak_user_id VARCHAR(255) NOT NULL UNIQUE,
    employee_id UUID, email VARCHAR(255) NOT NULL,
    status VARCHAR(50) DEFAULT 'ACTIVE', created_at TIMESTAMP
);

-- Invitation flow
CREATE TABLE invitations (
    id UUID PRIMARY KEY, company_id UUID REFERENCES tenants(id),
    email VARCHAR(255) NOT NULL, token_hash VARCHAR(255) NOT NULL UNIQUE,
    role_name VARCHAR(100), expires_at TIMESTAMP,
    accepted_at TIMESTAMP, created_by VARCHAR(255), created_at TIMESTAMP
);

-- Tenant status history
CREATE TABLE tenant_status_history (
    id UUID PRIMARY KEY, tenant_id UUID REFERENCES tenants(id),
    old_status VARCHAR(50), new_status VARCHAR(50),
    reason TEXT, changed_by VARCHAR(255), changed_at TIMESTAMP
);

-- Onboarding / offboarding task templates (replaces hardcoded Java lists)
CREATE TABLE task_templates (
    id UUID PRIMARY KEY, company_id UUID REFERENCES tenants(id),
    template_type VARCHAR(50) NOT NULL, -- ONBOARDING / OFFBOARDING
    task_name VARCHAR(255) NOT NULL, description TEXT,
    responsible_department VARCHAR(100), due_day_offset INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE, created_at TIMESTAMP
);
```

## 9.4 Referential Integrity

All foreign key relationships between `employees` and `departments`, `branches`, `designations`, `teams` are plain UUID columns with no FK constraints declared in JPA entities. Cross-tenant ID references are possible. Recommendation: add service-layer validation (`requireEmployeeInTenant` pattern already exists — extend to all referenced IDs) and optionally add DB-level FK constraints within the same tenant.

## 9.5 Tenant Isolation at DB Layer

Current isolation is convention-only (every query must include `company_id`). Recommended additions:

- **Hibernate `@TenantId`** (Hibernate 6+): annotate `BaseEntity.companyId` with `@TenantId` and configure a `CurrentTenantIdentifierResolver` that reads `TenantContext`. This makes Hibernate automatically add `WHERE company_id = ?` to every query.
- **PostgreSQL Row-Level Security** (optional, stronger): `ALTER TABLE employees ENABLE ROW LEVEL SECURITY; CREATE POLICY tenant_isolation ON employees USING (company_id = current_setting('app.tenant_id')::uuid);` Set via `SET LOCAL app.tenant_id = ?` at the start of each transaction.

---

# SECTION 10 — API IMPROVEMENTS

## 10.1 Missing Controllers (Frontend Calls That Return 404)

| Frontend Call | Required Controller | Priority |
|---|---|---|
| `GET/PUT /companies/{id}` | `CompanyController` | P1 |
| `GET/POST /users`, `PUT /users/{id}/role|activate|deactivate` | `UserManagementController` | P1 |
| `GET/POST /roles`, `PUT /roles/{id}/permissions` | `RoleController` | P1 |
| `GET /audit-logs`, `/audit-logs/entity/{name}` | `AuditLogController` | P1 |
| `POST /auth/refresh` | Fix axios interceptor to call Keycloak directly | P0 |
| `GET /chat/channels` | `ChannelController` (may exist — not traced) | P1 |
| `GET /chat/search/conversations` | `ChatSearchController` | P2 |
| `GET /hr/reports/branches`, `/hr/reports/departments` | Add to `HrReportController` | P2 |

## 10.2 Path Mismatches (Frontend Uses Wrong Base Path)

| Frontend Path | Actual Backend Path |
|---|---|
| `GET /onboarding` | `GET /hr/onboarding/employee/{empId}` |
| `GET /offboarding` | `GET /hr/offboarding/employee/{empId}` |
| `GET /probations` | `GET /hr/probations/employee/{empId}` |
| `POST /hr/probations` | `POST /hr/probations` (may match — verify) |

## 10.3 Authorization Annotations to Add

Every endpoint must have an explicit `@PreAuthorize`. The following currently have none:

- All 17 `ReportAnalyticsController` endpoints → add `@PreAuthorize("hasAnyAuthority('HR_ADMIN','HR_MANAGER','HR_REPORT_EXPORT')")`
- `WorkflowInstanceController.start` → add ownership check + `@PreAuthorize("isAuthenticated()")`
- `TimesheetApprovalService.review` → add approver identity check
- `ExpenseController` self-service endpoints → validate `employeeId` matches caller

## 10.4 New APIs Required for SaaS

```
POST   /public/tenants/register          — self-service company registration
POST   /public/tenants/verify-email      — email verification token
POST   /platform/tenants/{id}/activate   — platform admin activates tenant
POST   /platform/tenants/{id}/suspend    — platform admin suspends tenant
GET    /platform/tenants                 — platform admin lists all tenants
POST   /companies/{id}/invite            — invite a user by email
GET    /companies/{id}/invitations       — list pending invitations
DELETE /companies/{id}/invitations/{id}  — revoke invitation
GET    /me/permissions                   — returns current user's permission list (for frontend guards)
POST   /users/{id}/provision-keycloak    — create Keycloak account for existing employee
```

---

# SECTION 11 — FRONTEND IMPROVEMENTS

## 11.1 Authentication

| Issue | Recommendation | Priority |
|---|---|---|
| Password grant with client secret from SPA | Switch to Authorization Code + PKCE with a public client (no client secret) | P0 |
| Tokens stored in `localStorage` (XSS risk) | Store access token in memory; refresh token in `httpOnly` cookie | P0 |
| Keycloak session not revoked on logout | Call Keycloak `end_session` endpoint on logout | P0 |
| Token refresh calls non-existent `/auth/refresh` | Fix axios interceptor to call `authApi.refresh` (Keycloak token endpoint) directly | P0 |
| Keycloak URL allowlist hardcodes `https://auth.yourdomain.com` | Make configurable via env var | P1 |

## 11.2 Authorization

| Issue | Recommendation | Priority |
|---|---|---|
| `ProtectedRoute` checks only `isAuthenticated` | Add role/permission-aware route guards driven by `GET /me/permissions` response | P1 |
| Frontend nav filtering is cosmetic only | Backend must enforce; frontend guards are UX only — acceptable if backend is fixed | P2 |
| `canApproveRequests()` in `tokenInfo.js` hardcodes `HR_ADMIN` only | Update to match backend logic (HR_ADMIN, HR_MANAGER, MANAGER) | P1 |
| `TENANT_ADMIN` in nav but not in backend | Align role names across frontend and backend | P1 |
| `ADMIN` in backend but not in frontend | Define and document this role | P1 |

## 11.3 Missing Pages / Broken Pages

| Page | Issue | Fix |
|---|---|---|
| `CompanyPage` | Calls `/companies/{id}` (404) | Build `CompanyController` |
| `UsersPage` | All calls 404 | Build `UserManagementController` |
| `RolesPage` | All calls 404 | Build `RoleController` |
| `AuditPage` | All calls 404 | Build `AuditLogController` |
| `OnboardingPage` | Wrong API path | Fix to `/hr/onboarding/employee/{empId}` |
| `OffboardingPage` | Wrong API path | Fix to `/hr/offboarding/employee/{empId}` |
| `ProbationPage` | Wrong API path | Fix to `/hr/probations/employee/{empId}` |
| `PayrollPage` | Placeholder "coming soon" | Build payroll module |

---

# SECTION 12 — IMPLEMENTATION ROADMAP

## P0 — Before Any External Customer (Security Blockers)

| # | Task | Files to Change |
|---|---|---|
| 1 | Rotate and remove tracked secrets; add `.env` to `.gitignore`; purge from git history | `frontend/.env`, `app/tmp_tok.txt` |
| 2 | Fix axios token refresh to call Keycloak directly (not `/auth/refresh`) | `frontend/src/api/axios.js` |
| 3 | Add Keycloak `end_session` call on logout | `frontend/src/context/AuthContext.js` |
| 4 | Fix STOMP CONNECT: reject message when JWT is missing or invalid | `ChatWebSocketConfig.java` |
| 5 | Add tenant/membership check to all chat message operations by ID | `MessageService.java` |
| 6 | Add `@PreAuthorize` to all 17 `ReportAnalyticsController` endpoints | `ReportAnalyticsController.java` |
| 7 | Add self-approval check and approver identity check to expense and timesheet | `ExpenseService.java`, `TimesheetApprovalService.java` |
| 8 | Add tenant status gate to `JwtAuthFilter` (reject SUSPENDED/CANCELLED) | `JwtAuthFilter.java` |
| 9 | Add JWT issuer and audience validation to `NimbusJwtDecoder` | `SecurityConfig.java` |
| 10 | Lock Keycloak `companyId` attribute as managed/admin-only in realm config | Keycloak admin console |

## P1 — To Become a Real SaaS Product

| # | Task | New Files / Changed Files |
|---|---|---|
| 11 | Add `keycloak_user_id` and `last_working_day` columns to `employees` | New migration V20 |
| 12 | Call `KeycloakUserService.createUser` from `EmployeeService.create` | `EmployeeService.java` |
| 13 | Implement `OffboardingService.processLastWorkingDay` to call `disableUser` | `OffboardingService.java` |
| 14 | Build `TenantRegistrationController` with full registration saga | New controller + service |
| 15 | Build `CompanyController` (`GET/PUT /companies/{id}`) | New controller |
| 16 | Build `UserManagementController` (list, role change, activate, deactivate) | New controller |
| 17 | Build `RoleController` (CRUD roles, assign permissions) | New controller |
| 18 | Build `AuditLogController` (read audit logs) | New controller |
| 19 | Wire DB RBAC: custom `JwtAuthenticationConverter` loads permissions from DB | `SecurityConfig.java` + new `PermissionLoader` |
| 20 | Enable Flyway; recover missing migrations V8–V16 from live DB | `application*.yml`, new migration files |
| 21 | Add `plans`, `subscriptions`, `app_users`, `invitations` tables | New migration |
| 22 | Build invitation flow (`POST /companies/{id}/invite`, accept endpoint) | New controller + service |
| 23 | Fix frontend path mismatches for onboarding, offboarding, probation | `frontend/src/api/services.js` |
| 24 | Add `GET /me/permissions` endpoint; use it for frontend route guards | New endpoint + frontend guards |

## P2 — Hardening and Quality

| # | Task |
|---|---|
| 25 | Implement workflow `resolveApprover` for `DIRECT_MANAGER`, `DEPARTMENT_HEAD`, `HR_MANAGER` |
| 26 | Move leave, expense, timesheet approvals onto the workflow engine |
| 27 | Add escalation scheduler for workflow steps with `due_at` |
| 28 | Replace hardcoded onboarding/offboarding task lists with `task_templates` table |
| 29 | Fix `OrgDocumentService` UUID/String comparison bug |
| 30 | Fix employee code generation race condition (use DB sequence) |
| 31 | Fix `spring.mail` YAML indentation in base `application.yml` |
| 32 | Add Hibernate `@TenantId` to `BaseEntity` |
| 33 | Add tenant-isolation integration tests (two-tenant scenarios A–D) |
| 34 | Unify CORS: remove `WebMvcConfig` wildcard; keep only `SecurityConfig` CORS |
| 35 | Switch SPA to Authorization Code + PKCE public client |

## P3 — Future Enhancements

| # | Task |
|---|---|
| 36 | Build payroll module |
| 37 | Per-company custom roles via product UI |
| 38 | Per-tenant timezone and currency configuration |
| 39 | Bulk employee import (CSV/XLSX) |
| 40 | Multi-level leave approval via workflow engine |
| 41 | Subscription billing integration |
| 42 | Platform super-admin console |
| 43 | Keycloak Organizations (for stronger realm-level tenant isolation) |
| 44 | PostgreSQL Row-Level Security |

---

# SECTION 13 — SUMMARY FINDINGS TABLE

| ID | Category | Finding | Severity | Priority |
|---|---|---|---|---|
| F01 | Security | Keycloak client secret in browser bundle and tracked in git | Critical | P0 |
| F02 | Security | STOMP CONNECT not rejected on invalid/missing JWT | Critical | P0 |
| F03 | Security | Chat message operations have no tenant or membership check | High | P0 |
| F04 | Security | JWT issuer and audience not validated | High | P0 |
| F05 | Security | Tenant status never checked — suspended tenants keep access | High | P0 |
| F06 | Security | Workflow engine: requester becomes their own approver | High | P1 |
| F07 | Security | Expense self-approval possible; employeeId from request body | High | P0 |
| F08 | Security | Timesheet review has no approver or ownership check | High | P0 |
| F09 | Security | 17 analytics endpoints have no authorization annotation | High | P0 |
| F10 | Security | Offboarding does not revoke Keycloak access | High | P1 |
| F11 | Security | `companyId` attribute in Keycloak may be user-editable | High | P0 |
| F12 | Architecture | DB RBAC (roles/permissions) never read at runtime | Critical | P1 |
| F13 | Architecture | No `keycloakUserId` column on `employees` — link by email only | High | P1 |
| F14 | Architecture | `EmployeeService.create` never creates a Keycloak account | High | P1 |
| F15 | Architecture | Flyway disabled; schema managed by `ddl-auto: update` | High | P1 |
| F16 | Architecture | Single Keycloak realm for all tenants — roles are global | Medium | P3 |
| F17 | Lifecycle | No tenant registration, activation, or suspension enforcement | Critical | P1 |
| F18 | Lifecycle | No invitation flow; no employee-to-login provisioning | High | P1 |
| F19 | Lifecycle | No subscription, plan, or employee limit enforcement | High | P1 |
| F20 | Lifecycle | No platform super-admin role or console | High | P1 |
| F21 | Functionality | Company profile API does not exist (frontend calls 404) | High | P1 |
| F22 | Functionality | User/role management API does not exist (frontend calls 404) | High | P1 |
| F23 | Functionality | Audit log read API does not exist (frontend calls 404) | Medium | P1 |
| F24 | Functionality | Token refresh calls non-existent backend endpoint | High | P0 |
| F25 | Functionality | Keycloak session not revoked on logout | Medium | P0 |
| F26 | Functionality | Onboarding/offboarding/probation frontend uses wrong API paths | Medium | P1 |
| F27 | Functionality | Workflow approver types DIRECT_MANAGER/DEPT_HEAD/HR_MANAGER unimplemented | High | P2 |
| F28 | Functionality | Hardcoded onboarding/offboarding task templates | Medium | P2 |
| F29 | Functionality | No payroll module | High | P3 |
| F30 | Quality | `OrgDocumentService` UUID/String comparison always false | Medium | P2 |
| F31 | Quality | Employee code generation has race condition | Low | P2 |
| F32 | Quality | `spring.mail` mis-nested in base `application.yml` | Medium | P1 |
| F33 | Quality | `ADMIN` role enforced in 11 endpoints but defined nowhere | High | P1 |
| F34 | Quality | `PERFORMANCE_*` authorities enforced but not in any seed | High | P1 |
| F35 | Quality | CORS: `WebMvcConfig` allows `*` with credentials alongside strict Security config | Medium | P2 |

---

# SECTION 14 — ARCHITECTURE DIAGRAMS

## 14.1 Current Keycloak and WorkSuite Integration

```
Browser (React SPA)
  │
  │  1. POST /realms/vve-platform/protocol/openid-connect/token
  │     grant_type=password, client_id, client_secret (IN BROWSER BUNDLE)
  ▼
Keycloak (single realm: vve-platform)
  │  Issues JWT:
  │    sub        = keycloak-user-uuid
  │    email      = user@company.com
  │    companyId  = tenant-uuid  ← custom attribute, mapper NOT in repo
  │    realm_access.roles = [HR_ADMIN]
  ▼
Browser stores tokens in localStorage
  │
  │  2. Authorization: Bearer <access_token>  →  :8081/api/v1/...
  ▼
Spring Boot (stateless, context-path /api/v1)
  │
  ├─ JwtAuthFilter
  │    decode via JWKS (signature + exp only)
  │    TenantContext.setTenantId(claim "companyId")
  │    SecurityContext ← JwtAuthenticationToken(realm roles as authorities)
  │
  ├─ SecurityFilterChain: anyRequest().authenticated()
  │
  ├─ Controller: @PreAuthorize("hasAuthority('HR_ADMIN')")
  │
  ├─ Service: TenantContext.requireTenantId()
  │           repo.findByIdAndCompanyId(id, tenant)
  │
  └─ PostgreSQL (shared schema, company_id column)
       MongoDB (chat, no tenant filter)
       MinIO (tenant-prefixed object keys)

DB tables roles/permissions/role_permissions: SEEDED BUT NEVER READ
```

## 14.2 Recommended Architecture (Target State)

```
Browser (React SPA)
  │
  │  Authorization Code + PKCE (public client, no secret in browser)
  ▼
Keycloak (single realm, companyId as managed attribute)
  │  JWT: sub, email, companyId, realm_access.roles=[HR_ADMIN]
  ▼
Spring Boot
  │
  ├─ JwtAuthFilter
  │    + validate issuer and audience
  │    + load tenant, check status (ACTIVE only)
  │    TenantContext.setTenantId(companyId)
  │
  ├─ Custom JwtAuthenticationConverter
  │    realm roles → DB lookup → permissions for this tenant
  │    e.g. HR_ADMIN → [EMPLOYEE_READ, EMPLOYEE_WRITE, LEAVE_APPROVE, ...]
  │    cached in Valkey (key: companyId:roleName, TTL 5min)
  │    SecurityContext now has fine-grained permission authorities
  │
  ├─ Controller: @PreAuthorize("hasAuthority('EMPLOYEE_WRITE')")
  │              now works correctly for all tenants
  │
  ├─ Service: same tenant-scoped queries
  │
  └─ PostgreSQL
       app_users table: keycloak_user_id → employee_id link
       roles/permissions: NOW READ at runtime
       Hibernate @TenantId: automatic company_id filter
```

## 14.3 Complete User Lifecycle (Target State)

```
Company Registration
  POST /public/tenants/register
    → create tenants row (TRIAL)
    → create Keycloak user (required_actions: VERIFY_EMAIL, UPDATE_PASSWORD)
    → create app_users row
    → seed default org data (branch, leave types, holidays, workflow defs)
    → send verification email
    ↓
Email Verification
  GET /public/tenants/verify-email?token=...
    → tenant status → ACTIVE
    ↓
First Login (Company Owner)
  Keycloak forces password change + email verification
    ↓
Invite Employee
  POST /companies/{id}/invite  {email, role}
    → create invitations row (token_hash, expires_at)
    → send invitation email
    ↓
Employee Accepts Invitation
  POST /public/invitations/accept  {token, password}
    → create Keycloak user (companyId attribute set)
    → create app_users row
    → link to employee row (if exists) or create employee row
    → assign role in Keycloak
    ↓
Active Employee
  Login → JWT → all APIs scoped to tenant
    ↓
Offboarding
  POST /hr/offboarding/employee/{id}/initiate
    → employee.status = RESIGNED
    → employee.last_working_day = date
    → create offboarding tasks
    ↓
  Scheduler (daily 9am): processLastWorkingDay()
    → keycloakUserService.disableUser(employee.keycloakUserId)
    → keycloakUserService.revokeAllSessions(employee.keycloakUserId)
    → app_users.status = INACTIVE
```

---

*End of WorkSuite SaaS Gap Analysis and Dynamic Configuration Audit.*
*Report generated by static code analysis. No source files were modified.*
