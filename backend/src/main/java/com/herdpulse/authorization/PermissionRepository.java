package com.herdpulse.authorization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    Optional<Permission> findByCode(String code);
    Optional<Permission> findByResourceAndAction(String resource, PermissionAction action);
    boolean existsByCode(String code);
}
