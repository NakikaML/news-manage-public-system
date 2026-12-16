package com.news.system.service;

import com.news.system.entity.News;

import java.util.List;

/**
 * 新闻业务接口
 */
public interface NewsService {

    /** 新增新闻，返回主键 */
    Long addNews(News news);

    /** 修改新闻 */
    void updateNews(News news);

    /** 按主键查询 */
    News getById(Long id);

    /** 查询全部新闻（后台） */
    List<News> listAll();

    /** 查询最新新闻（首页展示） */
    List<News> listLatest(int limit);

    /** 修改新闻状态 */
    void changeStatus(Long id, String status);
}
