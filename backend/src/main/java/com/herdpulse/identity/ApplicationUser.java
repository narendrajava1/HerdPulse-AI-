package com.herdpulse.identity;

import com.herdpulse.tenant.Tenant;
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
@Table(name = "users")
public class ApplicationUser {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(name = "cognito_subject", nullable = false, length = 255)
    private String cognitoSubject;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected ApplicationUser() {
    }

    public ApplicationUser(Tenant tenant, String cognitoSubject, String email, String displayName) {
        this.id = UUID.randomUUID();
        this.tenant = tenant;
        this.cognitoSubject = cognitoSubject;
        this.email = email;
        this.displayName = displayName;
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

    public void disable() { status = UserStatus.DISABLED; updatedAt = OffsetDateTime.now(); }
    public void invite() { status = UserStatus.INVITED; updatedAt = OffsetDateTime.now(); }
    public void activate() { status = UserStatus.ACTIVE; updatedAt = OffsetDateTime.now(); }
    public void delete() { status = UserStatus.DELETED; updatedAt = OffsetDateTime.now(); }

    public UUID getId() { return id; }
    public Tenant getTenant() { return tenant; }
    public String getCognitoSubject() { return cognitoSubject; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public UserStatus getStatus() { return status; }
}
