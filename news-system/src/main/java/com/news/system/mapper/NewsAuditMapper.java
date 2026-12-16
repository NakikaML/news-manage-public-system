package com.news.system.mapper;

import com.news.system.entity.NewsAuditLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 新闻审计日志数据访问接口。
 * @author lzlzlxlxl
 */
@Mapper
public interface NewsAuditMapper {

    @Insert("INSERT INTO news_audit(news_id, action, from_status, to_status, operator_id, remark, created_at) " +
            "VALUES(#{newsId}, #{action}, #{fromStatus}, #{toStatus}, #{operatorId}, #{remark}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NewsAuditLog log);

    @Select("SELECT a.id, a.news_id AS newsId, a.action, a.from_status AS fromStatus, " +
            "a.to_status AS toStatus, a.operator_id AS operatorId, a.remark, a.created_at AS createdAt, " +
            "u.nickname AS operatorName, n.title AS newsTitle " +
            "FROM news_audit a JOIN sys_user u ON u.id = a.operator_id JOIN news n ON n.id = a.news_id " +
            "ORDER BY a.created_at DESC, a.id DESC LIMIT #{limit}")
    List<NewsAuditLog> findRecent(@Param("limit") int limit);

    @Select("SELECT a.id, a.news_id AS newsId, a.action, a.from_status AS fromStatus, " +
            "a.to_status AS toStatus, a.operator_id AS operatorId, a.remark, a.created_at AS createdAt, " +
            "u.nickname AS operatorName, n.title AS newsTitle " +
            "FROM news_audit a JOIN sys_user u ON u.id = a.operator_id JOIN news n ON n.id = a.news_id " +
            "WHERE a.news_id = #{newsId} ORDER BY a.created_at DESC, a.id DESC")
    List<NewsAuditLog> findByNewsId(@Param("newsId") Long newsId);
}
