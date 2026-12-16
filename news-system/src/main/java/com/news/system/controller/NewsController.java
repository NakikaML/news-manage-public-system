package com.news.system.controller;

import com.news.system.entity.News;
import com.news.system.service.NewsService;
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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 新闻管理控制器：负责页面展示与新闻的增加、修改
 * @author Bestchickenman
 */
@Controller
@RequestMapping
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @ModelAttribute
    public void roles(org.springframework.security.core.Authentication auth, Model model) {
        boolean admin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("reviewAdmin", admin);
        model.addAttribute("newsStaff", admin || auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EDITOR")));
    }

    @GetMapping("/news/review")
    public String review(@RequestParam(defaultValue = "PENDING") String status, Model model) {
        model.addAttribute("newsList", newsService.queue(status));
        model.addAttribute("queueStatus", status);
        return "news/review";
    }

    /** 首页：热点新闻 + 新闻分栏 */
    @GetMapping({"", "/", "/home"})
    public String home(Model model) {
        model.addAttribute("latestNews", newsService.listLatest(5));
        model.addAttribute("categoryMap", groupByCategory(newsService.listAll()));
        return "home";
    }

    /** 新闻列表页 */
    @GetMapping("/news/list")
    public String list(@RequestParam(required = false) String category, Model model) {
        List<News> all = newsService.listAll();
        model.addAttribute("newsList", filterByCategory(all, category));
        model.addAttribute("currentCategory", category);
        model.addAttribute("categories", CATEGORIES);
        return "news/list";
    }

    /** 新闻详情页 */
    @GetMapping("/news/{id}")
    public String detail(@PathVariable Long id, Model model) {
        News news = newsService.getById(id);
        if (news == null) {
            throw new IllegalArgumentException("新闻不存在，编号：" + id);
        }
        if (Boolean.TRUE.equals(model.getAttribute("newsStaff"))) {
            model.addAttribute("history", newsService.history(id));
        } else if (!"PUBLISHED".equals(news.getStatus())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        }
        model.addAttribute("news", news);
        return "news/detail";
    }

    /** 新增新闻页面 */
    @GetMapping("/news/add")
    public String addForm(Model model) {
        News news = new News();
        news.setStatus("DRAFT");
        model.addAttribute("news", news);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("formAction", "/news/add");
        model.addAttribute("pageTitle", "新增新闻");
        return "news/form";
    }

    /** 保存新增新闻 */
    @PostMapping("/news/add")
    public String add(@Valid @ModelAttribute("news") News news, BindingResult bindingResult,
                      Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            model.addAttribute("formAction", "/news/add");
            model.addAttribute("pageTitle", "新增新闻");
            return "news/form";
        }
        Long id = newsService.addNews(news);
        redirectAttributes.addFlashAttribute("success", "新闻新增成功！");
        return "redirect:/news/" + id;
    }

    /** 编辑新闻页面 */
    @GetMapping("/news/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        News news = newsService.getById(id);
        if (news == null) {
            throw new IllegalArgumentException("新闻不存在，无法修改，编号：" + id);
        }
        if ("PENDING".equals(news.getStatus()) || "BANNED".equals(news.getStatus()))
            throw new IllegalArgumentException("待审核或已禁止的新闻不能修改");
        model.addAttribute("news", news);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("formAction", "/news/edit/" + id);
        model.addAttribute("pageTitle", "修改新闻");
        return "news/form";
    }

    /** 保存新闻修改 */
    @PostMapping("/news/edit/{id}")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("news") News news,
                       BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        news.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            model.addAttribute("formAction", "/news/edit/" + id);
            model.addAttribute("pageTitle", "修改新闻");
            return "news/form";
        }
        newsService.updateNews(news);
        redirectAttributes.addFlashAttribute("success", "新闻修改成功！");
        return "redirect:/news/" + id;
    }

    /** 调整新闻状态（草稿/待审核/已发布/已禁止） */
    @PostMapping("/news/status/{id}")
    public String changeStatus(@PathVariable Long id, @RequestParam String status,
                               @RequestParam long revision, @RequestParam(required = false) String reason,
                               RedirectAttributes redirectAttributes) {
        newsService.changeStatus(id, revision, status, reason);
        redirectAttributes.addFlashAttribute("success", "状态已更新为：" + statusName(status));
        return "redirect:/news/" + id;
    }

    /** 固定栏目列表 */
    private static final String[] CATEGORIES = {"时政", "校园", "科技", "体育", "文化", "其他"};

    private static String statusName(String status) {
        switch (status) {
            case "DRAFT":
                return "草稿";
            case "PENDING":
                return "待审核";
            case "PUBLISHED":
                return "已发布";
            case "BANNED":
                return "已禁止";
            default:
                return status;
        }
    }

    private static List<News> filterByCategory(List<News> all, String category) {
        if (category == null || category.isBlank()) {
            return all;
        }
        List<News> result = new ArrayList<>();
        for (News news : all) {
            if (category.equals(news.getCategory())) {
                result.add(news);
            }
        }
        return result;
    }

    private static Map<String, List<News>> groupByCategory(List<News> all) {
        Map<String, List<News>> map = new LinkedHashMap<>();
        for (String category : CATEGORIES) {
            map.put(category, new ArrayList<>());
        }
        for (News news : all) {
            map.computeIfAbsent(news.getCategory(), k -> new ArrayList<>()).add(news);
        }
        return map;
    }
}
