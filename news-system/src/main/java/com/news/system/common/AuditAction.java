package com.news.system.common;

/**
 * 与新闻生命周期相关的审计动作。
 * @author lzlzlxlxl
 */
public enum AuditAction {
    CREATE("创建草稿"),
    UPDATE("修改内容"),
    SUBMIT("提交审核"),
    APPROVE("审核通过并发布"),
    REJECT("审核驳回"),
    BAN("禁止发布"),
    UNBAN("解除禁止");

    private final String label;

    AuditAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
