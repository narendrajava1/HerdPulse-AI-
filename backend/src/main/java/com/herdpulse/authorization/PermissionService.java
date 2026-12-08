package com.herdpulse.authorization;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PermissionService {
    private final PermissionRepository permissions;

    public PermissionService(PermissionRepository permissions) {
        this.permissions = permissions;
    }

    @Transactional
    public Permission create(String code, String name, String description,
                             String resource, PermissionAction action) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Permission code must not be blank");
        }
        if (resource == null || resource.isBlank()) {
            throw new IllegalArgumentException("Permission resource must not be blank");
        }
        if (action == null) {
            throw new IllegalArgumentException("Permission action must not be null");
        }

        String normalizedCode = code.trim().toUpperCase().replace(' ', '_');
        if (permissions.existsByCode(normalizedCode)) {
            throw new IllegalArgumentException("A permission with this code already exists");
        }
        if (permissions.findByResourceAndAction(resource.trim().toLowerCase(), action).isPresent()) {
            throw new IllegalArgumentException("A permission for this resource and action already exists");
        }

        return permissions.save(new Permission(
                normalizedCode,
                name == null || name.isBlank() ? normalizedCode : name.trim(),
                description,
                resource.trim().toLowerCase(),
                action));
    }

    @Transactional(readOnly = true)
    public Permission getByCode(String code) {
        return permissions.findByCode(code == null ? "" : code.trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + code));
    }

    @Transactional
    public Permission deactivate(UUID permissionId) {
        Permission permission = permissions.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + permissionId));
        permission.deactivate();
        return permissions.save(permission);
    }
}
