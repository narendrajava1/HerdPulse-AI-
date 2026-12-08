package com.herdpulse.authorization;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RoleService {
    private final RoleRepository roles;

    public RoleService(RoleRepository roles) {
        this.roles = roles;
    }

    @Transactional
    public Role create(RoleCode code, String name, String description) {
        if (code == null) {
            throw new IllegalArgumentException("Role code must not be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Role name must not be blank");
        }
        if (roles.existsByCode(code)) {
            throw new IllegalArgumentException("A role with this code already exists");
        }
        return roles.save(new Role(code, name.trim(), description));
    }

    @Transactional(readOnly = true)
    public Role getByCode(RoleCode code) {
        return roles.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + code));
    }

    @Transactional
    public Role deactivate(UUID roleId) {
        Role role = roles.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleId));
        role.deactivate();
        return roles.save(role);
    }
}
