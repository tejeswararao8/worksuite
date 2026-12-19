package com.platform.security;

import com.platform.api.PlatformException;
import com.platform.security.user.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Resolves the employee record belonging to the authenticated user inside the caller's tenant.
 * An employee matches when employees.id equals the JWT subject, or when the e-mail equals the JWT e-mail.
 * The tenant always comes from the validated JWT, never from the request.
 */
@Service
@RequiredArgsConstructor
public class EmployeeIdentityService {

    private final JdbcTemplate jdbc;

    public UUID requireCurrentEmployeeId() {
        return findCurrentEmployeeId()
                .orElseThrow(() -> PlatformException.notFound("Employee record linked to this account"));
    }

    public java.util.Optional<UUID> findCurrentEmployeeId() {
        UUID sub = UserPrincipal.currentUserId();
        UUID company = UserPrincipal.currentCompanyId();
        if (sub == null || company == null) return java.util.Optional.empty();
        String email = UserPrincipal.currentEmail();
        List<UUID> ids = jdbc.query(
                "SELECT id FROM employees WHERE company_id = ? AND is_active = true "
                        + "AND (id = ? OR (? IS NOT NULL AND lower(email) = lower(?))) "
                        + "ORDER BY (id = ?) DESC LIMIT 1",
                (rs, i) -> rs.getObject("id", UUID.class),
                company, sub, email, email, sub);
        return ids.stream().findFirst();
    }

    /** True when managerEmployeeId is the direct manager of employeeId in the current tenant. */
    public boolean isManagerOf(UUID managerEmployeeId, UUID employeeId) {
        UUID company = UserPrincipal.currentCompanyId();
        if (managerEmployeeId == null || employeeId == null || company == null) return false;
        Integer n = jdbc.queryForObject(
                "SELECT count(*) FROM employees WHERE id = ? AND company_id = ? AND manager_id = ?",
                Integer.class, employeeId, company, managerEmployeeId);
        return n != null && n > 0;
    }

    /** Direct manager's employee id, if any (same tenant). */
    public java.util.Optional<UUID> findManagerOf(UUID employeeId) {
        UUID company = UserPrincipal.currentCompanyId();
        if (employeeId == null || company == null) return java.util.Optional.empty();
        List<UUID> ids = jdbc.query(
                "SELECT manager_id FROM employees WHERE id = ? AND company_id = ? AND manager_id IS NOT NULL",
                (rs, i) -> rs.getObject("manager_id", UUID.class), employeeId, company);
        return ids.stream().findFirst();
    }

    /** Display names for a set of employees in the current tenant, in one query. */
    public java.util.Map<UUID, String> namesOf(java.util.Collection<UUID> employeeIds) {
        UUID company = UserPrincipal.currentCompanyId();
        java.util.Map<UUID, String> out = new java.util.HashMap<>();
        if (company == null || employeeIds == null || employeeIds.isEmpty()) return out;
        UUID[] ids = employeeIds.stream().distinct().toArray(UUID[]::new);
        jdbc.query(con -> {
                    var ps = con.prepareStatement("SELECT id, trim(concat(first_name, ' ', last_name)) AS name "
                            + "FROM employees WHERE company_id = ? AND id = ANY (?)");
                    ps.setObject(1, company);
                    ps.setArray(2, con.createArrayOf("uuid", ids));
                    return ps;
                },
                rs -> { out.put(rs.getObject("id", UUID.class), rs.getString("name")); });
        return out;
    }

    /** 404 unless the employee exists in the caller's tenant. */
    public void requireEmployeeInTenant(UUID employeeId) {
        UUID company = UserPrincipal.currentCompanyId();
        Integer n = jdbc.queryForObject("SELECT count(*) FROM employees WHERE id = ? AND company_id = ?",
                Integer.class, employeeId, company);
        if (n == null || n == 0) throw PlatformException.notFound("Employee");
    }

    public boolean isHrAdmin() {
        return UserPrincipal.currentRoles().contains("HR_ADMIN");
    }

    /** True when the current user has any of the supplied role names (no ROLE_ prefix). */
    public boolean hasAnyRole(String... roles) {
        Set<String> current = UserPrincipal.currentRoles();
        for (String r : roles) {
            if (current.contains(r)) return true;
        }
        return false;
    }

    /** True when the current user has the HR_MANAGER role. */
    public boolean isHrManager() {
        return UserPrincipal.currentRoles().contains("HR_MANAGER");
    }

    /** Allows HR admins, HR managers (tenant-wide), and the employee's direct manager; everyone else gets 403. */
    public void requireApproverFor(UUID employeeId) {
        UUID me = findCurrentEmployeeId().orElse(null);
        if (me != null && me.equals(employeeId)) {
            throw PlatformException.forbidden("You cannot approve or reject your own request");
        }
        if (isHrAdmin() || isHrManager()) return;
        if (me == null || !isManagerOf(me, employeeId)) {
            throw PlatformException.forbidden("You are not authorised to access this employee's records");
        }
    }
}


