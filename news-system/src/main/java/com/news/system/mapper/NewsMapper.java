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
 */
@Mapper
public interface NewsMapper {

    @Insert("INSERT INTO news(title, category, author, summary, content, status, top, created_at, updated_at) " +
            "VALUES(#{title}, #{category}, #{author}, #{summary}, #{content}, #{status}, #{top}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(News news);

    @Update("UPDATE news SET title = #{title}, category = #{category}, author = #{author}, summary = #{summary}, " +
            "content = #{content}, status = #{status}, top = #{top}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(News news);

    @Select("SELECT id, title, category, author, summary, content, status, top, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news WHERE id = #{id}")
    News selectById(@Param("id") Long id);

    @Select("SELECT id, title, category, author, summary, content, status, top, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news ORDER BY top DESC, created_at DESC")
    List<News> selectAll();

    @Select("SELECT id, title, category, author, summary, content, status, top, " +
            "created_at AS createdAt, updated_at AS updatedAt FROM news ORDER BY top DESC, created_at DESC LIMIT #{limit}")
    List<News> selectLatest(@Param("limit") int limit);

    @Update("UPDATE news SET status = #{status}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateStatus(News news);
}
