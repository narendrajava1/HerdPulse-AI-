package com.herdpulse.tenant;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TenantAccessGuard {

    public void requireTenant(UUID requestedTenantId) {
        UUID currentTenantId = TenantContext.requireTenantId();
        if (!currentTenantId.equals(requestedTenantId)) {
            throw new CrossTenantAccessException(currentTenantId, requestedTenantId);
        }
    }

    public void requireTenantMatches(UUID jwtTenantId, UUID requestedTenantId) {
        if (jwtTenantId == null || requestedTenantId == null) {
            throw new IllegalArgumentException("Tenant identifiers are required");
        }
        if (!jwtTenantId.equals(requestedTenantId)) {
            throw new CrossTenantAccessException(jwtTenantId, requestedTenantId);
        }
    }
}
