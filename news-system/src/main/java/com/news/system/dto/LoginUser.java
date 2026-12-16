package com.news.system.dto;

import com.news.system.common.Role;

import java.io.Serializable;

/**
 * 放入 Session 的轻量登录用户对象，不包含密码散列。
 * @author lzlzlxlxl
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String username;
    private final String displayName;
    private final Role role;

    public LoginUser(Long id, String username, String displayName, Role role) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Role getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isEditor() {
        return role == Role.EDITOR;
    }

    public boolean isStaff() {
        return role == Role.ADMIN || role == Role.EDITOR;
    }

    public String getRoleLabel() {
        return role == null ? "" : role.getLabel();
    }
}
