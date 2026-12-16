package com.news.system.service;

import com.news.system.entity.User;

/**
 * 用户业务接口
 */
public interface UserService {

    /** 按用户名查询 */
    User getByUsername(String username);

    /** 注册新用户（普通用户角色） */
    void register(String username, String rawPassword, String nickname);
}
