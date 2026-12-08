package com.herdpulse.tenant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class SubscriptionPlanService {
    private final SubscriptionPlanRepository plans;

    public SubscriptionPlanService(SubscriptionPlanRepository plans) {
        this.plans = plans;
    }

    @Transactional
    public SubscriptionPlan create(String code, String name, String description,
                                   Map<String, Object> limits,
                                   Map<String, Object> entitlements) {
        String normalizedCode = normalizeCode(code);
        if (normalizedCode.isEmpty()) {
            throw new IllegalArgumentException("Subscription plan code must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Subscription plan name must not be blank");
        }
        if (plans.existsByCodeIgnoreCase(normalizedCode)) {
            throw new IllegalArgumentException("A subscription plan with this code already exists");
        }
        return plans.save(new SubscriptionPlan(normalizedCode, name.trim(), description, limits, entitlements));
    }

    @Transactional
    public SubscriptionPlan deactivate(UUID planId) {
        SubscriptionPlan plan = plans.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found: " + planId));
        plan.deactivate();
        return plans.save(plan);
    }

    private String normalizeCode(String code) {
        if (code == null) {
            return "";
        }
        return code.trim().toUpperCase().replaceAll("[^A-Z0-9_-]", "_");
    }
}
