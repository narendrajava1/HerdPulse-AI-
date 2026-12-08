package com.herdpulse.tenant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class TenantService {
    private final TenantRepository tenants;

    public TenantService(TenantRepository tenants) {
        this.tenants = tenants;
    }

    @Transactional
    public Tenant create(String name) {
        String normalizedName = normalizeName(name);
        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException("Tenant name must not be blank");
        }
        if (tenants.existsByNameIgnoreCaseAndDeletedAtIsNull(normalizedName)) {
            throw new IllegalArgumentException("A tenant with this name already exists");
        }
        return tenants.save(new Tenant(UUID.randomUUID(), normalizedName));
    }

    @Transactional
    public Tenant suspend(UUID tenantId) {
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        if (tenant.getStatus() == TenantStatus.DELETED) {
            throw new IllegalStateException("A deleted tenant cannot be suspended");
        }
        tenant.suspend(OffsetDateTime.now());
        return tenants.save(tenant);
    }

    @Transactional
    public Tenant activate(UUID tenantId) {
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        if (tenant.getStatus() == TenantStatus.DELETED) {
            throw new IllegalStateException("A deleted tenant cannot be activated");
        }
        tenant.activate(OffsetDateTime.now());
        return tenants.save(tenant);
    }

    @Transactional
    public Tenant delete(UUID tenantId) {
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        tenant.delete(OffsetDateTime.now());
        return tenants.save(tenant);
    }

    private String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        return name.trim().replaceAll("\\s+", " ");
    }
}
