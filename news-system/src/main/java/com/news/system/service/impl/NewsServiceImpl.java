package com.news.system.service.impl;

import com.news.system.common.AuditAction;
import com.news.system.common.BusinessException;
import com.news.system.common.ForbiddenException;
import com.news.system.common.NewsStatus;
import com.news.system.common.NotFoundException;
import com.news.system.common.PageResult;
import com.news.system.dto.LoginUser;
import com.news.system.dto.NewsForm;
import com.news.system.entity.News;
import com.news.system.entity.NewsAuditLog;
import com.news.system.mapper.CategoryMapper;
import com.news.system.mapper.NewsAuditMapper;
import com.news.system.mapper.NewsMapper;
import com.news.system.service.NewsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 新闻业务实现。
 * 审核、禁止等动作采用“条件更新 + 审计日志”的模式，并放在同一个事务中：
 * 只要审计日志写入失败，状态变更会一起回滚。
 * @author Bestchickenman
 */
@Service
@Transactional(readOnly = true)
public class NewsServiceImpl implements NewsService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int SUMMARY_LENGTH = 150;

    private final NewsMapper newsMapper;
    private final NewsAuditMapper newsAuditMapper;
    private final CategoryMapper categoryMapper;

    public NewsServiceImpl(NewsMapper newsMapper, NewsAuditMapper newsAuditMapper,
                           CategoryMapper categoryMapper) {
        this.newsMapper = newsMapper;
        this.newsAuditMapper = newsAuditMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public PageResult<News> listPublished(String category, int page, int size) {
        String normalizedCategory = normalizeCategory(category);
        int pageSize = normalizeSize(size, 8);
        long total = newsMapper.countPublished(normalizedCategory);
        int normalizedPage = normalizePage(page, total, pageSize);
        List<News> content = newsMapper.selectPublishedList(
                normalizedCategory, (normalizedPage - 1) * pageSize, pageSize);
        return new PageResult<>(content, total, normalizedPage, pageSize);
    }

    @Override
    public List<News> listLatestPublished(int limit) {
        return newsMapper.selectLatestPublished(Math.max(1, Math.min(limit, 50)));
    }

    @Override
    public List<News> listByCategory(String category, int limit) {
        if (category == null || category.isBlank()) {
            return List.of();
        }
        return newsMapper.selectPublishedByCategory(category.trim(), Math.max(1, Math.min(limit, 50)));
    }

    @Override
    public List<News> listRelated(Long newsId, String category, int limit) {
        return newsMapper.selectRelated(category, newsId, Math.max(1, Math.min(limit, 20)));
    }

    @Override
    public PageResult<News> listManage(NewsStatus status, String category, String keyword,
                                       LoginUser operator, int page, int size) {
        requireStaff(operator);
        Long createdBy = operator.isAdmin() ? null : operator.getId();
        String normalizedCategory = normalizeCategory(category);
        String normalizedKeyword = normalizeKeyword(keyword);
        int pageSize = normalizeSize(size, 10);
        long total = newsMapper.countManageList(status, normalizedCategory, normalizedKeyword, createdBy);
        int normalizedPage = normalizePage(page, total, pageSize);
        List<News> content = newsMapper.selectManageList(status, normalizedCategory, normalizedKeyword,
                createdBy, (normalizedPage - 1) * pageSize, pageSize);
        return new PageResult<>(content, total, normalizedPage, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public News getDetail(Long id, LoginUser currentUser) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new NotFoundException("新闻不存在或已被移除");
        }
        if (news.getStatus() == NewsStatus.PUBLISHED) {
            newsMapper.incrementViews(id);
            news.setViews((news.getViews() == null ? 0 : news.getViews()) + 1);
            return news;
        }
        boolean canPreview = currentUser != null
                && (currentUser.isAdmin()
                || (currentUser.isEditor() && Objects.equals(news.getCreatedBy(), currentUser.getId())));
        if (!canPreview) {
            throw new NotFoundException("新闻不存在或尚未发布");
        }
        return news;
    }

    @Override
    public News getForEdit(Long id, LoginUser operator) {
        requireStaff(operator);
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new NotFoundException("新闻不存在，无法修改");
        }
        if (!operator.isAdmin()) {
            if (!Objects.equals(news.getCreatedBy(), operator.getId())) {
                throw new ForbiddenException("只能修改自己创建的新闻");
            }
            if (!news.getStatus().isAuthorEditable()) {
                throw new BusinessException("当前状态为“" + news.getStatusLabel()
                        + "”，编辑不能直接修改，请联系管理员驳回或使用管理员账号");
            }
        }
        return news;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addNews(NewsForm form, LoginUser operator) {
        requireStaff(operator);
        News news = new News();
        applyForm(news, form, operator);
        news.setStatus(NewsStatus.DRAFT);
        news.setViews(0L);
        news.setCommentCount(0);
        news.setPublishedAt(null);
        LocalDateTime now = LocalDateTime.now();
        news.setCreatedAt(now);
        news.setUpdatedAt(now);
        news.setCreatedBy(operator.getId());
        news.setUpdatedBy(operator.getId());
        if (newsMapper.insert(news) != 1) {
            throw new BusinessException("新闻保存失败，请稍后重试");
        }
        recordAudit(news.getId(), AuditAction.CREATE, null, NewsStatus.DRAFT,
                operator.getId(), "创建新闻草稿", now);
        return news.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNews(Long id, NewsForm form, LoginUser operator) {
        requireStaff(operator);
        News existing = newsMapper.selectById(id);
        if (existing == null) {
            throw new NotFoundException("新闻不存在，无法修改");
        }
        if (!operator.isAdmin()) {
            if (!Objects.equals(existing.getCreatedBy(), operator.getId())) {
                throw new ForbiddenException("只能修改自己创建的新闻");
            }
            if (!existing.getStatus().isAuthorEditable()) {
                throw new BusinessException("当前状态为“" + existing.getStatusLabel()
                        + "”，编辑不能直接修改，请联系管理员驳回");
            }
        }
        applyForm(existing, form, operator);
        LocalDateTime now = LocalDateTime.now();
        existing.setUpdatedAt(now);
        existing.setUpdatedBy(operator.getId());
        if (newsMapper.update(existing) != 1) {
            throw new BusinessException("新闻修改失败，请稍后重试");
        }
        recordAudit(id, AuditAction.UPDATE, existing.getStatus(), existing.getStatus(),
                operator.getId(), "修改新闻标题、栏目或正文", now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitForReview(Long id, LoginUser operator) {
        requireStaff(operator);
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new NotFoundException("新闻不存在，无法提交审核");
        }
        if (!operator.isAdmin() && !Objects.equals(news.getCreatedBy(), operator.getId())) {
            throw new ForbiddenException("只能提交自己创建的新闻");
        }
        if (!news.getStatus().isAuthorEditable()) {
            throw new BusinessException("当前状态为“" + news.getStatusLabel() + "”，不能重复提交审核");
        }
        LocalDateTime now = LocalDateTime.now();
        if (newsMapper.submit(id, operator.getId(), now) != 1) {
            throw new BusinessException("新闻状态已变化，请刷新后重试");
        }
        recordAudit(id, AuditAction.SUBMIT, news.getStatus(), NewsStatus.PENDING,
                operator.getId(), "提交编辑部审核", now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, LoginUser reviewer, String remark) {
        requireAdmin(reviewer);
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new NotFoundException("新闻不存在，无法审核");
        }
        if (news.getStatus() != NewsStatus.PENDING) {
            throw new BusinessException("只有待审核的新闻可以审核通过，当前状态为“"
                    + news.getStatusLabel() + "”");
        }
        LocalDateTime now = LocalDateTime.now();
        if (newsMapper.approve(id, reviewer.getId(), now) != 1) {
            throw new BusinessException("新闻状态已变化，可能已被其他管理员处理");
        }
        recordAudit(id, AuditAction.APPROVE, NewsStatus.PENDING, NewsStatus.PUBLISHED,
                reviewer.getId(), defaultRemark(remark, "审核通过，准予发布"), now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, LoginUser reviewer, String remark) {
        requireAdmin(reviewer);
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new NotFoundException("新闻不存在，无法审核");
        }
        if (news.getStatus() != NewsStatus.PENDING) {
            throw new BusinessException("只有待审核的新闻可以驳回，当前状态为“"
                    + news.getStatusLabel() + "”");
        }
        if (remark == null || remark.isBlank()) {
            throw new BusinessException("驳回时必须填写修改意见");
        }
        LocalDateTime now = LocalDateTime.now();
        if (newsMapper.reject(id, reviewer.getId(), now) != 1) {
            throw new BusinessException("新闻状态已变化，可能已被其他管理员处理");
        }
        recordAudit(id, AuditAction.REJECT, NewsStatus.PENDING, NewsStatus.REJECTED,
                reviewer.getId(), truncate(remark.trim(), 500), now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ban(Long id, LoginUser admin, String reason) {
        requireAdmin(admin);
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new NotFoundException("新闻不存在，无法禁止");
        }
        if (news.getStatus() != NewsStatus.PUBLISHED) {
            throw new BusinessException("只有已发布的新闻可以禁止，当前状态为“"
                    + news.getStatusLabel() + "”");
        }
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("禁止发布时必须填写原因");
        }
        LocalDateTime now = LocalDateTime.now();
        if (newsMapper.ban(id, admin.getId(), truncate(reason.trim(), 500), now) != 1) {
            throw new BusinessException("新闻状态已变化，可能已被其他管理员处理");
        }
        recordAudit(id, AuditAction.BAN, NewsStatus.PUBLISHED, NewsStatus.BANNED,
                admin.getId(), truncate(reason.trim(), 500), now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unban(Long id, LoginUser admin) {
        requireAdmin(admin);
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new NotFoundException("新闻不存在，无法解除禁止");
        }
        if (news.getStatus() != NewsStatus.BANNED) {
            throw new BusinessException("当前新闻未被禁止");
        }
        LocalDateTime now = LocalDateTime.now();
        if (newsMapper.unban(id, admin.getId(), now) != 1) {
            throw new BusinessException("新闻状态已变化，请刷新后重试");
        }
        recordAudit(id, AuditAction.UNBAN, NewsStatus.BANNED, NewsStatus.PUBLISHED,
                admin.getId(), "解除禁止，恢复发布", now);
    }

    @Override
    public long countAll() {
        return newsMapper.countAll();
    }

    @Override
    public long countByStatus(NewsStatus status) {
        return newsMapper.countByStatus(status);
    }

    @Override
    public List<com.news.system.entity.NewsAuditLog> listRecentAudits(int limit) {
        return newsAuditMapper.findRecent(Math.max(1, Math.min(limit, 100)));
    }

    @Override
    public List<com.news.system.entity.NewsAuditLog> listAudits(Long newsId) {
        return newsAuditMapper.findByNewsId(newsId);
    }

    private void applyForm(News news, NewsForm form, LoginUser operator) {
        if (form == null) {
            throw new BusinessException("新闻内容不能为空");
        }
        String title = trim(form.getTitle());
        String category = trim(form.getCategory());
        String content = form.getContent() == null ? "" : form.getContent().trim();
        if (title.length() < 4 || title.length() > 200) {
            throw new BusinessException("新闻标题长度需在 4 到 200 个字符之间");
        }
        if (content.isEmpty()) {
            throw new BusinessException("新闻正文不能为空");
        }
        if (categoryMapper.findByName(category) == null) {
            throw new BusinessException("所选栏目不存在，请刷新页面后重试");
        }
        news.setTitle(title);
        news.setCategory(category);
        String author = trim(form.getAuthor());
        news.setAuthor(author.isEmpty() ? operator.getDisplayName() : author);
        String summary = trim(form.getSummary());
        news.setSummary(summary.isEmpty() ? buildSummary(content) : summary);
        news.setContent(content);
        news.setTop(Boolean.TRUE.equals(form.getTop()));
    }

    private String buildSummary(String content) {
        String plain = content.replaceAll("\\s+", " ").trim();
        if (plain.length() <= SUMMARY_LENGTH) {
            return plain;
        }
        return plain.substring(0, SUMMARY_LENGTH) + "…";
    }

    private void recordAudit(Long newsId, AuditAction action, NewsStatus from, NewsStatus to,
                             Long operatorId, String remark, LocalDateTime time) {
        NewsAuditLog log = new NewsAuditLog();
        log.setNewsId(newsId);
        log.setAction(action);
        log.setFromStatus(from);
        log.setToStatus(to);
        log.setOperatorId(operatorId);
        log.setRemark(remark);
        log.setCreatedAt(time);
        newsAuditMapper.insert(log);
    }

    private void requireStaff(LoginUser user) {
        if (user == null || !user.isStaff()) {
            throw new ForbiddenException("该操作仅限管理员或编辑执行");
        }
    }

    private void requireAdmin(LoginUser user) {
        if (user == null || !user.isAdmin()) {
            throw new ForbiddenException("该操作仅限管理员执行");
        }
    }

    private String normalizeCategory(String category) {
        return category == null || category.isBlank() ? null : category.trim();
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        String normalized = keyword.trim();
        return normalized.isEmpty() ? null : truncate(normalized, 100);
    }

    private int normalizeSize(int size, int defaultValue) {
        return size <= 0 || size > MAX_PAGE_SIZE ? defaultValue : size;
    }

    private int normalizePage(int page, long total, int size) {
        int totalPages = (int) Math.ceil(total / (double) size);
        int normalized = Math.max(1, page);
        if (totalPages > 0) {
            normalized = Math.min(normalized, totalPages);
        }
        return normalized;
    }

    private String defaultRemark(String remark, String fallback) {
        return remark == null || remark.isBlank() ? fallback : truncate(remark.trim(), 500);
    }

    private String truncate(String value, int maxLength) {
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
