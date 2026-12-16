package com.news.system.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

/**
 * 绑定流程中的会话辅助：用于在绑定 OAuth2 认证前暂存当前登录用户 ID，
 * 绑定完成后恢复原账号密码登录的会话，避免 OAuth2 登录覆盖原会话。
 * （当前实现下，绑定流程中 Spring Security 会把 OAuth2 认证写入 SecurityContext；
 *  这里仅保留会话标记，实际恢复逻辑由 OAuth2SuccessHandler 处理。）
 * @author NakikaML
 */
@Component
public class OAuth2BindingLogoutHandler {

    /** 绑定模式会话属性名 */
    public static final String BIND_USER_ID = "oauth2.bind.userId";

    /** 记录绑定模式的用户 ID */
    public void markBinding(HttpSession session, Long userId) {
        session.setAttribute(BIND_USER_ID, userId);
    }

    /** 判断当前会话是否处于绑定模式 */
    public boolean isBinding(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute(BIND_USER_ID) != null;
    }
}
