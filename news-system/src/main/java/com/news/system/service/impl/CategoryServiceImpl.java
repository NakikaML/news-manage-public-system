package com.news.system.service.impl;

import com.news.system.common.BusinessException;
import com.news.system.common.NotFoundException;
import com.news.system.entity.Category;
import com.news.system.mapper.CategoryMapper;
import com.news.system.mapper.NewsMapper;
import com.news.system.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 新闻分栏管理实现。
 * @author lzlzlxlxl
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final NewsMapper newsMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper, NewsMapper newsMapper) {
        this.categoryMapper = categoryMapper;
        this.newsMapper = newsMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> listAll() {
        return categoryMapper.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listNames() {
        List<String> names = new ArrayList<>();
        for (Category category : categoryMapper.findAll()) {
            names.add(category.getName());
        }
        return names;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(String name) {
        String normalized = normalizeName(name);
        if (categoryMapper.findByName(normalized) != null) {
            throw new BusinessException("栏目“" + normalized + "”已存在");
        }
        Category category = new Category();
        category.setName(normalized);
        category.setSortNo(categoryMapper.maxSortNo() + 1);
        category.setCreatedAt(LocalDateTime.now());
        categoryMapper.insert(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rename(Long id, String newName) {
        Category category = categoryMapper.findById(id);
        if (category == null) {
            throw new NotFoundException("栏目不存在");
        }
        String normalized = normalizeName(newName);
        if (normalized.equals(category.getName())) {
            return;
        }
        Category duplicate = categoryMapper.findByName(normalized);
        if (duplicate != null && !duplicate.getId().equals(id)) {
            throw new BusinessException("栏目“" + normalized + "”已存在");
        }
        // 栏目名在新闻表中冗余存储；改名与历史新闻同步处于同一事务
        categoryMapper.updateName(id, normalized);
        newsMapper.updateCategoryName(category.getName(), normalized);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Category category = categoryMapper.findById(id);
        if (category == null) {
            throw new NotFoundException("栏目不存在");
        }
        long newsCount = newsMapper.countByCategory(category.getName());
        if (newsCount > 0) {
            throw new BusinessException("该栏目下还有 " + newsCount + " 篇新闻，不能直接删除");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return categoryMapper.countAll();
    }

    private String normalizeName(String name) {
        if (name == null) {
            throw new BusinessException("栏目名称不能为空");
        }
        String normalized = name.trim();
        if (normalized.length() < 2 || normalized.length() > 20) {
            throw new BusinessException("栏目名称长度需在 2 到 20 个字符之间");
        }
        return normalized;
    }
}
