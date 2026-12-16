package com.news.system.config;

import com.news.system.entity.User;
import com.news.system.service.UserService;
import com.news.system.service.impl.OAuth2UserServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置：账号密码登录 + OAuth2 第三方登录
 * @author Bestchickenman
 */
@Configuration
@EnableWebSecurity
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 从 sys_user 表加载用户，供账号密码登录校验 */
    @Bean
    public UserDetailsService userDetailsService(UserService userService) {
        return username -> {
            User user = userService.getByUsername(username);
            if (user == null) {
                throw new UsernameNotFoundException("用户不存在: " + username);
            }
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPassword())
                    .roles(user.getRole())
                    .disabled(user.getEnabled() == null || user.getEnabled() == 0)
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   OAuth2UserServiceImpl oauth2UserService,
                                                   OAuth2SuccessHandler oauth2SuccessHandler,
                                                   OAuth2FailureHandler oauth2FailureHandler) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 静态资源与登录、注册页面
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .requestMatchers("/login", "/register", "/register/social", "/error").permitAll()
                        .requestMatchers("/oauth2/bind/**", "/account").authenticated()
                        // 第三方 OAuth2 授权端点（由 Spring Security OAuth2 Client 处理）
                        .requestMatchers("/oauth2/authorization/**").permitAll()
                        // 演示用 OAuth2 Provider 接口（模拟第三方授权页、令牌、用户信息接口）
                        .requestMatchers("/oauth2/demo/authorize").permitAll()
                        .requestMatchers("/oauth2/demo/token", "/oauth2/demo/userinfo").permitAll()
                        // 第三方登录回调地址
                        .requestMatchers("/login/oauth2/code/*").permitAll()
                        // 首页、新闻浏览可以匿名访问
                        .requestMatchers("/", "/home", "/news/list").permitAll()
                        // 新增、修改、状态变更需要登录（必须放在 /news/{id} 之前）
                        .requestMatchers("/news/add", "/news/edit/**", "/news/status/**", "/news/review").hasAnyRole("ADMIN", "EDITOR")
                        .requestMatchers("/news/{id}").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .successHandler(oauth2SuccessHandler)
                        .failureHandler(oauth2FailureHandler)
                        .userInfoEndpoint(userInfo -> userInfo.userService(oauth2UserService))
                )
                .addFilterBefore(new OAuth2BindingRestoreFilter(),
                        org.springframework.security.web.context.SecurityContextHolderFilter.class)
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                // OAuth2 登录时允许 PUT/POST 等请求携带登录态 Cookie
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/oauth2/demo/token")
                );
        return http.build();
    }
}
