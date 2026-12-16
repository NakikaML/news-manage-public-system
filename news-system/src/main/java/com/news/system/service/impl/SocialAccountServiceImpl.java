package com.news.system.service.impl;

import com.news.system.entity.SocialAccount;
import com.news.system.mapper.SocialAccountMapper;
import com.news.system.service.SocialAccountService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 第三方账号绑定业务实现
 * @author NakikaML
 */
@Service
public class SocialAccountServiceImpl implements SocialAccountService {

    private final SocialAccountMapper socialAccountMapper;

    public SocialAccountServiceImpl(SocialAccountMapper socialAccountMapper) {
        this.socialAccountMapper = socialAccountMapper;
    }

    @Override
    public SocialAccount findByProvider(String provider, String providerUserId) {
        return socialAccountMapper.selectByProvider(provider, providerUserId);
    }

    @Override
    public List<SocialAccount> listByUserId(Long userId) {
        return socialAccountMapper.selectByUserId(userId);
    }

    @Override
    public void bind(Long userId, String provider, String providerUserId, String providerUsername, String providerAvatar) {
        if (socialAccountMapper.selectByProvider(provider, providerUserId) != null) {
            throw new IllegalArgumentException("该第三方账号已绑定，请勿重复绑定");
        }
        SocialAccount account = new SocialAccount();
        account.setUserId(userId);
        account.setProvider(provider);
        account.setProviderUserId(providerUserId);
        account.setProviderUsername(providerUsername);
        account.setProviderAvatar(providerAvatar);
        socialAccountMapper.insert(account);
    }

    @Override
    public void unbind(Long accountId) {
        socialAccountMapper.deleteById(accountId);
    }
}
