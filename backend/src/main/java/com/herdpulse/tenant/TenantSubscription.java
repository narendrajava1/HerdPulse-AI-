package com.herdpulse.tenant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenant_subscriptions")
public class TenantSubscription {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TenantSubscriptionStatus status = TenantSubscriptionStatus.ACTIVE;

    @Column(name = "starts_at", nullable = false)
    private OffsetDateTime startsAt;

    @Column(name = "ends_at")
    private OffsetDateTime endsAt;

    @Column(name = "cancelled_at")
    private OffsetDateTime cancelledAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected TenantSubscription() {
    }

    public TenantSubscription(Tenant tenant, SubscriptionPlan plan,
                              TenantSubscriptionStatus status,
                              OffsetDateTime startsAt, OffsetDateTime endsAt) {
        this.id = UUID.randomUUID();
        this.tenant = tenant;
        this.plan = plan;
        this.status = status;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public void pause() { status = TenantSubscriptionStatus.PAUSED; updatedAt = OffsetDateTime.now(); }
    public void activate() { status = TenantSubscriptionStatus.ACTIVE; updatedAt = OffsetDateTime.now(); }
    public void cancel(OffsetDateTime timestamp) { status = TenantSubscriptionStatus.CANCELLED; cancelledAt = timestamp; updatedAt = timestamp; }
    public void expire(OffsetDateTime timestamp) { status = TenantSubscriptionStatus.EXPIRED; endsAt = timestamp; updatedAt = timestamp; }

    public UUID getId() { return id; }
    public Tenant getTenant() { return tenant; }
    public SubscriptionPlan getPlan() { return plan; }
    public TenantSubscriptionStatus getStatus() { return status; }
    public OffsetDateTime getStartsAt() { return startsAt; }
    public OffsetDateTime getEndsAt() { return endsAt; }
    public OffsetDateTime getCancelledAt() { return cancelledAt; }
}
