package com.news.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

/**
 * 第三方登录 OAuth2 配置。
 * <p>
 * 当前注册了一个内置的演示 Provider（通过 /oauth2/demo/* 模拟第三方平台），
 * 方便在没有真实微信/QQ/支付宝 AppId/AppSecret 的情况下验证登录与绑定流程；
 * 正式接入时请替换为真实平台的授权地址、令牌地址和用户信息地址。
 * @author NakikaML
 */
@Configuration
public class OAuth2Config {

    /** 演示用 OAuth2 提供方（仅用于开发阶段模拟第三方账号） */
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository() {
        String base = "http://localhost:8080";
        ClientRegistration demo = ClientRegistration.withRegistrationId("demo")
                .clientId("demo-client-id")
                .clientSecret("demo-client-secret")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                // 不使用 openid scope：改为普通 OAuth2 + OIDC UserInfo 方式，避免要求 id_token
                .scope("profile", "email")
                .authorizationUri(base + "/oauth2/demo/authorize")
                .tokenUri(base + "/oauth2/demo/token")
                .userInfoUri(base + "/oauth2/demo/userinfo")
                .userNameAttributeName("sub")
                .clientName("第三方账号（演示）")
                .build();
        return new InMemoryClientRegistrationRepository(demo);
    }
}
