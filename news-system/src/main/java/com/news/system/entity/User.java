package com.news.system.entity;

import com.news.system.common.Role;

import java.time.LocalDateTime;

/**
 * 系统用户，对应 sys_user 表。
 * 密码使用 Spring Security 的 BCryptPasswordEncoder 加密后保存。
 * @author lzlzlxlxl
 */
public class User {

    private Long id;
    private String username;
    /** BCrypt 密文。 */
    private String password;
    private String nickname;
    private Role role;
    private Boolean enabled;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
