package com.news.system;

import com.news.system.common.HtmlHighlighter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author lzlzlxlxl
 */
class HtmlHighlighterTest {

    @Test
    void shouldHighlightAllTermsAndEscapeHtml() {
        String html = HtmlHighlighter.highlight(
                "<script>alert('x')</script> 人工智能课程", List.of("人工智能", "课程"));

        assertThat(html).doesNotContain("<script>")
                .contains("&lt;script&gt;")
                .contains("<mark>人工智能</mark>")
                .contains("<mark>课程</mark>");
    }

    @Test
    void shouldExcerptAroundFirstMatch() {
        String text = "开头".repeat(80) + "人工智能" + "结尾".repeat(80);
        String html = HtmlHighlighter.excerpt(text, List.of("人工智能"), 80);

        assertThat(html).contains("<mark>人工智能</mark>");
        assertThat(html.length()).isLessThan(text.length());
    }

    @Test
    void shouldTreatRegexCharactersAsPlainText() {
        String html = HtmlHighlighter.highlight("搜索 C++ 与 (Java)", List.of("C++", "(Java)"));

        assertThat(html).contains("<mark>C++</mark>");
        assertThat(html).contains("<mark>(Java)</mark>");
    }
}
