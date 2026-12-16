package com.news.system;

import com.news.system.common.NewsStatus;
import com.news.system.common.Role;
import com.news.system.dto.CommentForm;
import com.news.system.dto.LoginUser;
import com.news.system.entity.Comment;
import com.news.system.entity.News;
import com.news.system.entity.NewsAuditLog;
import com.news.system.entity.User;
import com.news.system.mapper.CommentMapper;
import com.news.system.mapper.NewsAuditMapper;
import com.news.system.mapper.NewsMapper;
import com.news.system.mapper.UserMapper;
import com.news.system.service.CommentService;
import com.news.system.service.NewsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

/**
 * 事务回滚验证：审计日志写入失败时审核动作回滚；评论写入失败时评论数递增回滚。
 * 使用模拟 Mapper 制造“第二步失败”的场景，不依赖数据库触发器。
 * @author lzlzlxlxl
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:news_tx;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "app.seed.enabled=false"
})
@ActiveProfiles("test")
class TransactionRollbackTest {

    @MockitoBean
    private NewsAuditMapper newsAuditMapper;
    @MockitoBean
    private CommentMapper commentMapper;

    @Autowired
    private NewsMapper newsMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private NewsService newsService;
    @Autowired
    private CommentService commentService;

    @Test
    void approvalShouldRollbackWhenAuditInsertFails() {
        reset(newsAuditMapper, commentMapper);
        doThrow(new IllegalStateException("audit insert failed"))
                .when(newsAuditMapper).insert(any(NewsAuditLog.class));

        User editor = user(Role.EDITOR);
        User admin = user(Role.ADMIN);
        News news = news(editor, NewsStatus.PENDING);
        LoginUser adminUser = new LoginUser(admin.getId(), admin.getUsername(), admin.getNickname(), Role.ADMIN);

        assertThatThrownBy(() -> newsService.approve(news.getId(), adminUser, "测试回滚"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("audit insert failed");

        News after = newsMapper.selectById(news.getId());
        assertThat(after.getStatus()).isEqualTo(NewsStatus.PENDING);
        assertThat(after.getPublishedAt()).isNull();
    }

    @Test
    void commentCreationShouldRollbackCountWhenInsertFails() {
        reset(newsAuditMapper, commentMapper);
        doThrow(new IllegalStateException("comment insert failed"))
                .when(commentMapper).insert(any(Comment.class));

        User editor = user(Role.EDITOR);
        User reader = user(Role.USER);
        News news = news(editor, NewsStatus.PUBLISHED);
        LoginUser readerUser = new LoginUser(reader.getId(), reader.getUsername(),
                reader.getNickname(), Role.USER);
        CommentForm form = new CommentForm();
        form.setContent("这条评论写入会失败，评论数不应增加。");

        assertThatThrownBy(() -> commentService.addComment(news.getId(), form, readerUser))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("comment insert failed");

        News after = newsMapper.selectById(news.getId());
        assertThat(after.getCommentCount()).isZero();
    }

    private User user(Role role) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        User user = new User();
        user.setUsername(role.name().toLowerCase() + "_" + suffix);
        user.setPassword("test-only");
        user.setNickname("测试" + role.getLabel());
        user.setRole(role);
        user.setEnabled(Boolean.TRUE);
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    private News news(User editor, NewsStatus status) {
        LocalDateTime now = LocalDateTime.now();
        News news = new News();
        news.setTitle("事务测试新闻-" + UUID.randomUUID());
        news.setCategory("科技");
        news.setAuthor("测试编辑");
        news.setSummary("事务回滚测试摘要");
        news.setContent("事务回滚测试正文");
        news.setStatus(status);
        news.setTop(Boolean.FALSE);
        news.setViews(0L);
        news.setCommentCount(0);
        news.setPublishedAt(status == NewsStatus.PUBLISHED ? now : null);
        news.setCreatedBy(editor.getId());
        news.setUpdatedBy(editor.getId());
        news.setCreatedAt(now);
        news.setUpdatedAt(now);
        newsMapper.insert(news);
        return news;
    }
}
