package com.edumanage.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "app_users")
public class AppUser {
    @Id
    private UUID id;
    @Column(name="tenant_id", nullable=false)
    private UUID tenantId;
    @Column(name="full_name", nullable=false)
    private String fullName;
    @Column(nullable=false)
    private String email;
    @Column(name="password_hash", nullable=false)
    private String passwordHash;
    @Column(nullable=false)
    private String role;
    @Column(nullable=false)
    private boolean active;
    @Column(name="created_at", nullable=false)
    private Instant createdAt;

    protected AppUser() {}
    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }

    public static AppUser create(UUID tenantId, String fullName, String email, String passwordHash, String role) {
        AppUser user = new AppUser();
        user.id = UUID.randomUUID();
        user.tenantId = tenantId;
        user.fullName = fullName;
        user.email = email.toLowerCase();
        user.passwordHash = passwordHash;
        user.role = role;
        user.active = true;
        user.createdAt = Instant.now();
        return user;
    }
}
