package com.news.system.mapper;

import com.news.system.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问接口
 */
@Mapper
public interface UserMapper {

    @Select("SELECT id, username, password, nickname, role, enabled FROM sys_user WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    @Select("SELECT id, username, password, nickname, role, enabled FROM sys_user WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    @Insert("INSERT INTO sys_user(username, password, nickname, role, enabled) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{role}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}
