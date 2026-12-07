package com.platform.tenancy;

/**
 * Holds the current tenant (companyId) for the duration of a request.
 * Uses ThreadLocal so each thread has its own isolated value.
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {}

    public static void setTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static String getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }

    public static boolean hasTenant() {
        return CURRENT_TENANT.get() != null;
    }

    /**
     * Returns the current tenant id, or throws {@link TenantException} if not set.
     * Use this instead of {@code getTenantId()} in service methods to get a clean 401
     * instead of a NullPointerException when the JWT is missing the companyId claim.
     */
    public static String requireTenantId() {
        String id = CURRENT_TENANT.get();
        if (id == null) throw new TenantException("No tenant context — companyId claim missing from JWT");
        return id;
    }
}
