package com.news.system;

import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.entity.News;
import com.news.system.service.AuthService;
import com.news.system.service.CommentService;
import com.news.system.service.NewsService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spring MVC + Spring Security：页面渲染、登录跳转、角色拦截、CSRF 与评论提交测试。
 * @author lzlzlxlxl
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AuthAndMvcIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AuthService authService;
    @Autowired
    private NewsService newsService;
    @Autowired
    private CommentService commentService;

    @Test
    void shouldRenderHomeAndSearchPages() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("人工智能通识课程")))
                .andExpect(content().string(containsString("新闻分栏")));

        mockMvc.perform(get("/search").param("keyword", "人工智能"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("通识课程")))
                .andExpect(content().string(containsString("<mark>人工智能</mark>")));
    }

    @Test
    void shouldEnforceAuthenticationAndRoles() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/admin").with(user("user").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));

        mockMvc.perform(get("/admin").with(user("editor").roles("EDITOR")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/editor/news").with(user("editor").roles("EDITOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("我的稿件")));

        mockMvc.perform(get("/admin/audit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("新闻审核与发布")));
    }

    @Test
    void shouldLoginThroughSpringSecurityAndStoreSessionUser() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "editor")
                        .param("password", "editor123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/editor/news"))
                .andReturn();
        HttpSession session = result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        assertThat(session.getAttribute(SessionKeys.CURRENT_USER)).isInstanceOf(LoginUser.class);
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        assertThat(loginUser.getUsername()).isEqualTo("editor");
    }

    @Test
    void shouldRequireLoginAndCsrfAndPersistCommentThroughMvc() throws Exception {
        News news = newsService.listPublished(null, 1, 50).getContent().stream()
                .filter(n -> n.getTitle().contains("人工智能通识课程"))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/news/{id}/comments", news.getId())
                        .with(csrf())
                        .param("content", "未登录不应发表成功"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/news/{id}/comments", news.getId())
                        .with(user("user").roles("USER"))
                        .param("content", "缺少 CSRF 令牌不应成功"))
                .andExpect(status().isForbidden());

        String content = "通过 MVC 接口提交的评论：" + System.nanoTime();
        mockMvc.perform(post("/news/{id}/comments", news.getId())
                        .with(user("user").roles("USER"))
                        .with(csrf())
                        .param("content", content))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/news/" + news.getId() + "#comments"));

        assertThat(commentService.listVisibleByNewsId(news.getId()))
                .anyMatch(comment -> content.equals(comment.getContent()));
    }

    @Test
    void shouldRedirectLoginByRoleWhenNoRedirectParameter() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "user")
                        .param("password", "user123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "admin")
                        .param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
    }
}
