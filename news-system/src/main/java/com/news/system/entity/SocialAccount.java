package com.news.system.entity;

/**
 * 第三方账号绑定实体，对应表 social_account
 * 记录某个系统用户绑定的第三方平台账号（微信/QQ/支付宝等）。
 * @author NakikaML
 */
public class SocialAccount {

    /** 主键 */
    private Long id;

    /** 系统用户 ID */
    private Long userId;

    /** 第三方平台标识：demo / wechat / qq / alipay 等 */
    private String provider;

    /** 第三方平台内的用户唯一标识（openid / unionid 等） */
    private String providerUserId;

    /** 第三方平台显示名称（昵称等） */
    private String providerUsername;

    /** 第三方平台头像地址 */
    private String providerAvatar;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public void setProviderUserId(String providerUserId) {
        this.providerUserId = providerUserId;
    }

    public String getProviderUsername() {
        return providerUsername;
    }

    public void setProviderUsername(String providerUsername) {
        this.providerUsername = providerUsername;
    }

    public String getProviderAvatar() {
        return providerAvatar;
    }

    public void setProviderAvatar(String providerAvatar) {
        this.providerAvatar = providerAvatar;
    }
}
