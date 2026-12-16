package com.news.system.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 第三方登录/绑定失败处理器：
 * 如果当前是绑定流程（会话中有 oauth2.bind.userId），清除绑定标识并跳到绑定结果页，
 * 由控制器恢复原账号会话并显示错误；否则跳到登录页并带错误标识。
 * @author NakikaML
 */
@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        HttpSession session = request.getSession(false);
        boolean binding = session != null && session.getAttribute("oauth2.bind.userId") != null;
        if (binding) {
            session.removeAttribute("oauth2.bind.userId");
            response.sendRedirect("/oauth2/bind/result?result=error");
            return;
        }
        response.sendRedirect("/login?oauth2error");
    }
}
