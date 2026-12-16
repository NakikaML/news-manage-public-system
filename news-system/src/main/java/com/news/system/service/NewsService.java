package com.news.system.service;

import com.news.system.entity.News;

import java.util.List;

/**
 * 新闻业务接口
 * @author Bestchickenman
 */
public interface NewsService {

    /** 新增新闻，返回主键 */
    Long addNews(News news);

    /** 修改新闻 */
    void updateNews(News news);

    /** 按主键查询 */
    News getById(Long id);

    /** 查询已发布新闻 */
    List<News> listAll();

    /** 查询最新新闻（首页展示） */
    List<News> listLatest(int limit);

    List<News> queue(String status);
    List<com.news.system.mapper.NewsMapper.Review> history(Long id);
    void changeStatus(Long id, long revision, String status, String reason);
}
