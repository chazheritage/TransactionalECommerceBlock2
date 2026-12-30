package com.example.ecommerce.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AppUserRoleId implements Serializable {

    @Column(name = "UserID")
    private Integer userId;

    @Column(name = "RoleID")
    private Integer roleId;

    public AppUserRoleId() {
    }

    public AppUserRoleId(Integer userId, Integer roleId) {
        this.userId = userId;
        this.roleId = roleId;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getRoleId() { return roleId; }
    public void setRoleId(Integer roleId) { this.roleId = roleId; }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof AppUserRoleId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(roleId, that.roleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, roleId);
    }
}