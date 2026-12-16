package com.news.system.common;

/**
 * 新闻状态机：草稿 -> 待审核 -> 已发布；审核驳回后退回编辑；
 * 已发布新闻可被管理员禁止，禁止后可解除。
 * @author lzlzlxlxl
 */
public enum NewsStatus {
    DRAFT("草稿"),
    PENDING("待审核"),
    PUBLISHED("已发布"),
    REJECTED("已驳回"),
    BANNED("已禁止");

    private final String label;

    NewsStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isAuthorEditable() {
        return this == DRAFT || this == REJECTED;
    }

    public boolean isPublic() {
        return this == PUBLISHED;
    }

    public static NewsStatus parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return NewsStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
