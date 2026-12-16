package com.news.system.mapper;

import com.news.system.common.NewsStatus;
import com.news.system.entity.News;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻数据访问接口。SQL 主体集中在 mapper/NewsMapper.xml 中，
 * 便于维护动态条件、排序以及工作流中的条件更新。
 * @author Bestchickenman
 */
@Mapper
public interface NewsMapper {

    int insert(News news);

    int update(News news);

    News selectById(@Param("id") Long id);

    int submit(@Param("id") Long id, @Param("operatorId") Long operatorId, @Param("now") LocalDateTime now);

    int approve(@Param("id") Long id, @Param("operatorId") Long operatorId, @Param("now") LocalDateTime now);

    int reject(@Param("id") Long id, @Param("operatorId") Long operatorId, @Param("now") LocalDateTime now);

    int ban(@Param("id") Long id, @Param("operatorId") Long operatorId,
            @Param("reason") String reason, @Param("now") LocalDateTime now);

    int unban(@Param("id") Long id, @Param("operatorId") Long operatorId, @Param("now") LocalDateTime now);

    int incrementViews(@Param("id") Long id);

    int incrementCommentCount(@Param("id") Long id);

    int decrementCommentCount(@Param("id") Long id);

    long countAll();

    long countByStatus(@Param("status") NewsStatus status);

    long countByCategory(@Param("category") String category);

    long countPublished(@Param("category") String category);

    List<News> selectLatestPublished(@Param("limit") int limit);

    List<News> selectPublishedList(@Param("category") String category,
                                   @Param("offset") int offset, @Param("size") int size);

    List<News> selectPublishedByCategory(@Param("category") String category, @Param("limit") int limit);

    List<News> selectRelated(@Param("category") String category, @Param("excludeId") Long excludeId,
                             @Param("limit") int limit);

    List<News> selectManageList(@Param("status") NewsStatus status, @Param("category") String category,
                                @Param("keyword") String keyword, @Param("createdBy") Long createdBy,
                                @Param("offset") int offset, @Param("size") int size);

    long countManageList(@Param("status") NewsStatus status, @Param("category") String category,
                         @Param("keyword") String keyword, @Param("createdBy") Long createdBy);

    List<News> searchPublished(@Param("terms") List<String> terms, @Param("category") String category,
                               @Param("start") LocalDateTime start,
                               @Param("endExclusive") LocalDateTime endExclusive,
                               @Param("sort") String sort, @Param("offset") int offset, @Param("size") int size);

    long countSearchPublished(@Param("terms") List<String> terms, @Param("category") String category,
                              @Param("start") LocalDateTime start,
                              @Param("endExclusive") LocalDateTime endExclusive);

    int updateCategoryName(@Param("oldName") String oldName, @Param("newName") String newName);
}
