package com.news.system.config;

import com.news.system.common.Role;
import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 登录成功后的跳转：优先回到 redirect 参数指定的站内地址，否则按角色进入对应工作台。
 * 同时把当前用户写入 Session，供 Thymeleaf 页面直接展示。
 * @author lzlzlxlxl
 */
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserMapper userMapper;

    public LoginSuccessHandler(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        User user = userMapper.selectByUsername(authentication.getName());
        Role role = Role.USER;
        if (user != null) {
            role = user.getRole();
            HttpSession session = request.getSession(true);
            session.setAttribute(SessionKeys.CURRENT_USER,
                    new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole()));
        }
        String redirect = request.getParameter("redirect");
        String target = isSafeRedirect(redirect) ? redirect : homeFor(role);
        response.sendRedirect(request.getContextPath() + target);
    }

    private String homeFor(Role role) {
        if (role == Role.ADMIN) {
            return "/admin";
        }
        if (role == Role.EDITOR) {
            return "/editor/news";
        }
        return "/";
    }

    private boolean isSafeRedirect(String redirect) {
        return redirect != null
                && redirect.startsWith("/")
                && !redirect.startsWith("//")
                && !redirect.contains("\r")
                && !redirect.contains("\n")
                && !redirect.startsWith("/login")
                && !redirect.startsWith("/register");
    }
}
