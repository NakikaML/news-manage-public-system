package com.news.system;

import com.news.system.common.BusinessException;
import com.news.system.common.Role;
import com.news.system.dto.LoginUser;
import com.news.system.dto.RegisterForm;
import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import com.news.system.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 读者注册、BCrypt 密码存储与登录校验测试。
 * @author lzlzlxlxl
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceIntegrationTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private UserMapper userMapper;

    @Test
    void shouldRegisterWithBcryptPasswordAndLogin() {
        RegisterForm form = registration("newreader1", "新读者", "StrongPass123");

        LoginUser registered = authService.register(form);
        assertThat(registered.getRole()).isEqualTo(Role.USER);

        User stored = userMapper.selectByUsername("newreader1");
        assertThat(stored).isNotNull();
        assertThat(stored.getPassword()).startsWith("$2a$").isNotEqualTo("StrongPass123");
        assertThat(stored.getNickname()).isEqualTo("新读者");

        LoginUser loggedIn = authService.login("newreader1", "StrongPass123");
        assertThat(loggedIn.getDisplayName()).isEqualTo("新读者");
        assertThat(loggedIn.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void shouldRejectWrongPasswordAndDuplicateUsername() {
        assertThatThrownBy(() -> authService.login("user", "wrong-password"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名或密码错误");
        assertThatThrownBy(() -> authService.login("nobody", "user123"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名或密码错误");

        authService.register(registration("duplicate_user", "重复用户", "StrongPass123"));
        assertThatThrownBy(() -> authService.register(registration("duplicate_user", "另一位用户", "StrongPass456")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名已被占用");
    }

    @Test
    void shouldRejectDifferentPasswords() {
        RegisterForm form = registration("mismatch_user", "不一致", "StrongPass123");
        form.setConfirmPassword("AnotherPass123");

        assertThatThrownBy(() -> authService.register(form))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("两次输入的密码不一致");
    }

    private RegisterForm registration(String username, String displayName, String password) {
        RegisterForm form = new RegisterForm();
        form.setUsername(username);
        form.setDisplayName(displayName);
        form.setPassword(password);
        form.setConfirmPassword(password);
        return form;
    }
}
