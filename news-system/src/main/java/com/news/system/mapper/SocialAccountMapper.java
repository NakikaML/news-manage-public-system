package com.news.system.mapper;

import com.news.system.entity.SocialAccount;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 第三方账号绑定数据访问接口
 * @author NakikaML
 */
@Mapper
public interface SocialAccountMapper {

    @Select("SELECT id, user_id AS userId, provider, provider_user_id AS providerUserId, " +
            "provider_username AS providerUsername, provider_avatar AS providerAvatar " +
            "FROM social_account WHERE provider = #{provider} AND provider_user_id = #{providerUserId}")
    SocialAccount selectByProvider(@Param("provider") String provider,
                                   @Param("providerUserId") String providerUserId);

    @Select("SELECT id, user_id AS userId, provider, provider_user_id AS providerUserId, " +
            "provider_username AS providerUsername, provider_avatar AS providerAvatar " +
            "FROM social_account WHERE user_id = #{userId}")
    List<SocialAccount> selectByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO social_account(user_id, provider, provider_user_id, provider_username, provider_avatar) " +
            "VALUES(#{userId}, #{provider}, #{providerUserId}, #{providerUsername}, #{providerAvatar})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SocialAccount account);

    @Delete("DELETE FROM social_account WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
