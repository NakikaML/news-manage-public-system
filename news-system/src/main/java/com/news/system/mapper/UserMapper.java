package com.news.system.mapper;

import com.news.system.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问接口，对应 sys_user 表。
 * @author lzlzlxlxl
 */
@Mapper
public interface UserMapper {

    @Select("SELECT id, username, password, nickname, role, enabled, created_at AS createdAt " +
            "FROM sys_user WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    @Select("SELECT id, username, password, nickname, role, enabled, created_at AS createdAt " +
            "FROM sys_user WHERE id = #{id}")
    User findById(@Param("id") Long id);

    @Insert("INSERT INTO sys_user(username, password, nickname, role, enabled, created_at) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{role}, #{enabled}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT COUNT(*) FROM sys_user")
    long countAll();

    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username}")
    long countByUsername(@Param("username") String username);
}
