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
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 将 Spring Security 的登录态同步为模板使用的 LoginUser。
 * 登录成功后由 LoginSuccessHandler 主动写入；对于测试、OAuth2 第三方登录或 SecurityContext
 * 直接认证的场景，这里按需从数据库补齐（OAuth2 登录使用会话中的系统用户 ID），
 * 避免在模板中散落 Security 相关判断。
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
        // OAuth2 登录时 authentication.getName() 为系统用户 ID，普通登录为用户名
        String principalName = authentication.getName();
        User user = null;
        if (authentication instanceof OAuth2AuthenticationToken) {
            try {
                if (current != null && String.valueOf(current.getId()).equals(principalName)) {
                    return true;
                }
                user = userMapper.findById(Long.valueOf(principalName));
            } catch (NumberFormatException ignored) {
                // 非数字主体回退为按用户名查询
            }
        }
        if (user == null) {
            if (current != null && current.getUsername().equals(principalName)) {
                return true;
            }
            user = userMapper.selectByUsername(principalName);
        }
        if (user != null) {
            request.getSession(true).setAttribute(SessionKeys.CURRENT_USER,
                    new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole()));
        }
        return true;
    }
}
