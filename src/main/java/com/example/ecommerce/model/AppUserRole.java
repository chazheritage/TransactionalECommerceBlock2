package com.example.ecommerce.model;

import jakarta.persistence.*;

@Entity
@Table(name = "AppUserRole")
public class AppUserRole {

    @EmbeddedId
    private AppUserRoleId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "UserID")
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roleId")
    @JoinColumn(name = "RoleID")
    private AppRole role;

    public AppUserRoleId getId() { return id; }
    public void setId(AppUserRoleId id) { this.id = id; }

    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }

    public AppRole getRole() { return role; }
    public void setRole(AppRole role) { this.role = role; }
}