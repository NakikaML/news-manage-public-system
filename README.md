# 新闻管理与发布系统（潮闻）

“新闻管理与发布系统”课程设计项目，采用 **Spring Boot + Spring MVC + MyBatis + Thymeleaf + MySQL** 构建的 B/S 架构新闻管理系统。

## 快速开始

1. 启动 MySQL 8，确认端口 3306 可用（没有 MySQL 时可直接使用 `h2` profile）。
2. 用 IntelliJ IDEA 打开 `news-system/pom.xml`，选择 JDK 17，等待 Maven 导入依赖。
3. 运行 `com.news.system.NewsSystemApplication`。
4. 浏览器访问 <http://localhost:8080>。

默认数据库配置为 `root/123456`、`localhost:3306/news_db`，可以通过环境变量 `DB_USERNAME`、`DB_PASSWORD`、`DB_URL` 或 `application.yml` 修改。没有 MySQL 时，在运行配置中设置 profile `h2`（或命令行加 `--spring.profiles.active=h2`）即可使用 H2 内存数据库演示环境。

详细运行说明、目录结构与访问地址见 [news-system/README.md](news-system/README.md)。

## 演示账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 编辑 | editor | editor123 |
| 读者 | user | user123 |

## 功能范围

- **新闻增加与修改**：采编工作台新建、修改新闻草稿，维护标题、栏目、作者、摘要、正文、置顶等。
- **新闻审核与发布**：编辑提交审核，管理员审核通过或退回修改；通过后进入前台展示。
- **新闻禁止**：管理员对已发布新闻填写原因并禁止，禁止后前台不再展示；支持解除禁止恢复发布。
- **新闻评论**：登录读者发表评论、取消自己的评论；管理员可取消任意评论。
- **新闻搜索**：关键词、栏目、日期组合检索，支持排序、分页、标题与摘要高亮、热门搜索词。
- **新闻页面展示**：首页头条/分栏/热门搜索、栏目列表、新闻详情、搜索结果、登录注册页面。
- **新闻分栏管理**：后台新增、重命名、删除栏目，栏目重命名与历史新闻同步。
- **账号登录与注册**：Spring Security 账号密码登录、读者注册、BCrypt 密码加密与角色权限控制（管理员 / 编辑 / 读者）。
- **第三方登录与账号绑定**：基于 Spring Security OAuth2 Client，内置演示 Provider 模拟第三方授权；支持第三方账号登录（首次登录自动创建并绑定系统用户）以及账号密码登录后在“账号中心”绑定/解绑第三方账号。

## 技术栈

Spring Boot 4.0.8、Java 17、Maven、Spring MVC、Thymeleaf 3、MyBatis 4、MySQL 8 / H2、Spring Security（BCrypt、CSRF、角色权限、OAuth2 Client）、Jakarta Bean Validation；审核、禁止、评论计数、栏目同步等使用 `@Transactional` 声明式事务管理。

## 关于第三方登录

当前内置一个演示用 OAuth2 Provider（`DemoOAuth2Controller` + `OAuth2Config`），模拟第三方平台的授权、令牌与用户信息接口，用于在没有真实 AppId/AppSecret 时验证第三方登录与账号绑定流程。登录页提供“第三方账号登录（演示）”入口，微信 / QQ 登录按钮为“待接入”占位；登录后可在顶部“账号中心”查看、绑定、解绑第三方账号。

接入真实微信 / QQ / 支付宝登录时：在 `application.yml` 的 `spring.security.oauth2.client.registration` 中配置真实平台的 client-id/secret/授权地址/令牌地址/用户信息地址，并移除或禁用演示 Provider 与 `DemoOAuth2Controller`。
