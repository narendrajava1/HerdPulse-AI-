package com.herdpulse.identity;

import com.herdpulse.tenant.Tenant;
import com.herdpulse.tenant.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ApplicationUserService {
    private final ApplicationUserRepository users;
    private final TenantRepository tenants;

    public ApplicationUserService(ApplicationUserRepository users, TenantRepository tenants) {
        this.users = users;
        this.tenants = tenants;
    }

    @Transactional
    public ApplicationUser create(UUID tenantId, String cognitoSubject, String email, String displayName) {
        if (cognitoSubject == null || cognitoSubject.isBlank()) {
            throw new IllegalArgumentException("Cognito subject must not be blank");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be blank");
        }

        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        if (users.existsByTenantIdAndCognitoSubject(tenantId, cognitoSubject.trim())) {
            throw new IllegalArgumentException("A user with this Cognito subject already exists in the tenant");
        }
        if (users.findByTenantIdAndEmailIgnoreCase(tenantId, email.trim()).isPresent()) {
            throw new IllegalArgumentException("A user with this email already exists in the tenant");
        }

        return users.save(new ApplicationUser(
                tenant,
                cognitoSubject.trim(),
                email.trim().toLowerCase(),
                displayName == null ? null : displayName.trim()));
    }

    @Transactional
    public ApplicationUser disable(UUID userId) {
        ApplicationUser user = get(userId);
        user.disable();
        return users.save(user);
    }

    @Transactional
    public ApplicationUser activate(UUID userId) {
        ApplicationUser user = get(userId);
        user.activate();
        return users.save(user);
    }

    private ApplicationUser get(UUID userId) {
        return users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Application user not found: " + userId));
    }
}
