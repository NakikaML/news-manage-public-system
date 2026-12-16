package com.news.system;

import com.news.system.common.BusinessException;
import com.news.system.common.ForbiddenException;
import com.news.system.common.NewsStatus;
import com.news.system.dto.CommentForm;
import com.news.system.dto.LoginUser;
import com.news.system.entity.Comment;
import com.news.system.entity.News;
import com.news.system.service.AuthService;
import com.news.system.service.CommentService;
import com.news.system.service.NewsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 新闻评论发布、取消及评论数事务的集成测试。
 * @author lzlzlxlxl
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CommentServiceIntegrationTest {

    @Autowired
    private CommentService commentService;
    @Autowired
    private NewsService newsService;
    @Autowired
    private AuthService authService;

    private LoginUser reader;
    private LoginUser otherReader;
    private LoginUser admin;

    @BeforeEach
    void setUp() {
        reader = authService.login("user", "user123");
        otherReader = authService.login("campus", "user123");
        admin = authService.login("admin", "admin123");
    }

    @Test
    void shouldCreateCommentAndKeepCountInTransaction() {
        News news = publishedArticle("人工智能通识课程");
        int before = news.getCommentCount();

        CommentForm form = form("这是一条用于集成测试的评论。");
        Long commentId = commentService.addComment(news.getId(), form, reader);

        News afterCreate = newsService.getDetail(news.getId(), null);
        assertThat(afterCreate.getCommentCount()).isEqualTo(before + 1);
        assertThat(commentService.listVisibleByNewsId(news.getId()))
                .anyMatch(c -> c.getId().equals(commentId) && c.getContent().equals(form.getContent()));

        Long newsId = commentService.deleteComment(commentId, reader);
        assertThat(newsId).isEqualTo(news.getId());
        News afterDelete = newsService.getDetail(news.getId(), null);
        assertThat(afterDelete.getCommentCount()).isEqualTo(before);
        assertThat(commentService.listVisibleByNewsId(news.getId()))
                .noneMatch(c -> c.getId().equals(commentId));
    }

    @Test
    void shouldForbidDeletingOthersCommentButAllowAdmin() {
        News news = publishedArticle("校园文化节");
        Long commentId = commentService.addComment(news.getId(), form("仅评论者本人可以取消。"), reader);

        assertThatThrownBy(() -> commentService.deleteComment(commentId, otherReader))
                .isInstanceOf(ForbiddenException.class);
        assertThat(commentService.listVisibleByNewsId(news.getId()))
                .anyMatch(c -> c.getId().equals(commentId));

        commentService.deleteComment(commentId, admin);
        assertThat(commentService.listVisibleByNewsId(news.getId()))
                .noneMatch(c -> c.getId().equals(commentId));
    }

    @Test
    void shouldRejectCommentsOnUnpublishedNewsAndShortContent() {
        News draft = newsService.listManage(NewsStatus.DRAFT, null, null,
                authService.login("editor", "editor123"), 1, 10).getContent().get(0);
        assertThatThrownBy(() -> commentService.addComment(draft.getId(), form("评论不应成功"), reader))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("尚未发布");

        News news = publishedArticle("人工智能通识课程");
        assertThatThrownBy(() -> commentService.addComment(news.getId(), form("短"), reader))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("2 到 500");
    }

    private News publishedArticle(String titleKeyword) {
        return newsService.listPublished(null, 1, 50).getContent().stream()
                .filter(n -> n.getTitle().contains(titleKeyword))
                .findFirst().orElseThrow();
    }

    private CommentForm form(String content) {
        CommentForm form = new CommentForm();
        form.setContent(content);
        return form;
    }
}
