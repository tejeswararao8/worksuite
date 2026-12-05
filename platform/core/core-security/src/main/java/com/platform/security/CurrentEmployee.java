package com.platform.security;

import java.lang.annotation.*;

/** Injects the current user's employee id (UUID) in the current tenant; 404 if the user is not linked to an employee. */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentEmployee {
}
