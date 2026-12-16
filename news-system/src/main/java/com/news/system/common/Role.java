package com.news.system.common;

/**
 * 系统角色。管理员负责审核与禁止，编辑负责采编，读者负责浏览与评论。
 * @author lzlzlxlxl
 */
public enum Role {
    ADMIN("管理员"),
    EDITOR("编辑"),
    USER("读者");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
