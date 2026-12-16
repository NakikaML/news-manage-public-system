package com.news.system.dto;

import java.time.LocalDateTime;

/**
 * 搜索结果视图对象。titleHtml / summaryHtml 已经过 HTML 转义和关键词高亮处理。
 * @author lzlzlxlxl
 */
public class SearchItem {

    private final Long id;
    private final String category;
    private final String titleHtml;
    private final String summaryHtml;
    private final String author;
    private final LocalDateTime publishedAt;
    private final Long views;
    private final Integer commentCount;

    public SearchItem(Long id, String category, String titleHtml, String summaryHtml,
                      String author, LocalDateTime publishedAt, Long views, Integer commentCount) {
        this.id = id;
        this.category = category;
        this.titleHtml = titleHtml;
        this.summaryHtml = summaryHtml;
        this.author = author;
        this.publishedAt = publishedAt;
        this.views = views;
        this.commentCount = commentCount;
    }

    public Long getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getTitleHtml() {
        return titleHtml;
    }

    public String getSummaryHtml() {
        return summaryHtml;
    }

    public String getAuthor() {
        return author;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public Long getViews() {
        return views;
    }

    public Integer getCommentCount() {
        return commentCount;
    }
}
