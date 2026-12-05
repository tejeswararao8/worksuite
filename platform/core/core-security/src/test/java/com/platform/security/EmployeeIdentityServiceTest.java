package com.platform.security;

import com.platform.api.PlatformException;
import com.platform.tenancy.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmployeeIdentityServiceTest {

    static final UUID COMPANY = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID SUB = UUID.randomUUID();
    static final UUID ME = UUID.randomUUID();
    static final UUID REPORT = UUID.randomUUID();

    JdbcTemplate jdbc = mock(JdbcTemplate.class);
    EmployeeIdentityService service = new EmployeeIdentityService(jdbc);

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(COMPANY.toString());
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
        SecurityContextHolder.clearContext();
    }

    private void signIn(String... roles) {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject(SUB.toString())
                .claim("email", "me@example.com").issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).build();
        var auths = java.util.Arrays.stream(roles).map(SimpleGrantedAuthority::new).toList();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, auths));
    }

    @SuppressWarnings("unchecked")
    private void linkedTo(UUID employeeId) {
        when(jdbc.query(startsWith("SELECT id FROM employees"), any(RowMapper.class), any(), any(), any(), any(), any()))
                .thenReturn(employeeId == null ? List.of() : List.of(employeeId));
    }

    private void managerOf(boolean yes) {
        when(jdbc.queryForObject(contains("manager_id = ?"), eq(Integer.class), any(), any(), any())).thenReturn(yes ? 1 : 0);
    }

    @Test
    void unlinkedUser_gets404() {
        signIn();
        linkedTo(null);
        assertThatThrownBy(service::requireCurrentEmployeeId)
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void linkedUser_resolvesEmployee_withTenantFromToken() {
        signIn();
        linkedTo(ME);
        assertThat(service.requireCurrentEmployeeId()).isEqualTo(ME);
        // company id comes from the tenant context (JWT), first bind parameter
        verify(jdbc).query(anyString(), any(RowMapper.class), eq(COMPANY), eq(SUB), eq("me@example.com"), eq("me@example.com"), eq(SUB));
    }

    @Test
    void approver_cannotActOnOwnRequest_evenAsHr() {
        signIn("HR_ADMIN");
        linkedTo(ME);
        assertThatThrownBy(() -> service.requireApproverFor(ME))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void hrAdmin_mayApproveAnyEmployee() {
        signIn("HR_ADMIN");
        linkedTo(ME);
        assertThatCode(() -> service.requireApproverFor(REPORT)).doesNotThrowAnyException();
    }

    @Test
    void directManager_mayApprove() {
        signIn();
        linkedTo(ME);
        managerOf(true);
        assertThatCode(() -> service.requireApproverFor(REPORT)).doesNotThrowAnyException();
    }

    @Test
    void unrelatedEmployee_isForbidden() {
        signIn("EMPLOYEE_READ");
        linkedTo(ME);
        managerOf(false);
        assertThatThrownBy(() -> service.requireApproverFor(REPORT))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void userWithoutEmployeeRecord_andNotHr_isForbidden() {
        signIn();
        linkedTo(null);
        assertThatThrownBy(() -> service.requireApproverFor(REPORT))
                .extracting(e -> ((PlatformException) e).getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
    }
}
