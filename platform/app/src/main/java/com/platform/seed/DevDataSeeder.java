package com.platform.seed;

import com.platform.attendance.attendance.entity.AttendanceLog;
import com.platform.attendance.attendance.entity.AttendanceLog.AttendanceSource;
import com.platform.attendance.attendance.entity.AttendanceLog.AttendanceStatus;
import com.platform.attendance.attendance.repository.AttendanceLogRepository;
import com.platform.hr.branch.entity.Branch;
import com.platform.hr.branch.repository.BranchRepository;
import com.platform.hr.department.entity.Department;
import com.platform.hr.department.repository.DepartmentRepository;
import com.platform.hr.designation.entity.Designation;
import com.platform.hr.designation.repository.DesignationRepository;
import com.platform.hr.employee.entity.Employee;
import com.platform.hr.employee.entity.Employee.EmploymentStatus;
import com.platform.hr.employee.entity.Employee.EmploymentType;
import com.platform.hr.employee.entity.Employee.Gender;
import com.platform.hr.employee.repository.EmployeeRepository;
import com.platform.hr.team.entity.Team;
import com.platform.hr.team.repository.TeamRepository;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.holiday.entity.Holiday;
import com.platform.leave.holiday.entity.Holiday.HolidayType;
import com.platform.leave.holiday.repository.HolidayRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.leave.request.entity.LeaveRequest;
import com.platform.leave.request.entity.LeaveRequest.LeaveStatus;
import com.platform.leave.request.repository.LeaveRequestRepository;
import com.platform.security.user.KeycloakUserService;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Development-only test data seeder.
 *
 * Active only when spring.profiles.active=dev.
 * Fully idempotent — re-running never creates duplicates.
 * Seeds two tenants: Platform Admin (00...001) and Acme Corp (00...002).
 * Creates Keycloak users for every test account (gracefully skips if KC unavailable).
 * Never touches production data.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
@PropertySource(value = "classpath:dev-seed.properties", ignoreResourceNotFound = true)
public class DevDataSeeder implements CommandLineRunner {

    // ── Fixed tenant IDs (match V4 + V18 migrations) ─────────────────────────
    private static final UUID TENANT_PLATFORM = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID TENANT_ACME     = UUID.fromString("00000000-0000-0000-0000-000000000002");

    // ── Credentials loaded from dev-seed.properties ───────────────────────────
    @Value("${seed.password.admin:Admin@1234}")     private String pwAdmin;
    @Value("${seed.password.hr:HrAdmin@1234}")      private String pwHr;
    @Value("${seed.password.manager:Manager@1234}") private String pwManager;
    @Value("${seed.password.employee:Employee@1234}") private String pwEmployee;

    // ── Repositories ──────────────────────────────────────────────────────────
    private final BranchRepository        branchRepo;
    private final DepartmentRepository    deptRepo;
    private final DesignationRepository   desigRepo;
    private final TeamRepository          teamRepo;
    private final EmployeeRepository      employeeRepo;
    private final LeaveTypeRepository     leaveTypeRepo;
    private final LeaveBalanceRepository  leaveBalanceRepo;
    private final LeaveRequestRepository  leaveRequestRepo;
    private final HolidayRepository       holidayRepo;
    private final AttendanceLogRepository attendanceRepo;
    private final KeycloakUserService     keycloakUserService;

