package com.news.system.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 演示用 OAuth2 Provider：模拟第三方平台（微信/QQ/支付宝）的授权、发令牌、用户信息接口。
 * <p>
 * 仅用于本地开发和课程演示；正式环境请删除或关闭该控制器，
 * 并在 OAuth2Config / application.yml 中配置真实第三方平台的授权与令牌地址。
 * @author NakikaML
 */
@Controller
public class DemoOAuth2Controller {

    private static final String DEMO_SUBJECT = "demo-user-1001";

    /**
     * 模拟第三方登录授权页：用户点击“同意授权”后带 code 回调应用。
     * 同时透传 state 参数，便于 Spring Security 校验 CSRF。
     */
    @GetMapping("/oauth2/demo/authorize")
    public void authorize(@RequestParam String redirect_uri,
                          @RequestParam(required = false) String state,
                          HttpServletResponse response) throws IOException {
        String encodedState = state == null ? "" : URLEncoder.encode(state, StandardCharsets.UTF_8);
        String target = redirect_uri + (redirect_uri.contains("?") ? "&" : "?")
                + "code=demo-auth-code-001&state=" + encodedState;
        response.sendRedirect(target);
    }

    /**
     * 模拟第三方平台发放 access_token 接口（OAuth2 规范：POST x-www-form-urlencoded）。
     */
    @PostMapping("/oauth2/demo/token")
    @ResponseBody
    public Map<String, Object> token(@RequestParam(value = "grant_type", required = false) String grantType,
                                     @RequestParam(value = "code", required = false) String code) {
        // 使用固定演示 code，确保应用端换取令牌时得到可用访问令牌
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("access_token", "demo-access-token-001");
        result.put("token_type", "Bearer");
        result.put("expires_in", 3600);
        result.put("scope", "openid profile email");
        return result;
    }

    /**
     * 模拟第三方平台用户信息接口（OAuth2 资源服务器：GET + Authorization: Bearer token）。
     */
    @GetMapping("/oauth2/demo/userinfo")
    @ResponseBody
    public Map<String, Object> userInfo() {
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("sub", DEMO_SUBJECT);
        user.put("name", "第三方演示用户");
        user.put("preferred_username", "demo_user");
        user.put("email", "demo@example.com");
        return user;
    }
}
