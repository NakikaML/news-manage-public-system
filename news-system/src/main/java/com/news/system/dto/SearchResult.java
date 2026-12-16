package com.news.system.dto;

import com.news.system.common.PageResult;

import java.util.List;

/**
 * 搜索返回值：分页结果 + 本次查询词项。
 * @author lzlzlxlxl
 */
public class SearchResult {

    private final PageResult<SearchItem> page;
    private final List<String> terms;

    public SearchResult(PageResult<SearchItem> page, List<String> terms) {
        this.page = page;
        this.terms = terms;
    }

    public PageResult<SearchItem> getPage() {
        return page;
    }

    public List<String> getTerms() {
        return terms;
    }
}
