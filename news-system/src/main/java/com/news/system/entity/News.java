package com.news.system.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 新闻实体，对应表 news
 * @author Bestchickenman
 */
public class News {

    /** 主键 */
    private Long id;

    /** 标题 */
    @NotBlank(message = "新闻标题不能为空")
    @Size(max = 200, message = "新闻标题不能超过200个字符")
    private String title;

    /** 栏目/分类 */
    @NotEmpty(message = "请选择新闻栏目")
    private String category;

    /** 作者 */
    @Size(max = 50, message = "作者不能超过50个字符")
    private String author;

    /** 摘要 */
    @Size(max = 500, message = "摘要不能超过500个字符")
    private String summary;

    /** 正文 */
    @NotBlank(message = "新闻正文不能为空")
    private String content;

    /** 状态：DRAFT 草稿 / PENDING 待审核 / PUBLISHED 已发布 / BANNED 已禁止 */
    private String status;

    private Long revision;

    public Long getRevision() { return revision; }
    public void setRevision(Long revision) { this.revision = revision; }

    /** 是否置顶 */
    private Boolean top;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getTop() {
        return top;
    }

    public void setTop(Boolean top) {
        this.top = top;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