    private int created = 0;
    private int skipped = 0;

    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public void run(String... args) {
        log.info("╔══════════════════════════════════════════════════════╗");
        log.info("║         DEV DATA SEEDER — starting                  ║");
        log.info("╚══════════════════════════════════════════════════════╝");
        try {
            seedTenant(TENANT_PLATFORM, "platform");
            seedTenant(TENANT_ACME,     "acme-corp");
        } finally {
            TenantContext.clear();
        }
        log.info("╔══════════════════════════════════════════════════════╗");
        log.info("║  SEED COMPLETE  created={}  skipped={}              ║", created, skipped);
        log.info("╚══════════════════════════════════════════════════════╝");
        printAccountSummary();
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void seedTenant(UUID tenantId, String slug) {
        log.info("── Seeding tenant: {} ──────────────────────────────────", slug);
        TenantContext.setTenantId(tenantId.toString());

        // 1. Org structure
        Branch hq      = seedBranch(tenantId, "Head Office",      "HQ",  "123 Business Bay", "Dubai",     "AE", true);
        Branch branch2 = seedBranch(tenantId, "Abu Dhabi Office", "AUH", "456 Corniche Rd",  "Abu Dhabi", "AE", false);

        Department engineering = seedDept(tenantId, "Engineering",     "ENG", null);
        Department hr          = seedDept(tenantId, "Human Resources", "HR",  null);
        Department finance     = seedDept(tenantId, "Finance",         "FIN", null);

        Designation cto       = seedDesig(tenantId, "Chief Technology Officer", 1, "C");
        Designation hrDir     = seedDesig(tenantId, "HR Director",              2, "D");
        Designation seniorEng = seedDesig(tenantId, "Senior Engineer",          4, "L4");
        Designation juniorEng = seedDesig(tenantId, "Junior Engineer",          6, "L6");
        Designation analyst   = seedDesig(tenantId, "Business Analyst",         5, "L5");
        Designation intern    = seedDesig(tenantId, "Intern",                   8, "L8");

        // 2. Employees — managers first so foreign keys resolve
        Employee adminEmp = seedEmployee(tenantId, slug + "-admin@worksuite.test",
                "Alex", "Admin", "EMP-001",
                hq.getId(), engineering.getId(), null, cto.getId(), null,
                EmploymentStatus.ACTIVE, EmploymentType.FULL_TIME,
                LocalDate.of(2022, 1, 15), Gender.MALE,
                List.of("HR_ADMIN"), pwAdmin);

        Employee hrEmp = seedEmployee(tenantId, slug + "-hr@worksuite.test",
                "Hannah", "HR", "EMP-002",
                hq.getId(), hr.getId(), null, hrDir.getId(), adminEmp.getId(),
                EmploymentStatus.ACTIVE, EmploymentType.FULL_TIME,
                LocalDate.of(2022, 3, 1), Gender.FEMALE,
                List.of("HR_MANAGER"), pwHr);

        Employee managerEmp = seedEmployee(tenantId, slug + "-manager@worksuite.test",
                "Mike", "Manager", "EMP-003",
                hq.getId(), engineering.getId(), null, seniorEng.getId(), adminEmp.getId(),
                EmploymentStatus.ACTIVE, EmploymentType.FULL_TIME,
                LocalDate.of(2022, 6, 1), Gender.MALE,
                List.of("MANAGER"), pwManager);

        Employee emp1 = seedEmployee(tenantId, slug + "-emp1@worksuite.test",
                "Emma", "Engineer", "EMP-004",
                hq.getId(), engineering.getId(), null, juniorEng.getId(), managerEmp.getId(),
                EmploymentStatus.ACTIVE, EmploymentType.FULL_TIME,
                LocalDate.of(2023, 1, 10), Gender.FEMALE,
                List.of("EMPLOYEE"), pwEmployee);

        Employee emp2 = seedEmployee(tenantId, slug + "-emp2@worksuite.test",
                "David", "Dev", "EMP-005",
                branch2.getId(), engineering.getId(), null, juniorEng.getId(), managerEmp.getId(),
                EmploymentStatus.PROBATION, EmploymentType.FULL_TIME,
                LocalDate.of(2024, 6, 1), Gender.MALE,
                List.of("EMPLOYEE"), pwEmployee);

        Employee finEmp = seedEmployee(tenantId, slug + "-finance@worksuite.test",
                "Fiona", "Finance", "EMP-006",
                hq.getId(), finance.getId(), null, analyst.getId(), adminEmp.getId(),
                EmploymentStatus.ACTIVE, EmploymentType.FULL_TIME,
                LocalDate.of(2022, 9, 15), Gender.FEMALE,
                List.of("FINANCE_ADMIN"), pwEmployee);

        Employee internEmp = seedEmployee(tenantId, slug + "-intern@worksuite.test",
                "Ivan", "Intern", "EMP-007",
                hq.getId(), engineering.getId(), null, intern.getId(), managerEmp.getId(),
                EmploymentStatus.PROBATION, EmploymentType.INTERN,
                LocalDate.of(2025, 1, 6), Gender.MALE,
                List.of("EMPLOYEE"), pwEmployee);

        // 3. Teams (after employees so lead IDs exist)
        seedTeam(tenantId, "Backend Team",  engineering.getId(), managerEmp.getId());
        seedTeam(tenantId, "HR Operations", hr.getId(),          hrEmp.getId());

        // 4. Leave types + balances
        int year = LocalDate.now().getYear();
        LeaveType annual   = seedLeaveType(tenantId, "Annual Leave",    "AL", 21, true,  5, true);
        LeaveType sick     = seedLeaveType(tenantId, "Sick Leave",      "SL", 10, false, 0, false);
        LeaveType casual   = seedLeaveType(tenantId, "Casual Leave",    "CL",  7, false, 0, false);

        for (Employee e : List.of(adminEmp, hrEmp, managerEmp, emp1, emp2, finEmp, internEmp)) {
            seedLeaveBalance(tenantId, e.getId(), annual, year, 21.0);
            seedLeaveBalance(tenantId, e.getId(), sick,   year, 10.0);
            seedLeaveBalance(tenantId, e.getId(), casual, year,  7.0);
        }

        // 5. Holidays
        seedHoliday(tenantId, "New Year's Day",        LocalDate.of(year, 1,  1),  year, HolidayType.NATIONAL);
        seedHoliday(tenantId, "UAE National Day",      LocalDate.of(year, 12, 2),  year, HolidayType.NATIONAL);
        seedHoliday(tenantId, "UAE National Day 2",    LocalDate.of(year, 12, 3),  year, HolidayType.NATIONAL);
        seedHoliday(tenantId, "Company Foundation Day",LocalDate.of(year, 3,  15), year, HolidayType.COMPANY);

        // 6. Leave requests (historical)
        seedLeaveRequest(tenantId, emp1.getId(), annual.getId(), "Annual Leave",
                LocalDate.of(year, 2, 10), LocalDate.of(year, 2, 14), 5.0,
                LeaveStatus.APPROVED, hrEmp.getId(), "Annual vacation");

        seedLeaveRequest(tenantId, emp1.getId(), sick.getId(), "Sick Leave",
                LocalDate.of(year, 3, 5), LocalDate.of(year, 3, 6), 2.0,
                LeaveStatus.APPROVED, hrEmp.getId(), "Flu");

        seedLeaveRequest(tenantId, emp2.getId(), casual.getId(), "Casual Leave",
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(6), 2.0,
                LeaveStatus.PENDING, null, "Personal work");

        seedLeaveRequest(tenantId, managerEmp.getId(), annual.getId(), "Annual Leave",
                LocalDate.of(year, 1, 20), LocalDate.of(year, 1, 22), 3.0,
                LeaveStatus.REJECTED, hrEmp.getId(), "Team trip");

        // 7. Attendance history (last 30 working days)
        seedAttendanceHistory(tenantId,
                List.of(adminEmp, hrEmp, managerEmp, emp1, emp2), 30);

        log.info("  ✓ Tenant {} seeded", slug);
    }

    // ─── Org structure ────────────────────────────────────────────────────────

    @Transactional
    Branch seedBranch(UUID tenantId, String name, String code,
                      String address, String city, String country, boolean isHq) {
        if (branchRepo.existsByCodeAndCompanyId(code, tenantId)) {
            skipped++;
            return branchRepo.findByCompanyIdAndIsActiveTrue(tenantId).stream()
                    .filter(b -> b.getCode().equals(code)).findFirst().orElseThrow();
        }
        TenantContext.setTenantId(tenantId.toString());
        Branch b = Branch.builder().name(name).code(code).address(address)
                .city(city).country(country).headOffice(isHq).build();
        b.setCompanyId(tenantId);
        Branch saved = branchRepo.save(b);
        created++;
        log.debug("  + Branch: {}", name);
        return saved;
    }

    @Transactional
    Department seedDept(UUID tenantId, String name, String code, UUID parentId) {
        if (deptRepo.existsByCodeAndCompanyId(code, tenantId)) {
            skipped++;
            return deptRepo.findByCompanyIdAndIsActiveTrue(tenantId).stream()
                    .filter(d -> d.getCode().equals(code)).findFirst().orElseThrow();
        }
        TenantContext.setTenantId(tenantId.toString());
        Department d = Department.builder().name(name).code(code)
                .parentDepartmentId(parentId).build();
        d.setCompanyId(tenantId);
        Department saved = deptRepo.save(d);
        created++;
        log.debug("  + Department: {}", name);
        return saved;
    }

    @Transactional
    Designation seedDesig(UUID tenantId, String title, int level, String grade) {
        if (desigRepo.existsByTitleAndCompanyId(title, tenantId)) {
            skipped++;
            return desigRepo.findByCompanyIdAndIsActiveTrueOrderByLevelAsc(tenantId).stream()
                    .filter(d -> d.getTitle().equals(title)).findFirst().orElseThrow();
        }
        TenantContext.setTenantId(tenantId.toString());
        Designation d = Designation.builder().title(title).level(level).grade(grade).build();
        d.setCompanyId(tenantId);
        Designation saved = desigRepo.save(d);
        created++;
        log.debug("  + Designation: {}", title);
        return saved;
    }

    @Transactional
    Team seedTeam(UUID tenantId, String name, UUID deptId, UUID leadId) {
        if (teamRepo.existsByNameAndDepartmentIdAndCompanyId(name, deptId, tenantId)) {
            skipped++;
            return teamRepo.findByDepartmentIdAndCompanyIdAndIsActiveTrue(deptId, tenantId).stream()
                    .filter(t -> t.getName().equals(name)).findFirst().orElseThrow();
        }
        TenantContext.setTenantId(tenantId.toString());
        Team t = Team.builder().name(name).departmentId(deptId).leadEmployeeId(leadId).build();
        t.setCompanyId(tenantId);
        Team saved = teamRepo.save(t);
        created++;
        log.debug("  + Team: {}", name);
        return saved;
    }

    // ─── Employee ─────────────────────────────────────────────────────────────

    @Transactional
    Employee seedEmployee(UUID tenantId, String email, String firstName, String lastName,
                          String code, UUID branchId, UUID deptId, UUID teamId, UUID desigId,
                          UUID managerId, EmploymentStatus status, EmploymentType type,
                          LocalDate joiningDate, Gender gender,
                          List<String> roles, String password) {

        if (employeeRepo.existsByEmailAndCompanyId(email, tenantId)) {
            skipped++;
            return employeeRepo.findByCompanyIdAndIsActiveTrue(tenantId, PageRequest.of(0, 200))
                    .stream().filter(e -> e.getEmail().equals(email)).findFirst().orElseThrow();
        }

        // Create Keycloak user — gracefully skip if Keycloak is not running
        try {
            keycloakUserService.createUser(email, firstName, lastName, password,
                    tenantId.toString(), roles);
        } catch (Exception ex) {
            log.warn("  ! Keycloak unavailable for {} — KC user not created: {}", email, ex.getMessage());
        }

        TenantContext.setTenantId(tenantId.toString());
        Employee e = Employee.builder()
                .employeeCode(code)
                .firstName(firstName).lastName(lastName).email(email)
                .branchId(branchId).departmentId(deptId).teamId(teamId)
                .designationId(desigId).managerId(managerId)
                .employmentStatus(status).employmentType(type)
                .joiningDate(joiningDate).gender(gender)
                .nationality("AE")
                .build();
        e.setCompanyId(tenantId);
        Employee saved = employeeRepo.save(e);
        created++;
        log.info("  + Employee: {} {} <{}>", firstName, lastName, email);
        return saved;
    }

    // ─── Leave ────────────────────────────────────────────────────────────────

    @Transactional
    LeaveType seedLeaveType(UUID tenantId, String name, String code, int days,
                            boolean carryForward, int maxCF, boolean encashment) {
        if (leaveTypeRepo.existsByCodeAndCompanyId(code, tenantId)) {
            skipped++;
            return leaveTypeRepo.findByCompanyId(tenantId).stream()
                    .filter(lt -> lt.getCode().equals(code)).findFirst().orElseThrow();
        }
        TenantContext.setTenantId(tenantId.toString());
        LeaveType lt = LeaveType.builder()
                .name(name).code(code).defaultDaysPerYear(days)
                .isCarryForwardAllowed(carryForward).maxCarryForwardDays(maxCF)
                .isEncashmentAllowed(encashment).isPaid(true)
                .requiresDocument(false).minNoticeDays(0)
                .applicableGender(LeaveType.ApplicableGender.ALL)
                .build();
        lt.setCompanyId(tenantId);
        LeaveType saved = leaveTypeRepo.save(lt);
        created++;
        log.debug("  + LeaveType: {}", name);
        return saved;
    }

    @Transactional
    void seedLeaveBalance(UUID tenantId, UUID employeeId, LeaveType lt, int year, double total) {
        if (leaveBalanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                employeeId, lt.getId(), tenantId, year).isPresent()) {
            skipped++;
            return;
        }
        TenantContext.setTenantId(tenantId.toString());
        LeaveBalance lb = LeaveBalance.builder()
                .employeeId(employeeId).leaveTypeId(lt.getId())
                .leaveTypeName(lt.getName()).year(year)
                .totalDays(total).usedDays(0.0).pendingDays(0.0).carriedForwardDays(0.0)
                .build();
        lb.setCompanyId(tenantId);
        leaveBalanceRepo.save(lb);
        created++;
    }

