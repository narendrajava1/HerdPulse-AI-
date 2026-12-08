package com.herdpulse.tenant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TenantSubscriptionService {
    private final TenantSubscriptionRepository subscriptions;
    private final TenantRepository tenants;
    private final SubscriptionPlanRepository plans;

    public TenantSubscriptionService(TenantSubscriptionRepository subscriptions,
                                     TenantRepository tenants,
                                     SubscriptionPlanRepository plans) {
        this.subscriptions = subscriptions;
        this.tenants = tenants;
        this.plans = plans;
    }

    @Transactional
    public TenantSubscription associate(UUID tenantId, UUID planId,
                                        TenantSubscriptionStatus status,
                                        OffsetDateTime endsAt) {
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        SubscriptionPlan plan = plans.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found: " + planId));

        if (!plan.isActive()) {
            throw new IllegalArgumentException("Subscription plan is not active");
        }

        List<TenantSubscriptionStatus> activeStatuses = List.of(
                TenantSubscriptionStatus.TRIAL,
                TenantSubscriptionStatus.ACTIVE,
                TenantSubscriptionStatus.PAUSED);

        subscriptions.findByTenantIdAndStatusIn(tenantId, activeStatuses).ifPresent(existing -> {
            throw new IllegalArgumentException("Tenant already has an active subscription");
        });

        OffsetDateTime startsAt = OffsetDateTime.now();
        if (endsAt != null && endsAt.isBefore(startsAt)) {
            throw new IllegalArgumentException("Subscription end date cannot precede start date");
        }

        return subscriptions.save(new TenantSubscription(
                tenant, plan, status == null ? TenantSubscriptionStatus.ACTIVE : status,
                startsAt, endsAt));
    }

    @Transactional(readOnly = true)
    public List<TenantSubscription> history(UUID tenantId) {
        return subscriptions.findByTenantId(tenantId);
    }

    @Transactional
    public TenantSubscription pause(UUID subscriptionId) {
        TenantSubscription subscription = get(subscriptionId);
        subscription.pause();
        return subscriptions.save(subscription);
    }

    @Transactional
    public TenantSubscription activate(UUID subscriptionId) {
        TenantSubscription subscription = get(subscriptionId);
        subscription.activate();
        return subscriptions.save(subscription);
    }

    @Transactional
    public TenantSubscription cancel(UUID subscriptionId) {
        TenantSubscription subscription = get(subscriptionId);
        subscription.cancel(OffsetDateTime.now());
        return subscriptions.save(subscription);
    }

    private TenantSubscription get(UUID subscriptionId) {
        return subscriptions.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant subscription not found: " + subscriptionId));
    }
}
