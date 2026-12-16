package com.news.system.entity;

import java.time.LocalDateTime;

/**
 * 新闻栏目（分栏）。
 * @author lzlzlxlxl
 */
public class Category {

    private Long id;
    private String name;
    private Integer sortNo;
    private LocalDateTime createdAt;
    /** 该栏目下的新闻数量，仅管理页面查询使用。 */
    private Long newsCount;
    /** 该栏目下已发布新闻数量，前台分栏使用。 */
    private Long publicNewsCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getNewsCount() {
        return newsCount;
    }

    public void setNewsCount(Long newsCount) {
        this.newsCount = newsCount;
    }

    public Long getPublicNewsCount() {
        return publicNewsCount;
    }

    public void setPublicNewsCount(Long publicNewsCount) {
        this.publicNewsCount = publicNewsCount;
    }
}
