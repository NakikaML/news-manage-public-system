package com.news.system.service;

import com.news.system.entity.SearchLog;
import com.news.system.mapper.SearchLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 搜索日志写入。使用独立事务，日志写入失败不能影响搜索主流程。
 * @author lzlzlxlxl
 */
@Service
public class SearchLogService {

    private final SearchLogMapper searchLogMapper;

    public SearchLogService(SearchLogMapper searchLogMapper) {
        this.searchLogMapper = searchLogMapper;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void record(String keyword, Long userId) {
        SearchLog log = new SearchLog();
        log.setKeyword(keyword);
        log.setUserId(userId);
        log.setCreatedAt(LocalDateTime.now());
        searchLogMapper.insert(log);
    }
}
