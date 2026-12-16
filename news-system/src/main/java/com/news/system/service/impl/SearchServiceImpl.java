package com.news.system.service.impl;

import com.news.system.common.BusinessException;
import com.news.system.common.HtmlHighlighter;
import com.news.system.common.PageResult;
import com.news.system.dto.SearchCriteria;
import com.news.system.dto.SearchItem;
import com.news.system.dto.SearchResult;
import com.news.system.entity.HotKeyword;
import com.news.system.entity.News;
import com.news.system.mapper.NewsMapper;
import com.news.system.mapper.SearchLogMapper;
import com.news.system.service.SearchLogService;
import com.news.system.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 新闻搜索实现。
 * <p>
 * 关键词按空白切分为多个词项，词项之间采用 AND 语义；
 * 每个词项在标题、摘要、正文中做包含匹配，并按命中位置加权计算相关度。
 * 该实现不依赖全文索引，对中文分词无特殊要求，适合课程项目的数据规模。
 * @author lzlzlxlxl
 */
@Service
@Transactional(readOnly = true)
public class SearchServiceImpl implements SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchServiceImpl.class);
    private static final int PAGE_SIZE = 8;
    private static final int MAX_TERMS = 5;
    private static final int MAX_KEYWORD_LENGTH = 100;
    private static final int HOT_WINDOW_DAYS = 30;

    private final NewsMapper newsMapper;
    private final SearchLogMapper searchLogMapper;
    private final SearchLogService searchLogService;

    public SearchServiceImpl(NewsMapper newsMapper, SearchLogMapper searchLogMapper,
                             SearchLogService searchLogService) {
        this.newsMapper = newsMapper;
        this.searchLogMapper = searchLogMapper;
        this.searchLogService = searchLogService;
    }

    @Override
    public SearchResult search(SearchCriteria criteria, Long userId) {
        SearchCriteria source = criteria == null ? new SearchCriteria() : criteria;
        String keyword = normalizeKeyword(source.getKeyword());
        List<String> terms = splitTerms(keyword);
        String category = isBlank(source.getCategory()) ? null : source.getCategory().trim();
        LocalDateTime start = source.getStartDate() == null
                ? null : source.getStartDate().atStartOfDay();
        LocalDateTime endExclusive = source.getEndDate() == null
                ? null : source.getEndDate().plusDays(1).atStartOfDay();
        validateDateRange(source.getStartDate(), source.getEndDate());

        String sort = normalizeSort(source.getSort(), keyword);
        long total = newsMapper.countSearchPublished(terms, category, start, endExclusive);
        int totalPages = (int) Math.ceil(total / (double) PAGE_SIZE);
        int page = Math.max(1, source.getPage());
        if (totalPages > 0) {
            page = Math.min(page, totalPages);
        }
        int offset = (page - 1) * PAGE_SIZE;
        List<News> newsList = total == 0 ? List.of()
                : newsMapper.searchPublished(terms, category, start, endExclusive, sort, offset, PAGE_SIZE);

        List<SearchItem> items = new ArrayList<>(newsList.size());
        for (News news : newsList) {
            String titleHtml = HtmlHighlighter.highlight(news.getTitle(), terms);
            String sourceText = isBlank(news.getSummary()) ? news.getContent() : news.getSummary();
            String summaryHtml = HtmlHighlighter.excerpt(sourceText, terms, 140);
            items.add(new SearchItem(news.getId(), news.getCategory(), titleHtml, summaryHtml,
                    news.getAuthor(), news.getPublishedAt(), news.getViews(), news.getCommentCount()));
        }

        if (!keyword.isEmpty()) {
            try {
                // 搜索日志用独立事务写入，失败不影响查询结果
                searchLogService.record(keyword, userId);
            } catch (RuntimeException ex) {
                log.warn("搜索日志写入失败，关键词={}", keyword, ex);
            }
        }
        return new SearchResult(new PageResult<>(items, total, page, PAGE_SIZE), terms);
    }

    @Override
    public List<HotKeyword> hotKeywords() {
        return searchLogMapper.findHotKeywords(
                LocalDateTime.now().minusDays(HOT_WINDOW_DAYS), 8);
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return "";
        }
        String normalized = keyword.replaceAll("[\\p{Cntrl}]", " ").trim();
        return normalized.length() > MAX_KEYWORD_LENGTH
                ? normalized.substring(0, MAX_KEYWORD_LENGTH) : normalized;
    }

    private List<String> splitTerms(String keyword) {
        if (keyword.isEmpty()) {
            return List.of();
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String token : keyword.split("\\s+")) {
            if (token.isBlank()) {
                continue;
            }
            String term = token.length() > 30 ? token.substring(0, 30) : token;
            unique.putIfAbsent(term.toLowerCase(Locale.ROOT), term);
            if (unique.size() >= MAX_TERMS) {
                break;
            }
        }
        return new ArrayList<>(unique.values());
    }

    private String normalizeSort(String sort, String keyword) {
        if (sort != null) {
            String normalized = sort.trim().toUpperCase(Locale.ROOT);
            if ("LATEST".equals(normalized) || "OLDEST".equals(normalized)
                    || "RELEVANCE".equals(normalized)) {
                return normalized;
            }
        }
        return keyword.isEmpty() ? "LATEST" : "RELEVANCE";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
