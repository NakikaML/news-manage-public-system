package com.news.system.service.impl;

import com.news.system.common.BusinessException;
import com.news.system.common.Role;
import com.news.system.dto.LoginUser;
import com.news.system.dto.RegisterForm;
import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import com.news.system.service.AuthService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * 登录与注册实现。密码使用 PBKDF2 散列，不保存明文。
 * @author lzlzlxlxl
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginUser login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new BusinessException("请输入用户名和密码");
        }
        User user = userMapper.selectByUsername(normalizeUsername(username));
        // 用户不存在与密码错误使用同一提示，避免账号枚举
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())
                || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        return toLoginUser(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginUser register(RegisterForm form) {
        if (form == null) {
            throw new BusinessException("注册信息不能为空");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        String username = normalizeUsername(form.getUsername());
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException("用户名已被占用，请更换后重试");
        }
        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername(username);
        user.setNickname(form.getDisplayName().trim());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.USER);
        user.setEnabled(Boolean.TRUE);
        user.setCreatedAt(now);
        userMapper.insert(user);
        return toLoginUser(user);
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private LoginUser toLoginUser(User user) {
        return new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }
}
