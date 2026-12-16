package com.news.system.config;

import com.news.system.entity.User;
import com.news.system.mapper.UserMapper;
import com.news.system.service.impl.OAuth2UserServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置：BCrypt 密码、表单登录、OAuth2 第三方登录/绑定、角色访问控制与 CSRF 防护。
 *
 * <p>管理员 / 编辑 / 读者三类角色；/admin/** 仅管理员可用；/editor/** 仅管理员与编辑可用；
 * 评论、审核、禁止等写操作均要求登录且通过 CSRF 校验；第三方登录和绑定路径按 OAuth2 流程放行。</p>
 * @author Bestchickenman
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserMapper userMapper) {
        return username -> {
            User user = userMapper.selectByUsername(username);
            if (user == null) {
                throw new UsernameNotFoundException("用户不存在: " + username);
            }
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPassword())
                    .roles(user.getRole().name())
                    .disabled(!Boolean.TRUE.equals(user.getEnabled()))
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   LoginSuccessHandler loginSuccessHandler,
                                                   OAuth2UserServiceImpl oauth2UserService,
                                                   OAuth2SuccessHandler oauth2SuccessHandler,
                                                   OAuth2FailureHandler oauth2FailureHandler) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico",
                                "/h2-console/**").permitAll()
                        .requestMatchers("/login", "/register", "/error", "/403").permitAll()
                        // OAuth2 第三方登录流程与演示 Provider 端点
                        .requestMatchers("/oauth2/authorization/**").permitAll()
                        .requestMatchers("/oauth2/demo/authorize", "/oauth2/demo/token",
                                "/oauth2/demo/userinfo").permitAll()
                        .requestMatchers("/login/oauth2/code/*").permitAll()
                        .requestMatchers("/oauth2/bind/**", "/account").authenticated()
                        .requestMatchers(HttpMethod.GET, "/", "/home", "/news", "/news/list",
                                "/search", "/news/*").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/editor/**").hasAnyRole("ADMIN", "EDITOR")
                        .requestMatchers("/news/*/comments", "/comments/**").authenticated()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(loginSuccessHandler)
                        .failureUrl("/login?error")
                        .permitAll())
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .successHandler(oauth2SuccessHandler)
                        .failureHandler(oauth2FailureHandler)
                        .userInfoEndpoint(userInfo -> userInfo.userService(oauth2UserService)))
                .addFilterBefore(new OAuth2BindingRestoreFilter(),
                        org.springframework.security.web.context.SecurityContextHolderFilter.class)
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .exceptionHandling(exception -> exception.accessDeniedPage("/403"))
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                        .ignoringRequestMatchers("/oauth2/demo/token"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}
