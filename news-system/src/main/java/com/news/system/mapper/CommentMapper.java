package com.news.system.mapper;

import com.news.system.entity.Comment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻评论数据访问接口。
 * @author lzlzlxlxl
 */
@Mapper
public interface CommentMapper {

    @Insert("INSERT INTO news_comment(news_id, user_id, content, deleted, created_at, updated_at) " +
            "VALUES(#{newsId}, #{userId}, #{content}, #{deleted}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    @Select("SELECT id, news_id AS newsId, user_id AS userId, content, deleted, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news_comment WHERE id = #{id} FOR UPDATE")
    Comment selectByIdForUpdate(@Param("id") Long id);

    @Select("SELECT c.id, c.news_id AS newsId, c.user_id AS userId, c.content, c.deleted, " +
            "c.created_at AS createdAt, c.updated_at AS updatedAt, " +
            "u.username AS username, u.nickname AS displayName " +
            "FROM news_comment c JOIN sys_user u ON u.id = c.user_id " +
            "WHERE c.news_id = #{newsId} AND c.deleted = 0 " +
            "ORDER BY c.created_at DESC, c.id DESC")
    List<Comment> selectVisibleByNewsId(@Param("newsId") Long newsId);

    @Select("SELECT c.id, c.news_id AS newsId, c.user_id AS userId, c.content, c.deleted, " +
            "c.created_at AS createdAt, c.updated_at AS updatedAt, " +
            "u.username AS username, u.nickname AS displayName, n.title AS newsTitle " +
            "FROM news_comment c JOIN sys_user u ON u.id = c.user_id JOIN news n ON n.id = c.news_id " +
            "ORDER BY c.created_at DESC, c.id DESC LIMIT #{offset}, #{size}")
    List<Comment> selectAdminList(@Param("offset") int offset, @Param("size") int size);

    @Select("SELECT COUNT(*) FROM news_comment")
    long countAll();

    @Update("UPDATE news_comment SET deleted = 1, updated_at = #{now} WHERE id = #{id} AND deleted = 0")
    int markDeleted(@Param("id") Long id, @Param("now") LocalDateTime now);
}
