package com.herdpulse.tenant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class TenantSettingsService {
    private final TenantSettingsRepository settings;
    private final TenantRepository tenants;

    public TenantSettingsService(TenantSettingsRepository settings, TenantRepository tenants) {
        this.settings = settings;
        this.tenants = tenants;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID tenantId) {
        return settings.findById(tenantId)
                .map(TenantSettings::getSettings)
                .orElseGet(() -> new LinkedHashMap<>());
    }

    @Transactional
    public TenantSettings save(UUID tenantId, Map<String, Object> incoming) {
        if (incoming == null) {
            throw new IllegalArgumentException("Tenant settings must be a JSON object");
        }

        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        TenantSettings existing = settings.findById(tenantId).orElse(null);
        if (existing == null) {
            return settings.save(new TenantSettings(tenant, new LinkedHashMap<>(incoming)));
        }

        existing.replaceSettings(incoming);
        return settings.save(existing);
    }

    @Transactional
    public TenantSettings merge(UUID tenantId, Map<String, Object> updates) {
        if (updates == null) {
            throw new IllegalArgumentException("Tenant settings must be a JSON object");
        }

        Map<String, Object> merged = new LinkedHashMap<>(get(tenantId));
        merged.putAll(updates);
        return save(tenantId, merged);
    }
}
