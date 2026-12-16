package com.news.system.service.impl;

import com.news.system.entity.News;
import com.news.system.mapper.NewsMapper;
import com.news.system.service.NewsService;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻业务实现
 * @author Bestchickenman
 */
@Service
public class NewsServiceImpl implements NewsService {

    private final NewsMapper newsMapper;

    public NewsServiceImpl(NewsMapper newsMapper) {
        this.newsMapper = newsMapper;
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public Long addNews(News news) {
        LocalDateTime now = LocalDateTime.now();
        news.setCreatedAt(now);
        news.setUpdatedAt(now);
        validateSubmission(news);
        if (news.getTop() == null) {
            news.setTop(Boolean.FALSE);
        }
        newsMapper.insert(news);
        return news.getId();
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public void updateNews(News news) {
        News existing = newsMapper.selectById(news.getId());
        if (existing == null) {
            throw new IllegalArgumentException("新闻不存在，无法修改");
        }
        news.setUpdatedAt(LocalDateTime.now());
        validateSubmission(news);
        if (news.getTop() == null) {
            news.setTop(existing.getTop());
        }
        if (news.getCreatedAt() == null) {
            news.setCreatedAt(existing.getCreatedAt());
        }
        checkChanged(newsMapper.update(news));
    }

    @Override
    public News getById(Long id) {
        return newsMapper.selectById(id);
    }

    @Override
    public List<News> listAll() {
        return newsMapper.selectAll();
    }

    @Override
    public List<News> listLatest(int limit) {
        return newsMapper.selectLatest(limit);
    }

    private static void validateSubmission(News news) {
        if (news.getStatus() == null) news.setStatus("DRAFT");
        if (!"DRAFT".equals(news.getStatus()) && !"PENDING".equals(news.getStatus())) {
            throw new IllegalArgumentException("只能保存为草稿或提交审核");
        }
    }

    private static void checkChanged(int rows) {
        if (rows != 1) throw new IllegalArgumentException("稿件状态或版本已变化，请刷新后重新操作");
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public List<News> queue(String status) {
        if (!List.of("PENDING", "DRAFT", "BANNED").contains(status))
            throw new IllegalArgumentException("无效的稿件状态");
        return newsMapper.queue(status);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public List<NewsMapper.Review> history(Long id) {
        return newsMapper.history(id);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or (hasRole('EDITOR') and #p2 == 'PENDING')")
    public void changeStatus(Long id, long revision, String status, String reason) {
        String note = reason == null ? "" : reason.strip();
        if (note.length() > 500) throw new IllegalArgumentException("审核意见不能超过500字");
        String expected = switch (status) {
            case "PENDING" -> "DRAFT";
            case "PUBLISHED" -> "PENDING";
            case "DRAFT" -> {
                if (note.isBlank()) throw new IllegalArgumentException("请填写退回理由");
                yield "PENDING";
            }
            case "BANNED" -> "PUBLISHED";
            default -> throw new IllegalArgumentException("不支持的稿件状态");
        };
        checkChanged(newsMapper.transition(id, revision, expected, status));
        if ("PENDING".equals(expected)) {
            String reviewer = SecurityContextHolder.getContext().getAuthentication().getName();
            checkChanged(newsMapper.logReview(id, revision, reviewer, status, note));
        }
    }
}
