package com.platform.security.user;

import com.platform.api.PlatformException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordChangeControllerTest {

    private static PasswordChangeController.ChangePasswordRequest req(String current, String next, String confirm) {
        PasswordChangeController.ChangePasswordRequest r = new PasswordChangeController.ChangePasswordRequest();
        r.setCurrentPassword(current);
        r.setNewPassword(next);
        r.setConfirmPassword(confirm);
        return r;
    }

    @Test
    void acceptsStrongDifferentPassword() {
        assertThatCode(() -> PasswordChangeController.validate(req("Old#Pass1", "New#Pass2026", "New#Pass2026"), "jdoe"))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsMissingCurrent() {
        assertThatThrownBy(() -> PasswordChangeController.validate(req("", "New#Pass2026", null), "jdoe"))
                .isInstanceOf(PlatformException.class).hasMessageContaining("Current password is required");
    }

    @Test
    void rejectsShortOrWeak() {
        assertThatThrownBy(() -> PasswordChangeController.validate(req("x", "Ab1", null), "jdoe"))
                .hasMessageContaining("at least 8");
        assertThatThrownBy(() -> PasswordChangeController.validate(req("x", "alllowercase1", null), "jdoe"))
                .hasMessageContaining("upper-case");
    }

    @Test
    void rejectsMismatchSameAndUsername() {
        assertThatThrownBy(() -> PasswordChangeController.validate(req("x", "New#Pass2026", "Other#Pass2026"), "jdoe"))
                .hasMessageContaining("do not match");
        assertThatThrownBy(() -> PasswordChangeController.validate(req("Same#Pass2026", "Same#Pass2026", null), "jdoe"))
                .hasMessageContaining("different");
        assertThatThrownBy(() -> PasswordChangeController.validate(req("x", "Jdoe#Pass2026", null), "jdoe"))
                .hasMessageContaining("username");
    }

    @Test
    void requestToStringNeverContainsPasswords() {
        String s = req("Old#Secret1", "New#Secret2", "New#Secret2").toString();
        org.assertj.core.api.Assertions.assertThat(s).doesNotContain("Secret");
    }
}
