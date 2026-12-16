package com.news.system.mapper;

import com.news.system.entity.HotKeyword;
import com.news.system.entity.SearchLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 搜索日志与热搜词统计。
 * @author lzlzlxlxl
 */
@Mapper
public interface SearchLogMapper {

    @Insert("INSERT INTO search_log(keyword, user_id, created_at) VALUES(#{keyword}, #{userId}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SearchLog log);

    @Select("SELECT keyword, COUNT(*) AS count FROM search_log " +
            "WHERE created_at >= #{since} GROUP BY keyword " +
            "ORDER BY COUNT(*) DESC, MAX(created_at) DESC LIMIT #{limit}")
    List<HotKeyword> findHotKeywords(@Param("since") LocalDateTime since, @Param("limit") int limit);
}
