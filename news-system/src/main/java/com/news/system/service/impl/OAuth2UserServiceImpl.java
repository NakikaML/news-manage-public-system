package com.news.system.service.impl;

import com.news.system.entity.SocialAccount;
import com.news.system.entity.User;
import com.news.system.service.SocialAccountService;
import com.news.system.service.UserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 第三方登录用户加载服务：
 * 1）第三方账号已绑定系统用户 -> 直接登录；
 * 2）未绑定 -> 自动创建系统用户并绑定该第三方账号。
 * @author NakikaML
 */
@Service
public class OAuth2UserServiceImpl extends DefaultOAuth2UserService {

    private final SocialAccountService socialAccountService;
    private final UserService userService;

    public OAuth2UserServiceImpl(SocialAccountService socialAccountService, UserService userService) {
        this.socialAccountService = socialAccountService;
        this.userService = userService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User thirdPartyUser = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String userNameAttributeName = userRequest.getClientRegistration()
                .getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName();

        Map<String, Object> attrs = thirdPartyUser.getAttributes();
        String providerUserId = String.valueOf(attrs.get(userNameAttributeName));
        String providerUsername = firstNonBlank(
                String.valueOf(attrs.getOrDefault("name", "")),
                String.valueOf(attrs.getOrDefault("preferred_username", "")),
                providerUserId);
        String avatar = attrs.get("picture") == null ? null : String.valueOf(attrs.get("picture"));

        // 读取会话中的绑定模式标识（由绑定入口写入），区分“绑定”与“登录”
        String bindUserId = currentBindUserId();
        if (bindUserId != null) {
            Long userId = Long.valueOf(bindUserId);
            try {
                socialAccountService.bind(userId, registrationId, providerUserId, providerUsername, avatar);
            } catch (IllegalArgumentException e) {
                throw new OAuth2AuthenticationException(new OAuth2Error("binding_error"), e.getMessage());
            }
            User user = userService.getById(userId);
            if (user == null) {
                throw new OAuth2AuthenticationException(new OAuth2Error("binding_error"), "要绑定第三方账号的系统用户不存在");
            }
            return new DefaultOAuth2User(thirdPartyUser.getAuthorities(), attrs, userNameAttributeName);
        }

        SocialAccount binding = socialAccountService.findByProvider(registrationId, providerUserId);
        User user;
        if (binding != null) {
            user = userService.getById(binding.getUserId());
            if (user == null) {
                throw new OAuth2AuthenticationException(new OAuth2Error("binding_error"),
                        "第三方账号绑定的系统用户不存在");
            }
        } else {
            String username = uniqueUsername(registrationId, providerUsername);
            user = userService.createSocialUser(username, providerUsername);
            socialAccountService.bind(user.getId(), registrationId, providerUserId, providerUsername, avatar);
        }

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new OAuth2AuthenticationException(new OAuth2Error("user_disabled"), "账号已被禁用");
        }

        // 设置 nameAttributeKey 为系统用户 ID，方便后续在会话中识别
        return new DefaultOAuth2User(thirdPartyUser.getAuthorities(), attrs, userNameAttributeName) {
            @Override
            public String getName() {
                return String.valueOf(user.getId());
            }
        };
    }

    /** 从当前请求会话读取绑定模式下的系统用户 ID */
    private String currentBindUserId() {
        org.springframework.web.context.request.RequestAttributes attrs =
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        Object v = attrs.getAttribute("oauth2.bind.userId",
                org.springframework.web.context.request.RequestAttributes.SCOPE_SESSION);
        return v == null ? null : String.valueOf(v);
    }

    /**
     * 绑定模式下，把会话中记录的系统用户 ID 放进 attributes，
     * 便于 SuccessHandler 区分“登录”与“绑定”并处理跳转。
     */
    private Map<String, Object> withBindMarker(Map<String, Object> attrs) {
        Map<String, Object> copy = new java.util.HashMap<>(attrs);
        String bindId = currentBindUserId();
        if (bindId != null) {
            copy.put("_oauth2_bind_user_id", bindId);
        }
        return copy;
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank() && !"null".equals(v)) {
                return v;
            }
        }
        return "user";
    }

    private String uniqueUsername(String provider, String nickname) {
        String base = provider + "_" + nickname.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        if (base.length() > 40) {
            base = base.substring(0, 40);
        }
        String candidate = base;
        int suffix = 1;
        while (userService.getByUsername(candidate) != null) {
            candidate = base + "_" + suffix++;
        }
        return candidate;
    }
}
