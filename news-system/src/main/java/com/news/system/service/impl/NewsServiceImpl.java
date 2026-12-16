package com.news.system.service.impl;

import com.news.system.entity.News;
import com.news.system.mapper.NewsMapper;
import com.news.system.service.NewsService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻业务实现
 */
@Service
public class NewsServiceImpl implements NewsService {

    private final NewsMapper newsMapper;

    public NewsServiceImpl(NewsMapper newsMapper) {
        this.newsMapper = newsMapper;
    }

    @Override
    public Long addNews(News news) {
        LocalDateTime now = LocalDateTime.now();
        news.setCreatedAt(now);
        news.setUpdatedAt(now);
        if (news.getStatus() == null || news.getStatus().isBlank()) {
            news.setStatus("DRAFT");
        }
        if (news.getTop() == null) {
            news.setTop(Boolean.FALSE);
        }
        newsMapper.insert(news);
        return news.getId();
    }

    @Override
    public void updateNews(News news) {
        News existing = newsMapper.selectById(news.getId());
        if (existing == null) {
            throw new IllegalArgumentException("新闻不存在，无法修改");
        }
        news.setUpdatedAt(LocalDateTime.now());
        if (news.getStatus() == null || news.getStatus().isBlank()) {
            news.setStatus(existing.getStatus());
        }
        if (news.getTop() == null) {
            news.setTop(existing.getTop());
        }
        if (news.getCreatedAt() == null) {
            news.setCreatedAt(existing.getCreatedAt());
        }
        newsMapper.update(news);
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

    @Override
    public void changeStatus(Long id, String status) {
        News news = new News();
        news.setId(id);
        news.setStatus(status);
        news.setUpdatedAt(LocalDateTime.now());
        newsMapper.updateStatus(news);
    }
}
