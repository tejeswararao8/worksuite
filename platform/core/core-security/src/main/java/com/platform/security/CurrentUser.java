package com.platform.security;

import java.lang.annotation.*;

/**
 * Injects the authenticated user's ID (Keycloak JWT subject) into a controller
 * method parameter of type {@link java.util.UUID}.
 * Resolved by {@link CurrentUserArgumentResolver}.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
}
