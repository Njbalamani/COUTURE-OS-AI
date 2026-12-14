package com.coutureos.security;

import com.coutureos.common.ApiException;

import java.util.Optional;

public final class TenantContext {

    private static final ThreadLocal<Long> TENANT = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();
    private static final ThreadLocal<String> EMAIL = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(Long tenantId, String role, String email) {
        TENANT.set(tenantId);
        ROLE.set(role);
        EMAIL.set(email);
    }

    public static void clear() {
        TENANT.remove();
        ROLE.remove();
        EMAIL.remove();
    }

    public static boolean has() {
        return TENANT.get() != null;
    }

    public static Long require() {
        Long tenantId = TENANT.get();
        if (tenantId == null) {
            throw ApiException.unauthorized("Missing tenant context");
        }
        return tenantId;
    }

    public static Optional<Long> tenantId() {
        return Optional.ofNullable(TENANT.get());
    }

    public static Optional<String> role() {
        return Optional.ofNullable(ROLE.get());
    }

    public static Optional<String> email() {
        return Optional.ofNullable(EMAIL.get());
    }
}
