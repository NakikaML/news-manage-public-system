package com.news.system.controller;

import com.news.system.common.NewsStatus;
import com.news.system.common.PageResult;
import com.news.system.common.SessionKeys;
import com.news.system.dto.CommentForm;
import com.news.system.dto.LoginUser;
import com.news.system.entity.Comment;
import com.news.system.entity.News;
import com.news.system.entity.NewsAuditLog;
import com.news.system.service.CategoryService;
import com.news.system.service.CommentService;
import com.news.system.service.NewsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 前台新闻列表与详情。
 * @author Bestchickenman
 */
@Controller
public class NewsController {

    private final NewsService newsService;
    private final CommentService commentService;
    private final CategoryService categoryService;

    public NewsController(NewsService newsService, CommentService commentService,
                          CategoryService categoryService) {
        this.newsService = newsService;
        this.commentService = commentService;
        this.categoryService = categoryService;
    }

    @GetMapping("/news")
    public String index() {
        return "redirect:/news/list";
    }

    @GetMapping("/news/list")
    public String list(@RequestParam(required = false) String category,
                       @RequestParam(defaultValue = "1") int page, Model model) {
        PageResult<News> pageResult = newsService.listPublished(category, page, 8);
        model.addAttribute("pageData", pageResult);
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("currentCategory", category == null ? "" : category);
        return "news/list";
    }

    @GetMapping("/news/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        LoginUser currentUser = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        News news = newsService.getDetail(id, currentUser);
        model.addAttribute("news", news);
        List<Comment> comments = news.getStatus() == NewsStatus.PUBLISHED
                ? commentService.listVisibleByNewsId(id) : List.of();
        model.addAttribute("comments", comments);
        model.addAttribute("commentForm", new CommentForm());
        model.addAttribute("relatedNews", newsService.listRelated(id, news.getCategory(), 4));
        model.addAttribute("loginRedirect", "/news/" + id);
        if (currentUser != null && currentUser.isStaff() && news.getStatus() != NewsStatus.PUBLISHED) {
            List<NewsAuditLog> audits = newsService.listAudits(id);
            model.addAttribute("auditLogs", audits);
        }
        return "news/detail";
    }
}
