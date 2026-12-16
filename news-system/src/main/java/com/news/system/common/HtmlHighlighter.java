package com.news.system.common;

import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 搜索结果摘要与高亮。先做 HTML 转义再进行高亮，避免把用户输入当作 HTML 渲染。
 * @author lzlzlxlxl
 */
public final class HtmlHighlighter {

    private HtmlHighlighter() {
    }

    public static String highlight(String text, List<String> terms) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        if (terms == null || terms.isEmpty()) {
            return HtmlUtils.htmlEscape(text);
        }
        Pattern pattern = buildPattern(terms);
        Matcher matcher = pattern.matcher(text);
        StringBuilder html = new StringBuilder(text.length() + 32);
        int last = 0;
        while (matcher.find()) {
            html.append(HtmlUtils.htmlEscape(text.substring(last, matcher.start())));
            html.append("<mark>").append(HtmlUtils.htmlEscape(matcher.group())).append("</mark>");
            last = matcher.end();
        }
        html.append(HtmlUtils.htmlEscape(text.substring(last)));
        return html.toString();
    }

    public static String excerpt(String text, List<String> terms, int maxLength) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String normalized = text.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= maxLength) {
            return highlight(normalized, terms);
        }
        int firstMatch = firstMatchIndex(normalized, terms);
        int start = 0;
        if (firstMatch > 30) {
            start = Math.max(0, firstMatch - 24);
        }
        int end = Math.min(normalized.length(), start + maxLength);
        String snippet = normalized.substring(start, end);
        String prefix = start > 0 ? "…" : "";
        String suffix = end < normalized.length() ? "…" : "";
        return HtmlUtils.htmlEscape(prefix) + highlight(snippet, terms) + HtmlUtils.htmlEscape(suffix);
    }

    private static int firstMatchIndex(String text, List<String> terms) {
        String lowerText = text.toLowerCase(Locale.ROOT);
        int best = Integer.MAX_VALUE;
        if (terms != null) {
            for (String term : terms) {
                if (term != null && !term.isBlank()) {
                    int index = lowerText.indexOf(term.toLowerCase(Locale.ROOT));
                    if (index >= 0 && index < best) {
                        best = index;
                    }
                }
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    private static Pattern buildPattern(List<String> terms) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String term : terms) {
            if (term != null && !term.isBlank()) {
                normalized.add(term);
            }
        }
        List<String> ordered = new ArrayList<>(normalized);
        ordered.sort(Comparator.comparingInt(String::length).reversed());
        String regex = ordered.stream().map(Pattern::quote).collect(Collectors.joining("|"));
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }
}
