package com.news.system.common;

/**
 * Session 属性名统一在此维护，避免魔法字符串散落。
 * @author lzlzlxlxl
 */
public final class SessionKeys {

    public static final String CURRENT_USER = "currentUser";
    public static final String RECENT_SEARCHES = "recentSearches";

    private SessionKeys() {
    }
}
