package com.news.system;

import com.news.system.entity.News;
import com.news.system.service.NewsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Bestchickenman
 */
@SpringBootTest
class ReviewTest {
    @Autowired NewsService news;

    void login(String name, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(name, null,
                        AuthorityUtils.createAuthorityList("ROLE_" + role)));
    }

    @AfterEach
    void logout() {
        SecurityContextHolder.clearContext();
    }

    News article(String status) {
        News n = new News();
        n.setTitle("讲座通知");
        n.setCategory("校园");
        n.setContent("周五下午两点");
        n.setStatus(status);
        return n;
    }

    @Test
    void reviewAndResubmit() {
        login("user", "USER");
        assertThrows(AccessDeniedException.class, () -> news.addNews(article("DRAFT")));
        login("editor", "EDITOR");
        assertThrows(IllegalArgumentException.class, () -> news.addNews(article("PUBLISHED")));
        Long id = news.addNews(article("DRAFT"));
        news.changeStatus(id, 0, "PENDING", null);
        assertThrows(AccessDeniedException.class, () -> news.changeStatus(id, 1, "PUBLISHED", ""));
        login("admin", "ADMIN");
        assertThrows(IllegalArgumentException.class, () -> news.changeStatus(id, 1, "DRAFT", " "));
        news.changeStatus(id, 1, "DRAFT", "补充地点");
        News edited = news.getById(id);
        edited.setContent("周五下午两点，报告厅");
        edited.setStatus("PENDING");
        news.updateNews(edited);
        assertThrows(IllegalArgumentException.class, () -> news.changeStatus(id, 1, "PUBLISHED", ""));
        assertTrue(news.listAll().stream().noneMatch(n -> id.equals(n.getId())));
        news.changeStatus(id, 3, "PUBLISHED", null);
        assertEquals("补充地点", news.history(id).get(1).reason());
        assertTrue(news.listAll().stream().anyMatch(n -> id.equals(n.getId())));
        assertThrows(IllegalArgumentException.class, () -> news.changeStatus(id, 3, "PUBLISHED", ""));
    }

    @Test
    void logInsertFailureRollsBackPublication() {
        login("admin", "ADMIN");
        Long id = news.addNews(article("PENDING"));
        login("x".repeat(51), "ADMIN"); // 超出 reviewer 列长度，强制日志写入失败
        assertThrows(org.springframework.dao.DataAccessException.class,
                () -> news.changeStatus(id, 0, "PUBLISHED", ""));
        assertEquals("PENDING", news.getById(id).getStatus());
        assertEquals(0L, news.getById(id).getRevision().longValue());
        assertTrue(news.history(id).isEmpty());
    }
}
