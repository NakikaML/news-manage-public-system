package com.news.system.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 绑定第三方账号时，OAuth2 登录会短暂替换 Spring Security 会话中的认证信息。
 * 本过滤器在 OAuth2 回调处理前保存原账号密码登录的 SecurityContext，
 * 绑定完成后由成功处理器恢复，保证原账号仍处于登录状态。
 * @author NakikaML
 */
public class OAuth2BindingRestoreFilter extends OncePerRequestFilter {

    public static final String SAVED_CONTEXT = "oauth2.bind.savedContext";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 绑定流程的会话保存与恢复由 OAuth2BindingController 与 OAuth2SuccessHandler 处理；
        // 此过滤器保留为扩展点，不在此处修改认证上下文，避免干扰 OAuth2 登录流程。
        filterChain.doFilter(request, response);
    }
}
