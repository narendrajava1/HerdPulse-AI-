package com.herdpulse.tenant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "tenant_settings")
public class TenantSettings {
    @Id
    @Column(name = "tenant_id")
    private UUID tenantId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> settings = new HashMap<>();

    protected TenantSettings() {
    }

    public TenantSettings(Tenant tenant, Map<String, Object> settings) {
        this.tenant = tenant;
        this.settings = settings;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public Map<String, Object> getSettings() {
        return settings;
    }
}
