package com.news.system.config;

import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 将 Spring Security 的登录态同步为模板使用的 LoginUser。
 * 登录成功后由 LoginSuccessHandler 主动写入；对于测试或 SecurityContext 直接认证的场景，
 * 这里按需从数据库补齐，避免在模板中散落 Security 相关判断。
 * @author lzlzlxlxl
 */
@Component
public class CurrentUserInterceptor implements HandlerInterceptor {

    private final UserMapper userMapper;

    public CurrentUserInterceptor(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return true;
        }
        HttpSession session = request.getSession(false);
        LoginUser current = session == null
                ? null : (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (current != null && current.getUsername().equals(authentication.getName())) {
            return true;
        }
        User user = userMapper.selectByUsername(authentication.getName());
        if (user != null) {
            request.getSession(true).setAttribute(SessionKeys.CURRENT_USER,
                    new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole()));
        }
        return true;
    }
}
