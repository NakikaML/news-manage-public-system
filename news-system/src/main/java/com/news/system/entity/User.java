package com.news.system.entity;

/**
 * 系统用户实体，对应表 sys_user
 */
public class User {

    /** 主键 */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 密码（BCrypt 加密后存储） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 角色：ADMIN 管理员 / EDITOR 编辑 / USER 普通用户 */
    private String role;

    /** 是否启用：1 启用 / 0 禁用 */
    private Integer enabled;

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }
}
