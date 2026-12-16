package com.news.system;

import com.news.system.common.BusinessException;
import com.news.system.dto.SearchCriteria;
import com.news.system.dto.SearchItem;
import com.news.system.dto.SearchResult;
import com.news.system.entity.HotKeyword;
import com.news.system.service.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 新闻搜索的多条件、排序、分页、高亮与热搜词测试。
 * @author lzlzlxlxl
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SearchServiceIntegrationTest {

    @Autowired
    private SearchService searchService;

    @Test
    void shouldSearchByKeywordAndHighlightTitle() {
        SearchResult result = searchService.search(criteria("人工智能", null), null);

        assertThat(result.getPage().getTotal()).isGreaterThanOrEqualTo(2);
        assertThat(result.getTerms()).containsExactly("人工智能");
        assertThat(result.getPage().getContent())
                .anySatisfy(item -> assertThat(item.getTitleHtml()).contains("<mark>人工智能</mark>"));
    }

    @Test
    void shouldUseAndSemanticsForMultipleTerms() {
        SearchResult result = searchService.search(criteria("人工智能 课程", null), null);

        assertThat(result.getTerms()).containsExactly("人工智能", "课程");
        assertThat(result.getPage().getTotal()).isEqualTo(1);
        assertThat(result.getPage().getContent().get(0).getTitleHtml())
                .contains("人工智能").contains("课程");
    }

    @Test
    void shouldFilterByCategoryDateAndExcludeUnpublishedNews() {
        SearchResult techOnly = searchService.search(criteria("人工智能", "科技"), null);
        assertThat(techOnly.getPage().getTotal()).isGreaterThanOrEqualTo(1);
        assertThat(techOnly.getPage().getContent()).allMatch(item -> "科技".equals(item.getCategory()));

        SearchResult pendingOnly = searchService.search(criteria("实验室开放日", null), null);
        assertThat(pendingOnly.getPage().getTotal()).isZero();

        SearchCriteria future = criteria("人工智能", null);
        future.setStartDate(LocalDate.now().plusYears(1));
        assertThat(searchService.search(future, null).getPage().getTotal()).isZero();
    }

    @Test
    void shouldRejectReversedDateRange() {
        SearchCriteria criteria = criteria("人工智能", null);
        criteria.setStartDate(LocalDate.now());
        criteria.setEndDate(LocalDate.now().minusDays(1));

        assertThatThrownBy(() -> searchService.search(criteria, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("开始日期不能晚于结束日期");
    }

    @Test
    void shouldSortByLatestAndPageThroughAllPublishedNews() {
        SearchCriteria latest = criteria("人工智能", null);
        latest.setSort("LATEST");
        List<SearchItem> items = searchService.search(latest, null).getPage().getContent();
        assertThat(items).isNotEmpty();
        for (int i = 1; i < items.size(); i++) {
            assertThat(items.get(i).getPublishedAt())
                    .isBeforeOrEqualTo(items.get(i - 1).getPublishedAt());
        }

        SearchCriteria noKeyword = new SearchCriteria();
        noKeyword.setPage(99);
        SearchResult all = searchService.search(noKeyword, null);
        assertThat(all.getPage().getTotal()).isEqualTo(10);
        assertThat(all.getPage().getTotalPages()).isEqualTo(2);
        assertThat(all.getPage().getPage()).isEqualTo(2);
        assertThat(all.getPage().getContent()).hasSize(2);
    }

    @Test
    void shouldExposeHotKeywords() {
        List<HotKeyword> hotKeywords = searchService.hotKeywords();

        assertThat(hotKeywords).isNotEmpty();
        assertThat(hotKeywords.get(0).getKeyword()).isEqualTo("人工智能");
        assertThat(hotKeywords.get(0).getCount()).isGreaterThanOrEqualTo(9);
    }

    private SearchCriteria criteria(String keyword, String category) {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setKeyword(keyword);
        criteria.setCategory(category);
        return criteria;
    }
}
