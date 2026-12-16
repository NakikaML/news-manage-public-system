package com.news.system.config;

import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 第三方登录/绑定成功后的跳转处理：
 * 若本次授权是为“绑定第三方账号”发起的（会话中有 oauth2.bind.userId），
 * 跳到绑定结果页，由控制器恢复原账号会话并展示结果；
 * 否则为第三方登录，按对应用户角色写入 LoginUser 并跳转首页/工作台。
 * @author Bestchickenman
 */
@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserMapper userMapper;

    public OAuth2SuccessHandler(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        HttpSession session = request.getSession(false);
        boolean binding = session != null && session.getAttribute("oauth2.bind.userId") != null;
        if (binding) {
            session.removeAttribute("oauth2.bind.userId");
            response.sendRedirect("/oauth2/bind/result");
            return;
        }
        // 同步模板使用的 LoginUser（OAuth2 认证主体 name 为系统用户 ID）
        if (session != null) {
            try {
                User user = userMapper.findById(Long.valueOf(authentication.getName()));
                if (user != null) {
                    session.setAttribute(SessionKeys.CURRENT_USER,
                            new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole()));
                }
            } catch (NumberFormatException ignored) {
                // 非系统用户 ID，忽略同步
            }
        }
        response.sendRedirect("/");
    }
}