    @Transactional
    void seedLeaveRequest(UUID tenantId, UUID employeeId, UUID leaveTypeId, String leaveTypeName,
                          LocalDate start, LocalDate end, double days,
                          LeaveStatus status, UUID approvedBy, String reason) {
        // Idempotency: skip if same employee + start date already exists for this tenant
        boolean exists = leaveRequestRepo
                .findByEmployeeIdAndCompanyId(employeeId, tenantId, PageRequest.of(0, 100))
                .stream().anyMatch(lr -> lr.getStartDate().equals(start));
        if (exists) { skipped++; return; }

        TenantContext.setTenantId(tenantId.toString());
        LeaveRequest lr = LeaveRequest.builder()
                .employeeId(employeeId).leaveTypeId(leaveTypeId).leaveTypeName(leaveTypeName)
                .startDate(start).endDate(end).numberOfDays(days)
                .session(LeaveRequest.Session.FULL_DAY).reason(reason).status(status)
                .approvedBy(approvedBy)
                .approvedAt(status == LeaveStatus.APPROVED ? end : null)
                .build();
        lr.setCompanyId(tenantId);
        leaveRequestRepo.save(lr);
        created++;
        log.debug("  + LeaveRequest: {} {} {}", leaveTypeName, start, status);
    }

    // ─── Holiday ──────────────────────────────────────────────────────────────

