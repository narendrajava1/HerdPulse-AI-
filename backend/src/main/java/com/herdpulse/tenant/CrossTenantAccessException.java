package com.herdpulse.tenant;

import java.util.UUID;

public class CrossTenantAccessException extends RuntimeException {
    public CrossTenantAccessException(UUID jwtTenantId, UUID requestedTenantId) {
        super("Cross-tenant access denied: JWT tenant " + jwtTenantId
                + " cannot access tenant " + requestedTenantId);
    }
}
