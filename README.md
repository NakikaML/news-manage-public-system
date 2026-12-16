# 新闻管理与发布系统（news-manage-public-system）

课程项目“新闻管理与发布系统”，采用 **Spring Boot + MyBatis + Thymeleaf** 构建的 JavaWeb 新闻管理与发布系统。

## 技术栈

| 层次 | 技术 |
|---|---|
| 后端框架 | Spring Boot 4.0.8（Java 17+） |
| Web | Spring MVC（服务端渲染） |
| 模板引擎 | Thymeleaf 3 |
| 持久层 | MyBatis 4（注解 SQL） |
| 数据库 | 默认 H2 内存数据库；可切换 MySQL 8 |
| 安全 | Spring Security（账号密码登录 + OAuth2 第三方登录、BCrypt 加密） |
| 参数校验 | Jakarta Bean Validation |
| 构建 | Maven |

## 项目结构

```
news-manage-public-system/
├── README.md                      本文件
├── .gitignore
└── news-system/                   Spring Boot 项目
    ├── pom.xml
    ├── settings-central.xml       Maven 中央仓库配置（可选）
    └── src/main
        ├── java/com/news/system
        │   ├── NewsSystemApplication.java
        │   ├── entity/            News.java、User.java、SocialAccount.java
        │   ├── mapper/            NewsMapper.java、UserMapper.java、SocialAccountMapper.java
        │   ├── service/           NewsService.java、UserService.java、SocialAccountService.java（含 impl）
        │   ├── controller/        NewsController.java、AuthController.java、OAuth2BindingController.java、DemoOAuth2Controller.java
        │   └── config/            SecurityConfig.java、OAuth2Config.java、OAuth2SuccessHandler.java、OAuth2FailureHandler.java、GlobalExceptionHandler.java
        └── resources
            ├── application.yml    默认 H2 + mysql profile
            ├── schema.sql / data.sql
            ├── mysql/schema-mysql.sql
            ├── templates/         home、news/*、login、register、account、error、fragments
            └── static/css/style.css
```

## 已实现功能

- **新闻增加**：`/news/add`，标题、栏目、作者、摘要、正文、状态、置顶，带表单校验
- **新闻修改**：`/news/edit/{id}`，编辑保存并更新“更新时间”
- **新闻展示**：首页热点新闻 + 新闻分栏（时政/校园/科技/体育/文化/其他）、新闻列表（按栏目筛选）、新闻详情
- **新闻状态**：草稿 / 待审核 / 已发布 / 已禁止（由审核流程控制）
- **新闻禁止**：管理员可在已发布新闻详情页点击“禁止新闻”，被禁止新闻不在首页/列表/普通访客详情页显示；管理员可在 `/news/banned` 查看并“取消禁止”恢复发布，操作写入审核记录
- **账号登录**：`/login`，账号 + 密码登录（Spring Security），密码使用 BCrypt 加密
- **账号注册**：`/register`，注册后为普通用户
- **第三方登录**：基于 Spring Security OAuth2 Client，内置演示 Provider（`/oauth2/authorization/demo`）模拟第三方授权；未绑定过系统用户的第三方账号首次登录会自动创建系统用户并绑定
- **第三方账号绑定**：账号密码登录后在“账号中心”`/account` 可绑定/解绑第三方账号，支持绑定冲突提示
- **权限控制**：游客可浏览首页、新闻列表和详情；编辑和管理员可采编及送审，管理员可审核发布或退回；退出后访问受保护页面自动跳转登录

## 演示账号

| 用户名 | 密码 | 角色 |
|---|---|---|
| admin | admin123 | 管理员 |
| editor | editor123 | 编辑 |
| user | user123 | 普通用户 |

> 首次启动时由 `src/main/resources/data.sql` 初始化，密码为 BCrypt 哈希。

## 运行方式

需要 JDK 17 及以上、Maven 3.9+。

