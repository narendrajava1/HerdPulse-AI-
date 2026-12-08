package com.herdpulse.tenant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<SubscriptionPlan> findByCodeIgnoreCase(String code);
}