    @Transactional
    void seedHoliday(UUID tenantId, String name, LocalDate date, int year, HolidayType type) {
        if (holidayRepo.existsByCompanyIdAndDateAndNameIgnoreCase(tenantId, date, name)) {
            skipped++;
            return;
        }
        TenantContext.setTenantId(tenantId.toString());
        Holiday h = Holiday.builder().name(name).date(date).year(year).holidayType(type).build();
        h.setCompanyId(tenantId);
        holidayRepo.save(h);
        created++;
        log.debug("  + Holiday: {}", name);
    }

    // ─── Attendance history ───────────────────────────────────────────────────

    @Transactional
    void seedAttendanceHistory(UUID tenantId, List<Employee> employees, int daysBack) {
        LocalDate today = LocalDate.now();
        Random rng = new Random(42); // fixed seed = deterministic output

        for (Employee emp : employees) {
            for (int i = daysBack; i >= 1; i--) {
                LocalDate date = today.minusDays(i);

                // Skip Fri (5) and Sat (6) — UAE weekend
                int dow = date.getDayOfWeek().getValue();
                if (dow == 5 || dow == 6) continue;

                if (attendanceRepo.findByEmployeeIdAndDateAndCompanyId(
                        emp.getId(), date, tenantId).isPresent()) {
                    skipped++;
                    continue;
                }

                TenantContext.setTenantId(tenantId.toString());

                int roll = rng.nextInt(10);
                AttendanceStatus status;
                LocalTime clockIn  = null;
                LocalTime clockOut = null;
                BigDecimal hours   = null;
                boolean late       = false;
                int lateMin        = 0;

                if (roll < 7) {
                    // 70% PRESENT
                    status = AttendanceStatus.PRESENT;
                    int offset = rng.nextInt(30);
                    clockIn  = LocalTime.of(9, offset);
                    clockOut = LocalTime.of(18, rng.nextInt(30));
                    hours    = BigDecimal.valueOf(8.5);
                    late     = offset > 10;
                    lateMin  = late ? offset - 10 : 0;
                } else if (roll < 8) {
                    // 10% WFH
                    status   = AttendanceStatus.WFH;
                    clockIn  = LocalTime.of(9, 0);
                    clockOut = LocalTime.of(18, 0);
                    hours    = BigDecimal.valueOf(8.0);
                } else if (roll < 9) {
                    // 10% HALF_DAY
                    status   = AttendanceStatus.HALF_DAY;
                    clockIn  = LocalTime.of(9, 0);
                    clockOut = LocalTime.of(13, 0);
                    hours    = BigDecimal.valueOf(4.0);
                } else {
                    // 10% ABSENT
                    status = AttendanceStatus.ABSENT;
                }

                AttendanceLog entry = AttendanceLog.builder()
                        .employeeId(emp.getId()).date(date)
                        .clockIn(clockIn).clockOut(clockOut)
                        .workingHours(hours).status(status)
                        .isLate(late).lateMinutes(lateMin)
                        .source(AttendanceSource.WEB)
                        .build();
                entry.setCompanyId(tenantId);
                attendanceRepo.save(entry);
                created++;
            }
        }
        log.info("  + Attendance history: {} employees × {} days", employees.size(), daysBack);
    }

