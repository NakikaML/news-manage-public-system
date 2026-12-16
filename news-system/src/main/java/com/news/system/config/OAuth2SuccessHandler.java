package com.news.system.config;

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
 * 否则为第三方登录，跳转首页。
 */
@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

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
        response.sendRedirect("/");
    }
}
