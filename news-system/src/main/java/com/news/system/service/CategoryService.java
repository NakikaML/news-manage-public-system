package com.news.system.service;

import com.news.system.entity.Category;

import java.util.List;

/**
 * 新闻分栏（栏目）管理。
 * @author lzlzlxlxl
 */
public interface CategoryService {

    List<Category> listAll();

    List<String> listNames();

    void add(String name);

    void rename(Long id, String newName);

    void delete(Long id);

    long countAll();
}