    // ─── Summary ──────────────────────────────────────────────────────────────

    private void printAccountSummary() {
        log.info("");
        log.info("╔══════════════════════════════════════════════════════════════════════╗");
        log.info("║  TEST ACCOUNTS (password in dev-seed.properties)                    ║");
        log.info("╠══════════════════════════════════════════════════════════════════════╣");
        log.info("║  TENANT: Platform Admin (00...001)                                  ║");
        log.info("║  platform-admin@worksuite.test    role=HR_ADMIN     pw={}  ║", pwAdmin);
        log.info("║  platform-hr@worksuite.test       role=HR_MANAGER   pw={}     ║", pwHr);
        log.info("║  platform-manager@worksuite.test  role=MANAGER      pw={} ║", pwManager);
        log.info("║  platform-emp1@worksuite.test     role=EMPLOYEE     pw={} ║", pwEmployee);
        log.info("║  platform-emp2@worksuite.test     role=EMPLOYEE     pw={} ║", pwEmployee);
        log.info("║  platform-finance@worksuite.test  role=FINANCE_ADMIN pw={} ║", pwEmployee);
        log.info("║  platform-intern@worksuite.test   role=EMPLOYEE     pw={} ║", pwEmployee);
        log.info("╠══════════════════════════════════════════════════════════════════════╣");
        log.info("║  TENANT: Acme Corp (00...002)                                       ║");
        log.info("║  acme-corp-admin@worksuite.test   role=HR_ADMIN     pw={}  ║", pwAdmin);
        log.info("║  acme-corp-hr@worksuite.test      role=HR_MANAGER   pw={}     ║", pwHr);
        log.info("║  acme-corp-manager@worksuite.test role=MANAGER      pw={} ║", pwManager);
        log.info("║  acme-corp-emp1@worksuite.test    role=EMPLOYEE     pw={} ║", pwEmployee);
        log.info("╚══════════════════════════════════════════════════════════════════════╝");
        log.info("");
    }
}
