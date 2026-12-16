package com.news.system.controller;

import com.news.system.entity.News;
import com.news.system.mapper.NewsMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 新闻禁止模块：
 * 管理员可禁止已发布新闻、取消禁止并恢复发布；被禁止新闻对普通访客不可见。
 * <p>
 * 注意：禁止/取消禁止会写入 news_review 审核日志，记录操作人与原因。
 */
@Controller
public class BanController {

    private final NewsMapper newsMapper;

    public BanController(NewsMapper newsMapper) {
        this.newsMapper = newsMapper;
    }

    /** 禁止新闻：管理员将已发布新闻标记为 BANNED */
    @GetMapping("/news/banned")
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public String bannedList(Model model) {
        List<News> banned = newsMapper.selectBanned();
        model.addAttribute("newsList", banned);
        model.addAttribute("pageTitle", "已禁止新闻");
        return "news/banned";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/news/ban/{id}")
    public String ban(@PathVariable Long id,
                      @RequestParam long revision,
                      @RequestParam(required = false) String reason,
                      org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new IllegalArgumentException("新闻不存在，无法禁止，编号：" + id);
        }
        if (!"PUBLISHED".equals(news.getStatus())) {
            throw new IllegalArgumentException("只有已发布的新闻才能禁止");
        }
        String note = reason == null ? "" : reason.strip();
        if (note.length() > 500) {
            throw new IllegalArgumentException("禁止原因不能超过500字");
        }
        int rows = newsMapper.banNews(id, revision);
        if (rows != 1) {
            throw new IllegalArgumentException("稿件状态或版本已变化，请刷新后重新操作");
        }
        String reviewer = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        newsMapper.logReview(id, revision + 1, reviewer, "BANNED", note);
        ra.addFlashAttribute("success", "新闻已禁止");
        return "redirect:/news/" + id;
    }

    /** 取消禁止：管理员将被禁止的新闻恢复为已发布 */
    @PreAuthorize("hasRole('ADMIN')")
    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/news/unban/{id}")
    public String unban(@PathVariable Long id,
                        @RequestParam long revision,
                        @RequestParam(required = false) String reason,
                        org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new IllegalArgumentException("新闻不存在，无法取消禁止，编号：" + id);
        }
        if (!"BANNED".equals(news.getStatus())) {
            throw new IllegalArgumentException("只有已禁止的新闻才能取消禁止");
        }
        String note = reason == null || reason.isBlank() ? "取消禁止" : reason.strip();
        if (note.length() > 500) {
            throw new IllegalArgumentException("原因不能超过500字");
        }
        int rows = newsMapper.unbanNews(id, revision);
        if (rows != 1) {
            throw new IllegalArgumentException("稿件状态或版本已变化，请刷新后重新操作");
        }
        String reviewer = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        newsMapper.logReview(id, revision + 1, reviewer, "PUBLISHED", note);
        ra.addFlashAttribute("success", "已取消禁止，新闻恢复发布");
        return "redirect:/news/" + id;
    }
}
