# 新闻管理与发布系统（潮闻）

本目录是“新闻管理与发布系统”课程设计交付物。

- 后端工程与运行说明：`news-system/README.md`
- 课程设计报告：`docs/新闻管理与发布系统课程设计报告.docx`
- 报告 PDF：`docs/新闻管理与发布系统课程设计报告.pdf`
- 运行截图：`docs/screenshots/`
- 图表：`docs/figures/`
- MySQL 验证记录：`docs/mysql-verification.txt`

## 快速开始

1. 启动 MySQL 8，确认端口 3306 可用。
2. 用 IntelliJ IDEA 打开 `news-system/pom.xml`，选择 JDK 17，等待 Maven 导入。
3. 运行 `com.news.system.NewsSystemApplication`。
4. 浏览器访问 <http://localhost:8080>。

默认数据库配置为 `root/123456`、`localhost:3306/news_db`，可以通过环境变量或 `application.yml` 修改。没有 MySQL 时，在运行配置中设置 profile `h2` 即可使用 H2 演示环境。

## 演示账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 编辑 | editor | editor123 |
| 读者 | user | user123 |

## 功能范围

新闻增加与修改、新闻审核与发布、新闻禁止、新闻评论、新闻搜索、新闻页面展示、新闻分栏；采用 Spring Boot 4 + Spring MVC + MyBatis + MySQL 8 + Spring Security，使用 `@Transactional` 管理审核、禁止、评论计数、栏目同步等事务，并包含 27 项自动化测试。
