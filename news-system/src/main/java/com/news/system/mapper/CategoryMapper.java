package com.news.system.mapper;

import com.news.system.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 新闻栏目数据访问接口。
 * @author lzlzlxlxl
 */
@Mapper
public interface CategoryMapper {

    @Select("SELECT c.id, c.name, c.sort_no AS sortNo, c.created_at AS createdAt, " +
            "(SELECT COUNT(*) FROM news n WHERE n.category = c.name) AS newsCount, " +
            "(SELECT COUNT(*) FROM news n WHERE n.category = c.name AND n.status = 'PUBLISHED') AS publicNewsCount " +
            "FROM category c ORDER BY c.sort_no ASC, c.id ASC")
    List<Category> findAll();

    @Select("SELECT id, name, sort_no AS sortNo, created_at AS createdAt FROM category WHERE id = #{id}")
    Category findById(@Param("id") Long id);

    @Select("SELECT id, name, sort_no AS sortNo, created_at AS createdAt FROM category WHERE name = #{name}")
    Category findByName(@Param("name") String name);

    @Insert("INSERT INTO category(name, sort_no, created_at) VALUES(#{name}, #{sortNo}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Update("UPDATE category SET name = #{name} WHERE id = #{id}")
    int updateName(@Param("id") Long id, @Param("name") String name);

    @Delete("DELETE FROM category WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM category")
    long countAll();

    @Select("SELECT COALESCE(MAX(sort_no), 0) FROM category")
    int maxSortNo();
}
