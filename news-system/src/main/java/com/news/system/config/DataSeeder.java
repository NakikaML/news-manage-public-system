package com.news.system.config;

/**
 * 演示数据初始化器（兼容保留）。
 * <p>
 * 演示数据（用户、栏目、新闻、评论、审计日志、搜索日志）已从 Java 硬编码迁移到数据库初始化脚本
 * {@code src/main/resources/data.sql}，由 Spring 的 {@code spring.sql.init.data-locations} 在启动时执行，
 * 因此这里不再重复插入数据。
 * @author lzlzlxlxl
 */
public final class DataSeeder {

    private DataSeeder() {
    }
}