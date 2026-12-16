package com.news.system.service.impl;

import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import com.news.system.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public void register(String username, String rawPassword, String nickname) {
        if (userMapper.selectByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在，请更换用户名");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(nickname);
        user.setRole("USER");
        user.setEnabled(1);
        userMapper.insert(user);
    }

    @Override
    public User createSocialUser(String username, String nickname) {
        // 第三方用户没有密码，生成不可登录的随机占位串
        String randomPassword = java.util.UUID.randomUUID().toString();
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(randomPassword));
        user.setNickname(nickname);
        user.setRole("USER");
        user.setEnabled(1);
        userMapper.insert(user);
        return user;
    }
}
