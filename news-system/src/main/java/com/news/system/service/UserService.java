package com.news.system.service;

import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import com.news.system.common.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 用户业务接口/实现：供 OAuth2 第三方登录查询与创建系统用户。
 * @author lzlzlxlxl
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /** 按用户名查询 */
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    /** 按主键查询 */
    public User getById(Long id) {
        return userMapper.findById(id);
    }

    /** 为第三方登录创建无密码用户（随机占位密码、普通读者角色），返回新用户 */
    public User createSocialUser(String username, String nickname) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setNickname(nickname == null || nickname.isBlank() ? username : nickname);
        user.setRole(Role.USER);
        user.setEnabled(Boolean.TRUE);
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }
}
