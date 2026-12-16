package com.news.system.common;

import java.util.List;

/**
 * 简单分页结果，避免为了分页引入额外框架。
 * @author lzlzlxlxl
 */
public class PageResult<T> {

    private final List<T> content;
    private final long total;
    private final int page;
    private final int size;
    private final int totalPages;

    public PageResult(List<T> content, long total, int page, int size) {
        this.content = content;
        this.total = total;
        this.page = page;
        this.size = size;
        this.totalPages = (int) Math.ceil(total / (double) size);
    }

    public List<T> getContent() {
        return content;
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasPrevious() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < totalPages;
    }

    public int getPreviousPage() {
        return Math.max(1, page - 1);
    }

    public int getNextPage() {
        return Math.min(Math.max(1, totalPages), page + 1);
    }

    public long getFromIndex() {
        return total == 0 ? 0 : (long) (page - 1) * size + 1;
    }

    public long getToIndex() {
        return Math.min(total, (long) page * size);
    }
}
