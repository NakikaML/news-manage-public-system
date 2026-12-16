package com.news.system.entity;

/**
 * 热门搜索词统计结果。
 * @author lzlzlxlxl
 */
public class HotKeyword {

    private String keyword;
    private Long count;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
