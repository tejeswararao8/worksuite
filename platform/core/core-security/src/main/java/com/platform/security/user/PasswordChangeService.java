package com.platform.security.user;

import com.platform.api.PlatformException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

/**
 * Changes the signed-in user's password in Keycloak. Keycloak stays the only credential store:
 * the current password is verified with a password grant against the realm, and the new one is
 * set through the Keycloak Admin API, which also applies the realm's password policy.
 * Passwords are never logged or persisted by the platform.
 */
@Slf4j
@Service
public class PasswordChangeService {

    @Value("${keycloak.auth-server-url:http://localhost:8080}")
    private String keycloakUrl;

    @Value("${keycloak.realm:vve-platform}")
    private String realm;

    @Value("${keycloak.admin.client-id:admin-cli}")
    private String adminClientId;

    @Value("${keycloak.admin.username:}")
    private String adminUsername;

    @Value("${keycloak.admin.password:}")
    private String adminPassword;

    /** Realm client with "direct access grants" enabled, used only to verify the current password. */
    @Value("${keycloak.user-client.id:vve-backend}")
    private String userClientId;

    @Value("${keycloak.user-client.secret:}")
    private String userClientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    public void changePassword(UUID userId, String username, String currentPassword, String newPassword) {
        if (adminUsername.isBlank() || adminPassword.isBlank()) {
            throw new PlatformException("Password change is not configured on the server", HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (!verifyPassword(username, currentPassword)) {
            throw PlatformException.badRequest("Current password is incorrect");
        }
        String token = adminToken();
        String url = keycloakUrl + "/admin/realms/" + realm + "/users/" + userId + "/reset-password";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        try {
            restTemplate.exchange(url, HttpMethod.PUT,
                    new HttpEntity<>(Map.of("type", "password", "value", newPassword, "temporary", false), headers),
                    Void.class);
        } catch (HttpClientErrorException.BadRequest e) {
            // Keycloak rejects passwords that break the realm policy (length, history, ...).
            throw PlatformException.badRequest(policyMessage(e));
        } catch (RestClientException e) {
            log.error("Keycloak password reset failed for user {}: {}", userId, e.getClass().getSimpleName());
            throw new PlatformException("Could not update the password. Try again later.", HttpStatus.BAD_GATEWAY);
        }
        log.info("Password changed for user {}", userId);
    }

    private boolean verifyPassword(String username, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", userClientId);
        if (!userClientSecret.isBlank()) form.add("client_secret", userClientSecret);
        form.add("username", username);
        form.add("password", password);
        form.add("scope", "openid");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        try {
            restTemplate.exchange(keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token",
                    HttpMethod.POST, new HttpEntity<>(form, headers), Map.class);
            return true;
        } catch (HttpClientErrorException e) {
            String body = e.getResponseBodyAsString();
            if (body.contains("invalid_grant")) return false; // wrong password (or temporarily locked)
            // invalid_client / unauthorized_client = server misconfiguration, not a user error
            log.error("Keycloak rejected the verification client '{}': HTTP {}", userClientId, e.getStatusCode().value());
            throw new PlatformException("Password change is not configured on the server", HttpStatus.SERVICE_UNAVAILABLE);
        } catch (RestClientException e) {
            log.error("Keycloak unreachable while verifying password: {}", e.getClass().getSimpleName());
            throw new PlatformException("Authentication service is unavailable. Try again later.", HttpStatus.BAD_GATEWAY);
        }
    }

    private String adminToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", adminClientId);
        form.add("username", adminUsername);
        form.add("password", adminPassword);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(
                    keycloakUrl + "/realms/master/protocol/openid-connect/token",
                    HttpMethod.POST, new HttpEntity<>(form, headers), Map.class);
            Object token = resp.getBody() != null ? resp.getBody().get("access_token") : null;
            if (token == null) throw new IllegalStateException("no access_token");
            return token.toString();
        } catch (RestClientException | IllegalStateException e) {
            log.error("Could not obtain Keycloak admin token: {}", e.getClass().getSimpleName());
            throw new PlatformException("Authentication service is unavailable. Try again later.", HttpStatus.BAD_GATEWAY);
        }
    }

    private static String policyMessage(HttpClientErrorException e) {
        String body = e.getResponseBodyAsString();
        // Keycloak returns {"error":"invalidPasswordMinLengthMessage","error_description":"Invalid password: minimum length 8."}
        int i = body.indexOf("\"error_description\":\"");
        if (i >= 0) {
            int start = i + "\"error_description\":\"".length();
            int end = body.indexOf('"', start);
            if (end > start) return body.substring(start, end);
        }
        return "The new password does not meet the password policy";
    }
}
