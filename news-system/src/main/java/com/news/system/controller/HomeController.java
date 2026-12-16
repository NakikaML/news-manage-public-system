package com.news.system.controller;

import com.news.system.entity.Category;
import com.news.system.entity.News;
import com.news.system.service.CategoryService;
import com.news.system.service.NewsService;
import com.news.system.service.SearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台首页：头条、新闻分栏与热门搜索。
 * @author lzlzlxlxl
 */
@Controller
public class HomeController {

    private final NewsService newsService;
    private final CategoryService categoryService;
    private final SearchService searchService;

    public HomeController(NewsService newsService, CategoryService categoryService,
                          SearchService searchService) {
        this.newsService = newsService;
        this.categoryService = categoryService;
        this.searchService = searchService;
    }

    @GetMapping({"", "/", "/home"})
    public String home(Model model) {
        List<News> latest = newsService.listLatestPublished(8);
        model.addAttribute("featuredNews", latest.size() > 3 ? latest.subList(0, 3) : latest);
        model.addAttribute("latestNews", latest);
        Map<String, List<News>> categoryNews = new LinkedHashMap<>();
        for (Category category : categoryService.listAll()) {
            categoryNews.put(category.getName(), newsService.listByCategory(category.getName(), 4));
        }
        model.addAttribute("categoryNews", categoryNews);
        model.addAttribute("hotKeywords", searchService.hotKeywords());
        return "home";
    }
}
