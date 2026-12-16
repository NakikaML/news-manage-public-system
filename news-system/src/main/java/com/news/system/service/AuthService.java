package com.news.system.service;

import com.news.system.dto.LoginUser;
import com.news.system.dto.RegisterForm;

/**
 * 登录与读者注册。
 */
public interface AuthService {

    LoginUser login(String username, String rawPassword);

    LoginUser register(RegisterForm form);
}
