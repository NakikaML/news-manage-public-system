package com.news.system.entity;

import com.news.system.common.AuditAction;
import com.news.system.common.NewsStatus;

import java.time.LocalDateTime;

/**
 * 新闻审计日志，记录提交、审核、禁止等关键动作。
 * @author lzlzlxlxl
 */
public class NewsAuditLog {

    private Long id;
    private Long newsId;
    private AuditAction action;
    private NewsStatus fromStatus;
    private NewsStatus toStatus;
    private Long operatorId;
    private String remark;
    private LocalDateTime createdAt;

    private String operatorName;
    private String newsTitle;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNewsId() {
        return newsId;
    }

    public void setNewsId(Long newsId) {
        this.newsId = newsId;
    }

    public AuditAction getAction() {
        return action;
    }

    public void setAction(AuditAction action) {
        this.action = action;
    }

    public NewsStatus getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(NewsStatus fromStatus) {
        this.fromStatus = fromStatus;
    }

    public NewsStatus getToStatus() {
        return toStatus;
    }

    public void setToStatus(NewsStatus toStatus) {
        this.toStatus = toStatus;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getNewsTitle() {
        return newsTitle;
    }

    public void setNewsTitle(String newsTitle) {
        this.newsTitle = newsTitle;
    }
}
