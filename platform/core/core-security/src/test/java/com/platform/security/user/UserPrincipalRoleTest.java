package com.platform.security.user;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that UserPrincipal.hasRole() is consistent with the authority format
 * produced by SecurityConfig.jwtAuthenticationConverter().
 *
 * The converter maps Keycloak realm_access.roles directly via
 *   new SimpleGrantedAuthority(roleName)
 * so authorities are stored WITHOUT a ROLE_ prefix.
 * hasRole("HR_ADMIN") must return true; hasRole("ROLE_HR_ADMIN") must return false.
 */
class UserPrincipalRoleTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private void signInWithAuthorities(String... authorities) {
        Jwt jwt = Jwt.withTokenValue("t")
                .header("alg", "none")
                .subject("00000000-0000-0000-0000-000000000099")
                .claim("email", "test@example.com")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
        var auths = java.util.Arrays.stream(authorities)
                .map(SimpleGrantedAuthority::new)
                .toList();
        SecurityContextHolder.getContext()
                .setAuthentication(new JwtAuthenticationToken(jwt, auths));
    }

    // ── hasRole ──────────────────────────────────────────────────────────────

    @Test
    void hasRole_matchesExactAuthorityString_withoutRolePrefix() {
        signInWithAuthorities("HR_ADMIN");
        assertThat(UserPrincipal.hasRole("HR_ADMIN")).isTrue();
    }

    @Test
    void hasRole_doesNotMatchRolePrefixedForm() {
        // The converter stores "HR_ADMIN", not "ROLE_HR_ADMIN".
        // Passing "ROLE_HR_ADMIN" must return false — it is not a stored authority.
        signInWithAuthorities("HR_ADMIN");
        assertThat(UserPrincipal.hasRole("ROLE_HR_ADMIN")).isFalse();
    }

    @Test
    void hasRole_returnsFalse_whenRoleAbsent() {
        signInWithAuthorities("EMPLOYEE");
        assertThat(UserPrincipal.hasRole("HR_ADMIN")).isFalse();
    }

    @Test
    void hasRole_returnsFalse_whenNoAuthentication() {
        // SecurityContext is empty — no NPE, just false
        assertThat(UserPrincipal.hasRole("HR_ADMIN")).isFalse();
    }

    @Test
    void hasRole_multipleRoles_allMatch() {
        signInWithAuthorities("HR_ADMIN", "MANAGER", "EMPLOYEE");
        assertThat(UserPrincipal.hasRole("HR_ADMIN")).isTrue();
        assertThat(UserPrincipal.hasRole("MANAGER")).isTrue();
        assertThat(UserPrincipal.hasRole("EMPLOYEE")).isTrue();
        assertThat(UserPrincipal.hasRole("FINANCE_ADMIN")).isFalse();
    }

    // ── currentRoles ─────────────────────────────────────────────────────────

    @Test
    void currentRoles_returnsExactAuthorityStrings() {
        signInWithAuthorities("HR_ADMIN", "EMPLOYEE");
        Set<String> roles = UserPrincipal.currentRoles();
        assertThat(roles).containsExactlyInAnyOrder("HR_ADMIN", "EMPLOYEE");
        // Must NOT contain ROLE_-prefixed variants
        assertThat(roles).doesNotContain("ROLE_HR_ADMIN", "ROLE_EMPLOYEE");
    }

    @Test
    void currentRoles_returnsEmptySet_whenNotAuthenticated() {
        assertThat(UserPrincipal.currentRoles()).isEmpty();
    }
}
