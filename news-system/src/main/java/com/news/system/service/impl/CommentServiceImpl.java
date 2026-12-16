package com.news.system.service.impl;

import com.news.system.common.BusinessException;
import com.news.system.common.ForbiddenException;
import com.news.system.common.NewsStatus;
import com.news.system.common.NotFoundException;
import com.news.system.common.PageResult;
import com.news.system.dto.CommentForm;
import com.news.system.dto.LoginUser;
import com.news.system.entity.Comment;
import com.news.system.entity.News;
import com.news.system.mapper.CommentMapper;
import com.news.system.mapper.NewsMapper;
import com.news.system.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论模块实现。
 * 评论发布与评论数递增、评论取消与评论数递减分别处于同一事务中。
 * @author lzlzlxlxl
 */
@Service
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private static final int PAGE_SIZE = 10;

    private final CommentMapper commentMapper;
    private final NewsMapper newsMapper;

    public CommentServiceImpl(CommentMapper commentMapper, NewsMapper newsMapper) {
        this.commentMapper = commentMapper;
        this.newsMapper = newsMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addComment(Long newsId, CommentForm form, LoginUser user) {
        if (user == null) {
            throw new ForbiddenException("请先登录后再发表评论");
        }
        if (form == null || form.getContent() == null) {
            throw new BusinessException("评论内容不能为空");
        }
        String content = form.getContent().trim();
        if (content.length() < 2 || content.length() > 500) {
            throw new BusinessException("评论内容长度需在 2 到 500 个字符之间");
        }
        LocalDateTime now = LocalDateTime.now();
        // 条件更新同时完成“新闻已发布”校验与评论数 +1，避免并发下的状态竞争
        int updated = newsMapper.incrementCommentCount(newsId);
        if (updated != 1) {
            throw new BusinessException("新闻不存在或尚未发布，暂时无法评论");
        }
        Comment comment = new Comment();
        comment.setNewsId(newsId);
        comment.setUserId(user.getId());
        comment.setContent(content);
        comment.setDeleted(Boolean.FALSE);
        comment.setCreatedAt(now);
        comment.setUpdatedAt(now);
        if (commentMapper.insert(comment) != 1) {
            throw new BusinessException("评论保存失败，请稍后重试");
        }
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long deleteComment(Long commentId, LoginUser user) {
        if (user == null) {
            throw new ForbiddenException("请先登录");
        }
        Comment comment = commentMapper.selectByIdForUpdate(commentId);
        if (comment == null) {
            throw new NotFoundException("评论不存在");
        }
        if (!user.isAdmin() && !user.getId().equals(comment.getUserId())) {
            throw new ForbiddenException("只能取消自己发表的评论");
        }
        if (Boolean.TRUE.equals(comment.getDeleted())) {
            throw new BusinessException("该评论已取消");
        }
        LocalDateTime now = LocalDateTime.now();
        if (commentMapper.markDeleted(commentId, now) != 1) {
            throw new BusinessException("评论状态已变化，请刷新后重试");
        }
        if (newsMapper.decrementCommentCount(comment.getNewsId()) != 1) {
            throw new BusinessException("评论数同步失败，请稍后重试");
        }
        return comment.getNewsId();
    }

    @Override
    public List<Comment> listVisibleByNewsId(Long newsId) {
        return commentMapper.selectVisibleByNewsId(newsId);
    }

    @Override
    public PageResult<Comment> listAdmin(int page, int size) {
        int pageSize = normalizeSize(size);
        long total = commentMapper.countAll();
        int normalizedPage = normalizePage(page, total, pageSize);
        int offset = (normalizedPage - 1) * pageSize;
        List<Comment> content = commentMapper.selectAdminList(offset, pageSize);
        return new PageResult<>(content, total, normalizedPage, pageSize);
    }

    @Override
    public long countAll() {
        return commentMapper.countAll();
    }

    private int normalizeSize(int size) {
        return size <= 0 || size > 50 ? PAGE_SIZE : size;
    }

    private int normalizePage(int page, long total, int size) {
        int totalPages = (int) Math.ceil(total / (double) size);
        int normalized = Math.max(1, page);
        if (totalPages > 0) {
            normalized = Math.min(normalized, totalPages);
        }
        return normalized;
    }
}
