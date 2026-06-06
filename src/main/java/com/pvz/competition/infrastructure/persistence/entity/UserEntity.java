package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.UserRole;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserEntity extends BaseEntity {

    @Column(name = "display_name")
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.VIEWER;

    @Column(unique = true, length = 64)
    private String credential;

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public String getCredential() { return credential; }
    public void setCredential(String credential) { this.credential = credential; }
}
