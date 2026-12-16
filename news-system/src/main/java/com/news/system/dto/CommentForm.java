package com.news.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 发表评论表单。
 * @author lzlzlxlxl
 */
public class CommentForm {

    @NotBlank(message = "评论内容不能为空")
    @Size(min = 2, max = 500, message = "评论内容长度需在 2 到 500 个字符之间")
    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
