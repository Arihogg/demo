package com.example.demo.model;

import java.time.LocalDateTime;

/** 站点注册用户。密码只保存 BCrypt 哈希，不保存明文。 */
public class AppUser {
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    private Long id;
    private String username;
    private String passwordHash;
    private String role = ROLE_USER;
    private boolean enabled;
    private LocalDateTime createdAt;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
