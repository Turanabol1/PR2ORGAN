package com.organdonor.data.entity;

import java.time.LocalDateTime;

public class User extends BaseEntity {

    public enum Role { ADMIN, DOCTOR, OPERATOR }

    private String        username;
    private String        passwordHash;
    private String        email;
    private Integer       roleId;
    private Role          role;
    private LocalDateTime createdAt;
    private boolean       active;

    public User() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getRoleId() { return roleId; }
    public void setRoleId(Integer roleId) { this.roleId = roleId; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
