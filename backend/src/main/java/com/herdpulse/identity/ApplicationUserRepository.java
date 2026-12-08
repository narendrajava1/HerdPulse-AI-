package com.herdpulse.identity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationUserRepository extends JpaRepository<ApplicationUser, UUID> {
    Optional<ApplicationUser> findByTenantIdAndCognitoSubject(UUID tenantId, String cognitoSubject);
    Optional<ApplicationUser> findByTenantIdAndEmailIgnoreCase(UUID tenantId, String email);
    boolean existsByTenantIdAndCognitoSubject(UUID tenantId, String cognitoSubject);
}
