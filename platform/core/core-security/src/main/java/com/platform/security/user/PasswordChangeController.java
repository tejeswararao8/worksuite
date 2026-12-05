package com.platform.security.user;

import com.platform.api.ApiResponse;
import com.platform.api.PlatformException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/** Self-service password change. The user is always taken from the validated token. */
@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class PasswordChangeController {

    static final int MIN_LENGTH = 8;
    static final int MAX_LENGTH = 128;

    private final PasswordChangeService service;

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody ChangePasswordRequest req) {
        UUID userId = UserPrincipal.currentUserId();
        String username = null;
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken jwt) {
            username = jwt.getToken().getClaimAsString("preferred_username");
        }
        if (userId == null || username == null) throw new AuthenticationCredentialsNotFoundException("No authenticated user");

        validate(req, username);
        service.changePassword(userId, username, req.getCurrentPassword(), req.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success("Password changed", null));
    }

    static void validate(ChangePasswordRequest req, String username) {
        if (req.getCurrentPassword() == null || req.getCurrentPassword().isEmpty())
            throw PlatformException.badRequest("Current password is required");
        String p = req.getNewPassword();
        if (p == null || p.length() < MIN_LENGTH)
            throw PlatformException.badRequest("New password must be at least " + MIN_LENGTH + " characters");
        if (p.length() > MAX_LENGTH)
            throw PlatformException.badRequest("New password must be at most " + MAX_LENGTH + " characters");
        if (!p.chars().anyMatch(Character::isUpperCase) || !p.chars().anyMatch(Character::isLowerCase)
                || !p.chars().anyMatch(Character::isDigit))
            throw PlatformException.badRequest("New password must contain upper-case, lower-case and a digit");
        if (req.getConfirmPassword() != null && !p.equals(req.getConfirmPassword()))
            throw PlatformException.badRequest("New password and confirmation do not match");
        if (p.equals(req.getCurrentPassword()))
            throw PlatformException.badRequest("New password must be different from the current password");
        if (username != null && p.toLowerCase().contains(username.toLowerCase()))
            throw PlatformException.badRequest("New password must not contain your username");
    }

    @Data
    public static class ChangePasswordRequest {
        private String currentPassword;
        private String newPassword;
        private String confirmPassword;

        @Override
        public String toString() {
            return "ChangePasswordRequest[***]"; // never print passwords
        }
    }
}
