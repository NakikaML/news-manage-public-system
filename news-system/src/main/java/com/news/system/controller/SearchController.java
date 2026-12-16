package com.news.system.controller;

import com.news.system.common.BusinessException;
import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.dto.SearchCriteria;
import com.news.system.dto.SearchResult;
import com.news.system.service.CategoryService;
import com.news.system.service.SearchService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 新闻搜索页面。
 * @author lzlzlxlxl
 */
@Controller
public class SearchController {

    private static final int MAX_RECENT_SEARCHES = 6;

    private final SearchService searchService;
    private final CategoryService categoryService;

    public SearchController(SearchService searchService, CategoryService categoryService) {
        this.searchService = searchService;
        this.categoryService = categoryService;
    }

    @GetMapping("/search")
    public String search(@ModelAttribute("criteria") SearchCriteria criteria, BindingResult bindingResult,
                         HttpSession session, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("searchError", "日期格式应为 yyyy-MM-dd，已忽略无效的日期条件");
            criteria.setStartDate(null);
            criteria.setEndDate(null);
            criteria.setPage(1);
        }
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        SearchResult result;
        try {
            result = searchService.search(criteria, user == null ? null : user.getId());
        } catch (BusinessException ex) {
            // 日期区间颠倒时给出提示，并忽略日期条件继续展示结果
            model.addAttribute("searchError", ex.getMessage());
            criteria.setStartDate(null);
            criteria.setEndDate(null);
            criteria.setPage(1);
            result = searchService.search(criteria, user == null ? null : user.getId());
        }
        model.addAttribute("result", result);
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("hotKeywords", searchService.hotKeywords());
        model.addAttribute("recentSearches", updateRecentSearches(criteria.getKeyword(), session));
        return "search";
    }

    private List<String> updateRecentSearches(String keyword, HttpSession session) {
        List<String> recent = readRecentSearches(session);
        if (keyword == null || keyword.isBlank()) {
            return recent;
        }
        String normalized = keyword.trim();
        recent.removeIf(item -> item.equalsIgnoreCase(normalized));
        recent.add(0, normalized);
        while (recent.size() > MAX_RECENT_SEARCHES) {
            recent.remove(recent.size() - 1);
        }
        session.setAttribute(SessionKeys.RECENT_SEARCHES, recent);
        return new ArrayList<>(recent);
    }

    @SuppressWarnings("unchecked")
    private List<String> readRecentSearches(HttpSession session) {
        Object value = session.getAttribute(SessionKeys.RECENT_SEARCHES);
        List<String> result = new ArrayList<>();
        if (value instanceof List<?>) {
            for (Object item : (List<Object>) value) {
                if (item instanceof String && !((String) item).isBlank()) {
                    result.add((String) item);
                }
            }
        }
        return result;
    }
}
