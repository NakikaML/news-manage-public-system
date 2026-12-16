package com.news.system.controller;

import com.news.system.common.BusinessException;
import com.news.system.common.ForbiddenException;
import com.news.system.common.NewsStatus;
import com.news.system.common.NotFoundException;
import com.news.system.common.PageResult;
import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.entity.Category;
import com.news.system.entity.Comment;
import com.news.system.entity.News;
import com.news.system.service.CategoryService;
import com.news.system.service.CommentService;
import com.news.system.service.NewsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 管理员后台：仪表盘、审核发布、禁止、评论与栏目管理。
 * @author lzlzlxlxl
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final NewsService newsService;
    private final CommentService commentService;
    private final CategoryService categoryService;

    public AdminController(NewsService newsService, CommentService commentService,
                           CategoryService categoryService) {
        this.newsService = newsService;
        this.commentService = commentService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        LoginUser admin = currentUser(session);
        model.addAttribute("totalNews", newsService.countAll());
        model.addAttribute("pendingCount", newsService.countByStatus(NewsStatus.PENDING));
        model.addAttribute("publishedCount", newsService.countByStatus(NewsStatus.PUBLISHED));
        model.addAttribute("bannedCount", newsService.countByStatus(NewsStatus.BANNED));
        model.addAttribute("draftCount", newsService.countByStatus(NewsStatus.DRAFT));
        model.addAttribute("rejectedCount", newsService.countByStatus(NewsStatus.REJECTED));
        model.addAttribute("commentCount", commentService.countAll());
        model.addAttribute("categoryCount", categoryService.countAll());
        model.addAttribute("pendingPage", newsService.listManage(NewsStatus.PENDING, null, null, admin, 1, 5));
        model.addAttribute("recentAudits", newsService.listRecentAudits(6));
        pageMeta(model, "OVERVIEW", "工作台概览");
        return "admin/dashboard";
    }

    @GetMapping("/audit")
    public String auditList(@RequestParam(defaultValue = "1") int page, HttpSession session, Model model) {
        LoginUser admin = currentUser(session);
        PageResult<News> pageData = newsService.listManage(NewsStatus.PENDING, null, null, admin, page, 5);
        model.addAttribute("pageData", pageData);
        model.addAttribute("recentAudits", newsService.listRecentAudits(8));
        pageMeta(model, "MODERATION", "新闻审核与发布");
        return "admin/audit-list";
    }

    @PostMapping("/audit/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam(required = false) String remark,
                          HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            newsService.approve(id, currentUser(session), remark);
            flash(redirectAttributes, true, "审核通过，新闻已发布");
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/audit";
    }

    @PostMapping("/audit/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String remark,
                         HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            newsService.reject(id, currentUser(session), remark);
            flash(redirectAttributes, true, "已驳回新闻，修改意见已记录");
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/audit";
    }

    @GetMapping("/news")
    public String newsList(@RequestParam(required = false) String status,
                           @RequestParam(required = false) String category,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "1") int page,
                           HttpSession session, Model model) {
        LoginUser admin = currentUser(session);
        NewsStatus statusFilter = NewsStatus.parse(status);
        PageResult<News> pageData = newsService.listManage(statusFilter, category, keyword, admin, page, 10);
        model.addAttribute("pageData", pageData);
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("statuses", NewsStatus.values());
        model.addAttribute("filterStatus", statusFilter == null ? "" : statusFilter.name());
        model.addAttribute("filterCategory", category == null ? "" : category);
        model.addAttribute("filterKeyword", keyword == null ? "" : keyword);
        pageMeta(model, "CONTENT", "新闻管理");
        return "admin/news-list";
    }

    @PostMapping("/news/{id}/ban")
    public String ban(@PathVariable Long id, @RequestParam(required = false) String reason,
                      HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            newsService.ban(id, currentUser(session), reason);
            flash(redirectAttributes, true, "新闻已禁止，前台不再展示");
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/news";
    }

    @PostMapping("/news/{id}/unban")
    public String unban(@PathVariable Long id, HttpSession session,
                        RedirectAttributes redirectAttributes) {
        try {
            newsService.unban(id, currentUser(session));
            flash(redirectAttributes, true, "已解除禁止，新闻恢复发布");
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/news";
    }

    @GetMapping("/comments")
    public String comments(@RequestParam(defaultValue = "1") int page, Model model) {
        PageResult<Comment> pageData = commentService.listAdmin(page, 10);
        model.addAttribute("pageData", pageData);
        pageMeta(model, "COMMUNITY", "评论管理");
        return "admin/comments";
    }

    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable Long id, HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            commentService.deleteComment(id, currentUser(session));
            flash(redirectAttributes, true, "评论已取消");
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/comments";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        List<Category> categories = categoryService.listAll();
        model.addAttribute("categories", categories);
        pageMeta(model, "CHANNELS", "新闻分栏管理");
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String addCategory(@RequestParam(required = false) String name,
                              RedirectAttributes redirectAttributes) {
        try {
            categoryService.add(name);
            flash(redirectAttributes, true, "栏目已添加");
        } catch (BusinessException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/rename")
    public String renameCategory(@PathVariable Long id, @RequestParam(required = false) String newName,
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.rename(id, newName);
            flash(redirectAttributes, true, "栏目已重命名，历史新闻的栏目已同步更新");
        } catch (BusinessException | NotFoundException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            flash(redirectAttributes, true, "栏目已删除");
        } catch (BusinessException | NotFoundException ex) {
            flash(redirectAttributes, false, ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    private void flash(RedirectAttributes redirectAttributes, boolean success, String message) {
        redirectAttributes.addFlashAttribute(success ? "success" : "error", message);
    }

    private LoginUser currentUser(HttpSession session) {
        return (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
    }

    private void pageMeta(Model model, String kicker, String title) {
        model.addAttribute("pageKicker", kicker);
        model.addAttribute("pageTitle", title);
    }
}
