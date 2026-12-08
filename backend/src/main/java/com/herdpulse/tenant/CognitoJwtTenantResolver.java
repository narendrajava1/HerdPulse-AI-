package com.herdpulse.tenant;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CognitoJwtTenantResolver {

    public Optional<UUID> resolve(Jwt jwt) {
        if (jwt == null) {
            return Optional.empty();
        }

        Object claim = jwt.getClaims().get("tenant_id");
        if (!(claim instanceof String tenantId) || tenantId.isBlank()) {
            claim = jwt.getClaims().get("custom:tenant_id");
        }

        if (!(claim instanceof String tenantId) || tenantId.isBlank()) {
            return Optional.empty();
        }

        try {
            return Optional.of(UUID.fromString(tenantId));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}
