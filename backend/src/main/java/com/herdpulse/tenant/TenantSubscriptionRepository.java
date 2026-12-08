package com.herdpulse.tenant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantSubscriptionRepository extends JpaRepository<TenantSubscription, UUID> {
    Optional<TenantSubscription> findByTenantIdAndStatusIn(
            UUID tenantId, List<TenantSubscriptionStatus> statuses);
    List<TenantSubscription> findByTenantId(UUID tenantId);
}
