package com.news.system.service;

import com.news.system.common.NewsStatus;
import com.news.system.common.PageResult;
import com.news.system.dto.LoginUser;
import com.news.system.dto.NewsForm;
import com.news.system.entity.News;
import com.news.system.entity.NewsAuditLog;

import java.util.List;

/**
 * 新闻采编、审核发布、禁止以及前台展示查询。
 * @author Bestchickenman
 */
public interface NewsService {

    PageResult<News> listPublished(String category, int page, int size);

    List<News> listLatestPublished(int limit);

    List<News> listByCategory(String category, int limit);

    List<News> listRelated(Long newsId, String category, int limit);

    PageResult<News> listManage(NewsStatus status, String category, String keyword,
                                LoginUser operator, int page, int size);

    News getDetail(Long id, LoginUser currentUser);

    News getForEdit(Long id, LoginUser operator);

    Long addNews(NewsForm form, LoginUser operator);

    void updateNews(Long id, NewsForm form, LoginUser operator);

    void submitForReview(Long id, LoginUser operator);

    void approve(Long id, LoginUser reviewer, String remark);

    void reject(Long id, LoginUser reviewer, String remark);

    void ban(Long id, LoginUser admin, String reason);

    void unban(Long id, LoginUser admin);

    long countAll();

    long countByStatus(NewsStatus status);

    List<NewsAuditLog> listRecentAudits(int limit);

    List<NewsAuditLog> listAudits(Long newsId);
}
