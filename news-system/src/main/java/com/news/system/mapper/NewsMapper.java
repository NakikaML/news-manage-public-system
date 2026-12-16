package com.news.system.mapper;

import com.news.system.entity.News;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 新闻数据访问接口
 * @author Bestchickenman
 */
@Mapper
public interface NewsMapper {

    @Insert("INSERT INTO news(title, category, author, summary, content, status, top, created_at, updated_at) " +
            "VALUES(#{title}, #{category}, #{author}, #{summary}, #{content}, #{status}, #{top}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(News news);

    @Update("UPDATE news SET title = #{title}, category = #{category}, author = #{author}, summary = #{summary}, " +
            "content = #{content}, status = #{status}, top = #{top}, updated_at = #{updatedAt}, revision = revision + 1 " +
            "WHERE id = #{id} AND revision = #{revision} AND status IN ('DRAFT', 'PUBLISHED')")
    int update(News news);

    @Select("SELECT id, title, category, author, summary, content, status, top, revision, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news WHERE id = #{id}")
    News selectById(@Param("id") Long id);

    @Select("SELECT id, title, category, author, summary, content, status, top, revision, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news WHERE status = 'PUBLISHED' ORDER BY top DESC, updated_at DESC, id DESC")
    List<News> selectAll();

    @Select("SELECT id, title, category, author, summary, content, status, top, revision, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news WHERE status = 'PUBLISHED' ORDER BY top DESC, updated_at DESC, id DESC LIMIT #{limit}")
    List<News> selectLatest(@Param("limit") int limit);

    @Select("SELECT * FROM news WHERE status = #{status} ORDER BY updated_at, id")
    List<News> queue(@Param("status") String status);

    /** 已禁止的新闻列表（管理员/编辑查看） */
    @Select("SELECT id, title, category, author, summary, content, status, top, revision, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news WHERE status = 'BANNED' ORDER BY updated_at DESC, id DESC")
    List<News> selectBanned();

    /** 禁止新闻：已发布 -> 已禁止（带版本号乐观锁） */
    @Update("UPDATE news SET status = 'BANNED', updated_at = CURRENT_TIMESTAMP, revision = revision + 1 " +
            "WHERE id = #{id} AND status = 'PUBLISHED' AND revision = #{revision}")
    int banNews(@Param("id") Long id, @Param("revision") long revision);

    /** 取消禁止：已禁止 -> 已发布（带版本号乐观锁） */
    @Update("UPDATE news SET status = 'PUBLISHED', updated_at = CURRENT_TIMESTAMP, revision = revision + 1 " +
            "WHERE id = #{id} AND status = 'BANNED' AND revision = #{revision}")
    int unbanNews(@Param("id") Long id, @Param("revision") long revision);

    @Update("UPDATE news SET status = #{target}, updated_at = CURRENT_TIMESTAMP, revision = revision + 1 " +
            "WHERE id = #{id} AND status = #{expected} AND revision = #{revision}")
    int transition(@Param("id") Long id, @Param("revision") long revision,
                   @Param("expected") String expected, @Param("target") String target);

    @Insert("INSERT INTO news_review(news_id, revision, reviewer, result, reason, reviewed_at) " +
            "VALUES(#{id}, #{revision}, #{reviewer}, #{result}, #{reason}, CURRENT_TIMESTAMP)")
    int logReview(@Param("id") Long id, @Param("revision") long revision, @Param("reviewer") String reviewer,
                  @Param("result") String result, @Param("reason") String reason);

    @Select("SELECT reviewer, result, reason, reviewed_at FROM news_review WHERE news_id = #{id} ORDER BY id DESC")
    List<Review> history(@Param("id") Long id);

    record Review(String reviewer, String result, String reason, java.time.LocalDateTime reviewedAt) {}
}
