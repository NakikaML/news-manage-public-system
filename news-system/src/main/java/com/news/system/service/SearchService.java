package com.news.system.service;

import com.news.system.dto.SearchCriteria;
import com.news.system.dto.SearchResult;
import com.news.system.entity.HotKeyword;

import java.util.List;

/**
 * 新闻搜索与热搜词。
 * @author lzlzlxlxl
 */
public interface SearchService {

    SearchResult search(SearchCriteria criteria, Long userId);

    List<HotKeyword> hotKeywords();
}
