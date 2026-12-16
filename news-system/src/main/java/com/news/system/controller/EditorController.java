package com.news.system.controller;

import com.news.system.common.BusinessException;
import com.news.system.common.ForbiddenException;
import com.news.system.common.NewsStatus;
import com.news.system.common.NotFoundException;
import com.news.system.common.SessionKeys;
import com.news.system.common.PageResult;
import com.news.system.dto.LoginUser;
import com.news.system.dto.NewsForm;
import com.news.system.entity.News;
import com.news.system.service.CategoryService;
import com.news.system.service.NewsService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 编辑部工作台：新闻增加、修改与提交审核。
 * @author lzlzlxlxl
 */
@Controller
@RequestMapping("/editor")
public class EditorController {

    private final NewsService newsService;
    private final CategoryService categoryService;

    public EditorController(NewsService newsService, CategoryService categoryService) {
        this.newsService = newsService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String index() {
        return "redirect:/editor/news";
    }

    @GetMapping("/news")
    public String list(@RequestParam(required = false) String status,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int page,
                       HttpSession session, Model model) {
        LoginUser operator = currentUser(session);
        NewsStatus statusFilter = NewsStatus.parse(status);
        PageResult<News> pageData = newsService.listManage(statusFilter, category, keyword,
                operator, page, 10);
        model.addAttribute("pageData", pageData);
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("statuses", NewsStatus.values());
        model.addAttribute("filterStatus", statusFilter == null ? "" : statusFilter.name());
        model.addAttribute("filterCategory", category == null ? "" : category);
        model.addAttribute("filterKeyword", keyword == null ? "" : keyword);
        model.addAttribute("pageKicker", "EDITORIAL");
        model.addAttribute("pageTitle", operator.isAdmin() ? "新闻管理" : "我的稿件");
        return "editor/news-list";
    }

    @GetMapping("/news/new")
    public String createForm(Model model) {
        model.addAttribute("newsForm", new NewsForm());
        addFormMeta(model, null, false, "/editor/news", "新增新闻");
        return "editor/news-form";
    }

    @PostMapping("/news")
    public String create(@Valid @ModelAttribute("newsForm") NewsForm form, BindingResult bindingResult,
                         HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addFormMeta(model, null, false, "/editor/news", "新增新闻");
            return "editor/news-form";
        }
        try {
            Long id = newsService.addNews(form, currentUser(session));
            redirectAttributes.addFlashAttribute("success", "新闻已保存为草稿，可在下方提交审核");
            return "redirect:/news/" + id;
        } catch (BusinessException | ForbiddenException ex) {
            model.addAttribute("formError", ex.getMessage());
            addFormMeta(model, null, false, "/editor/news", "新增新闻");
            return "editor/news-form";
        }
    }

    @GetMapping("/news/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        LoginUser operator = currentUser(session);
        News news = newsService.getForEdit(id, operator);
        model.addAttribute("newsForm", toForm(news));
        model.addAttribute("news", news);
        addFormMeta(model, id, true, "/editor/news/" + id, "修改新闻");
        return "editor/news-form";
    }

    @PostMapping("/news/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("newsForm") NewsForm form,
                         BindingResult bindingResult, HttpSession session, Model model,
                         RedirectAttributes redirectAttributes) {
        LoginUser operator = currentUser(session);
        if (bindingResult.hasErrors()) {
            addFormMeta(model, id, true, "/editor/news/" + id, "修改新闻");
            return "editor/news-form";
        }
        try {
            newsService.updateNews(id, form, operator);
            redirectAttributes.addFlashAttribute("success", "新闻修改已保存");
            return "redirect:/news/" + id;
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            model.addAttribute("formError", ex.getMessage());
            addFormMeta(model, id, true, "/editor/news/" + id, "修改新闻");
            return "editor/news-form";
        }
    }

    @PostMapping("/news/{id}/submit")
    public String submit(@PathVariable Long id, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        try {
            newsService.submitForReview(id, currentUser(session));
            redirectAttributes.addFlashAttribute("success", "已提交审核，请等待管理员处理");
            return "redirect:/news/" + id;
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/editor/news";
        }
    }

    private void addFormMeta(Model model, Long newsId, boolean editing, String formAction, String pageTitle) {
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("newsId", newsId);
        model.addAttribute("editing", editing);
        model.addAttribute("newsFormAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("pageKicker", "EDITORIAL");
    }

    private NewsForm toForm(News news) {
        NewsForm form = new NewsForm();
        form.setTitle(news.getTitle());
        form.setCategory(news.getCategory());
        form.setAuthor(news.getAuthor());
        form.setSummary(news.getSummary());
        form.setContent(news.getContent());
        form.setTop(news.getTop());
        return form;
    }

    private LoginUser currentUser(HttpSession session) {
        return (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
    }
}
