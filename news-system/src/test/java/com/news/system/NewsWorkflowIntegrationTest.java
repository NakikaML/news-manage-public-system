package com.news.system;

import com.news.system.common.BusinessException;
import com.news.system.common.ForbiddenException;
import com.news.system.common.NewsStatus;
import com.news.system.common.NotFoundException;
import com.news.system.common.PageResult;
import com.news.system.dto.LoginUser;
import com.news.system.dto.NewsForm;
import com.news.system.entity.Category;
import com.news.system.entity.News;
import com.news.system.service.AuthService;
import com.news.system.service.CategoryService;
import com.news.system.service.NewsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 新闻采编、审核发布、禁止以及栏目同步的业务集成测试。
 * @author lzlzlxlxl
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class NewsWorkflowIntegrationTest {

    @Autowired
    private NewsService newsService;
    @Autowired
    private AuthService authService;
    @Autowired
    private CategoryService categoryService;

    private LoginUser admin;
    private LoginUser editor;
    private LoginUser reader;

    @BeforeEach
    void setUp() {
        admin = authService.login("admin", "admin123");
        editor = authService.login("editor", "editor123");
        reader = authService.login("user", "user123");
    }

    @Test
    void shouldCompleteAddSubmitApproveBanAndUnbanWorkflow() {
        NewsForm form = form("测试稿件：人工智能与课程建设", "科技");
        Long id = newsService.addNews(form, editor);

        News draft = newsService.getDetail(id, editor);
        assertThat(draft.getStatus()).isEqualTo(NewsStatus.DRAFT);
        assertThat(draft.getPublishedAt()).isNull();
        assertThatThrownBy(() -> newsService.getDetail(id, null))
                .isInstanceOf(NotFoundException.class);

        // 编辑在提交前可以修改草稿
        form.setTitle("测试稿件：人工智能与课程建设（修订）");
        newsService.updateNews(id, form, editor);
        assertThat(newsService.getDetail(id, editor).getTitle()).contains("修订");

        newsService.submitForReview(id, editor);
        assertThat(newsService.getDetail(id, editor).getStatus()).isEqualTo(NewsStatus.PENDING);

        newsService.approve(id, admin, "事实核对无误");
        News published = newsService.getDetail(id, null);
        assertThat(published.getStatus()).isEqualTo(NewsStatus.PUBLISHED);
        assertThat(published.getPublishedAt()).isNotNull();

        // 发布后编辑不能绕过审核直接修改
        assertThatThrownBy(() -> newsService.updateNews(id, form, editor))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("编辑不能直接修改");

        newsService.ban(id, admin, "测试禁止原因");
        assertThatThrownBy(() -> newsService.getDetail(id, null))
                .isInstanceOf(NotFoundException.class);
        News banned = newsService.getDetail(id, admin);
        assertThat(banned.getStatus()).isEqualTo(NewsStatus.BANNED);
        assertThat(banned.getBanReason()).isEqualTo("测试禁止原因");

        newsService.unban(id, admin);
        assertThat(newsService.getDetail(id, null).getStatus()).isEqualTo(NewsStatus.PUBLISHED);
    }

    @Test
    void shouldRejectWithRemarkAndAllowResubmission() {
        Long id = newsService.addNews(form("测试稿件：驳回后修改", "校园"), editor);
        newsService.submitForReview(id, editor);

        assertThatThrownBy(() -> newsService.reject(id, admin, " "))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("必须填写修改意见");
        newsService.reject(id, admin, "请补充采访记录");
        assertThat(newsService.getDetail(id, editor).getStatus()).isEqualTo(NewsStatus.REJECTED);

        NewsForm revised = form("测试稿件：驳回后修改（已补充）", "校园");
        newsService.updateNews(id, revised, editor);
        newsService.submitForReview(id, editor);
        assertThat(newsService.getDetail(id, editor).getStatus()).isEqualTo(NewsStatus.PENDING);
    }

    @Test
    void shouldEnforceRolesAtServiceLayer() {
        assertThatThrownBy(() -> newsService.addNews(form("测试稿件：越权创建", "科技"), reader))
                .isInstanceOf(ForbiddenException.class);

        Long id = newsService.addNews(form("测试稿件：编辑审核", "科技"), editor);
        newsService.submitForReview(id, editor);
        assertThatThrownBy(() -> newsService.approve(id, editor, "编辑不能自审"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void shouldSynchronizeNewsWhenCategoryIsRenamed() {
        Category target = categoryService.listAll().stream()
                .filter(c -> "其他".equals(c.getName()))
                .findFirst()
                .orElseThrow();
        categoryService.rename(target.getId(), "综合测试");

        assertThat(categoryService.listNames()).contains("综合测试").doesNotContain("其他");
        PageResult<News> renamed = newsService.listManage(null, "综合测试", null, admin, 1, 20);
        assertThat(renamed.getTotal()).isGreaterThan(0);
        assertThat(categoryService.listAll().stream()
                .filter(c -> "综合测试".equals(c.getName()))
                .findFirst().orElseThrow().getNewsCount()).isGreaterThan(0);
    }

    @Test
    void shouldReturnNotPublishedArticlesOnlyToTheirOwnerOrAdmin() {
        Long id = newsService.addNews(form("测试稿件：待审核预览", "文化"), editor);
        newsService.submitForReview(id, editor);

        assertThat(newsService.getDetail(id, editor).getStatus()).isEqualTo(NewsStatus.PENDING);
        assertThat(newsService.getDetail(id, admin).getStatus()).isEqualTo(NewsStatus.PENDING);
        assertThatThrownBy(() -> newsService.getDetail(id, reader))
                .isInstanceOf(NotFoundException.class);
    }

    private NewsForm form(String title, String category) {
        NewsForm form = new NewsForm();
        form.setTitle(title);
        form.setCategory(category);
        form.setAuthor("测试编辑");
        form.setSummary("用于验证新闻工作流的测试摘要。");
        form.setContent("用于验证新闻工作流的测试正文，包含人工智能与课程建设等关键词。");
        form.setTop(Boolean.FALSE);
        return form;
    }
}
