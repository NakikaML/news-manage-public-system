package com.news.system.service;

import com.news.system.entity.SocialAccount;

import java.util.List;

/**
 * 第三方账号绑定业务接口
 * @author NakikaML
 */
public interface SocialAccountService {

    /** 按第三方平台 + 平台用户 ID 查询绑定记录 */
    SocialAccount findByProvider(String provider, String providerUserId);

    /** 查询某系统用户的全部第三方绑定 */
    List<SocialAccount> listByUserId(Long userId);

    /** 绑定第三方账号到系统用户 */
    void bind(Long userId, String provider, String providerUserId, String providerUsername, String providerAvatar);

    /** 解绑 */
    void unbind(Long accountId);
}