```bash
cd news-system

# 方式一：直接运行
mvn spring-boot:run

# 方式二：打包后运行
mvn -DskipTests package
java -jar target/news-system-1.0.0.jar
```

浏览器访问 <http://localhost:8080>。

> 如果本机 Maven 镜像不可用，可指定中央仓库配置：
> `mvn -s settings-central.xml spring-boot:run`

### 切换到 MySQL

1. 执行 `news-system/src/main/resources/mysql/schema-mysql.sql` 建库建表（库名 `news_db`）；
2. 修改 `news-system/src/main/resources/application.yml` 中 `mysql` profile 的账号密码；
3. 启动时激活 profile：

```bash
java -jar target/news-system-1.0.0.jar --spring.profiles.active=mysql
```

## 主要访问地址

| 地址 | 说明 |
|---|---|
| `/` | 首页（热点新闻 + 新闻分栏） |
| `/news/list` | 新闻列表（可加 `?category=校园`） |
| `/news/{id}` | 新闻详情 |
| `/news/banned` | 已禁止新闻列表（管理员/编辑） |
| `/news/ban/{id}` | 禁止新闻（POST，仅管理员） |
| `/news/unban/{id}` | 取消禁止恢复发布（POST，仅管理员） |
| `/news/add` | 新增新闻（需登录） |
| `/news/edit/{id}` | 修改新闻（需登录） |
| `/login` | 登录页面（含第三方登录入口） |
| `/register` | 注册页面 |
| `/logout` | 退出登录（POST） |
| `/account` | 账号中心（第三方账号绑定/解绑） |
| `/oauth2/authorization/demo` | 第三方登录授权入口（演示 Provider） |
| `/oauth2/bind/demo` | 已登录用户绑定第三方账号入口（演示 Provider） |
| `/h2-console` | H2 控制台（JDBC URL：`jdbc:h2:mem:newsdb`，用户 `sa`，密码为空） |

## 第三方登录说明

- 当前内置一个演示用 OAuth2 Provider（`DemoOAuth2Controller` + `OAuth2Config`），模拟授权、发放令牌、获取用户信息，用于在没有真实 AppId/AppSecret 时验证登录与绑定流程。
- 接入真实微信 / QQ / 支付宝登录时：在 `application.yml` 的 `spring.security.oauth2.client.registration` 中配置真实平台的 client-id/secret/授权地址/令牌地址/用户信息地址，并在 `OAuth2Config` 中移除演示 Provider、`DemoOAuth2Controller` 可删除或禁用。
- `sys_user` 与 `social_account` 表结构见 `schema.sql` / `mysql/schema-mysql.sql`。

## 新闻审核与发布

1. 编辑或管理员进入“新增新闻”，保存草稿或直接选择待审核。草稿可在“稿件审核”中重新打开送审。
2. 管理员在 /news/review 打开待审核正文，选择“通过并发布”，或填写理由后“退回修改”。详情页保留审核人、时间、结果和意见。
3. 退回后编辑可修改再送审。待审和已禁止稿件不可覆盖。沿用单稿件设计，修改已发布新闻并保存会暂时撤下原文，需重新审核。
4. 游客和普通用户仅能浏览已发布内容。编辑和管理员共用内部稿件列表。
5. 使用已有 MySQL 数据库时，若 news 尚无 revision 列，先执行一次 `ALTER TABLE news ADD COLUMN revision BIGINT NOT NULL DEFAULT 0;`。新库直接使用 schema-mysql.sql。审核记录表由启动脚本创建。演示账号仅供本地开发使用。
6. 在 news-system 下运行 `mvn test`。状态变更通过版本号和原状态匹配防止重复操作，日志写入失败时整个审核事务回滚。

## 后续规划

- 新闻禁止、评论与取消、新闻搜索
- AJAX 异步交互、消息推送（短信/微信）
- 接入真实微信、QQ、支付宝 OAuth2 平台
