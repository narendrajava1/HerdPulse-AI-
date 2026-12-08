package com.herdpulse.tenant;

import java.util.Optional;
import java.util.UUID;

public final class TenantContext {
    private static final ThreadLocal<UUID> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID tenantId) {
        if (tenantId == null) {
            clear();
            return;
        }
        CURRENT_TENANT.set(tenantId);
    }

    public static Optional<UUID> currentTenantId() {
        return Optional.ofNullable(CURRENT_TENANT.get());
    }

    public static UUID requireTenantId() {
        return currentTenantId()
                .orElseThrow(() -> new IllegalStateException("Tenant context is not initialized"));
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
