package com.news.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 新增/修改新闻的表单对象。状态不在此表单中提交，由工作流控制。
 * @author lzlzlxlxl
 */
public class NewsForm {

    @NotBlank(message = "新闻标题不能为空")
    @Size(min = 4, max = 200, message = "新闻标题长度需在 4 到 200 个字符之间")
    private String title;

    @NotBlank(message = "请选择新闻栏目")
    private String category;

    @Size(max = 50, message = "作者不能超过 50 个字符")
    private String author;

    @Size(max = 500, message = "摘要不能超过 500 个字符")
    private String summary;

    @NotBlank(message = "新闻正文不能为空")
    @Size(max = 20000, message = "正文不能超过 20000 个字符")
    private String content;

    private Boolean top = Boolean.FALSE;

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

    public Boolean getTop() {
        return top;
    }

    public void setTop(Boolean top) {
        this.top = top;
    }
}
