package com.news.system.service;

import com.news.system.common.PageResult;
import com.news.system.dto.CommentForm;
import com.news.system.dto.LoginUser;
import com.news.system.entity.Comment;

import java.util.List;

/**
 * 新闻评论的发布、取消与管理查询。
 * @author lzlzlxlxl
 */
public interface CommentService {

    Long addComment(Long newsId, CommentForm form, LoginUser user);

    /**
     * 取消评论（逻辑删除），返回所属新闻编号，便于页面跳回。
     */
    Long deleteComment(Long commentId, LoginUser user);

    List<Comment> listVisibleByNewsId(Long newsId);

    PageResult<Comment> listAdmin(int page, int size);

    long countAll();
}
