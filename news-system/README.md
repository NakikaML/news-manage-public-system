# 潮闻 · 新闻管理与发布系统（Spring Boot + MVC + MySQL）

本项目以课程提供的 `news-manage-public-system-main.zip` 为初始框架，在其 Spring Security 账号登录、新闻增加与修改功能的基础上，完成了新闻审核发布、新闻禁止、新闻评论、新闻搜索、前台展示、新闻分栏与声明式事务管理。系统采用 B/S 架构，适合作为 Java Web / Spring Boot 课程设计或综合实践项目。


## 一、技术栈与指标对应

| 指标 | 实现方式 |
|---|---|
| （a）MVC 模式开发 | `controller` 控制器、`service` 业务层、`mapper` 数据访问层、`entity/dto` 模型、Thymeleaf 视图；Spring MVC 负责请求分发与参数绑定 |
| （b）MySQL 数据库 | MySQL 8 + InnoDB + utf8mb4；共 7 张表（news、sys_user、category、news_comment、news_audit、search_log、social_account）；建表脚本与演示数据脚本统一放在 `src/main/resources` 下 |
| （c）Spring Boot 框架 | Spring Boot 4.0.8、Java 17、Maven；使用 Spring MVC、Spring Security、Spring 事务、MyBatis |
| （d）事务管理 | `@Transactional` 声明式事务；审核、禁止、评论计数、栏目改名等操作保证原子性；含回滚测试 |

其他组件：Thymeleaf 3、MyBatis 4（MyBatis-Spring-Boot-Starter 4.0.1）、Spring Security 7（BCrypt 密码、CSRF、角色访问控制、OAuth2 Client 第三方登录）、Jakarta Bean Validation、H2（本地无 MySQL 时备用）。

## 二、功能清单

1. **新闻增加与修改**：编辑在采编工作台创建、修改草稿；新闻标题、栏目、作者、摘要、正文、置顶均可维护。
2. **新闻审核与发布**：编辑提交审核，管理员在审核队列中通过或驳回；审核通过后自动写入发布时间并进入前台。
3. **新闻禁止**：管理员可以对已发布新闻填写原因并禁止，禁止后前台不再展示；支持解除禁止并恢复发布。
4. **新闻评论**：登录读者在已发布新闻下发表评论、取消自己的评论；管理员可取消任意评论。评论数与评论记录在同一事务内更新，评论采用逻辑删除。
5. **新闻搜索**：关键词、栏目、起止日期组合检索；支持相关度/最新/最早排序、分页、标题和摘要高亮、多词项 AND 检索与热门搜索词。
6. **新闻页面展示**：新闻首页、栏目列表、新闻详情、搜索结果、登录注册、错误页；未发布稿件仅编辑本人和管理员可预览。
7. **新闻分栏**：栏目字典表 + 前台分栏展示 + 后台新增、重命名、删除栏目；栏目重命名与历史新闻同步。
8. **附加能力**：Spring Security 登录、BCrypt 密码、角色权限、CSRF 防护、新闻审计日志、搜索日志、评论记录管理。

## 三、角色与演示账号

| 角色 | 用户名 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 审核发布、禁止/解禁、管理全部新闻、评论与栏目 |
| 编辑 | `editor` | `editor123` | 写稿、修改草稿、提交审核、查看自己的稿件 |
| 读者 | `user` | `user123` | 浏览、搜索、发表与取消自己的评论 |
| 读者 | `campus` | `user123` | 演示评论用户 |

> 演示账号仅用于课程验收。实际部署请修改密码和数据库账号。

## 四、用 IntelliJ IDEA 运行

1. 安装 **JDK 17**（默认使用 H2 内存数据库，无需安装 MySQL；如需 MySQL 8 请另行安装并启动服务）。
2. 用 IDEA 打开 `news-system` 文件夹（或其中的 `pom.xml`），等待 Maven 导入依赖。
3. 在 IDEA 的 `Run/Debug Configurations` 中新建 Spring Boot 配置：
   - Main class：`com.news.system.NewsSystemApplication`
   - Use classpath of module：`news-system`
   - Active profiles：留空即可（默认使用 H2 内存数据库）；需要使用 MySQL 时填写 `mysql`。
4. 启动后访问 <http://localhost:8080>。首次启动会自动执行建表脚本与演示数据脚本 `data.sql`（用户、栏目、新闻、评论、审计日志等）。
5. 如需使用 MySQL 8：配置 `DB_URL`（默认 `jdbc:mysql://localhost:3306/news_db`）、`DB_USERNAME`（默认 `root`）、`DB_PASSWORD`（默认 `123456`），并将 Active profiles 设为 `mysql`（或命令行加 `--spring.profiles.active=mysql`）。

### 命令行运行

```bash
cd news-system
# 在 IDEA 中运行也可以直接使用工程自带的 Java 17
mvn clean test
mvn clean package -DskipTests
java -jar target/news-system.jar
```

如果本机 Maven 镜像不可用，可指定中央仓库配置：

```bash
mvn -s settings-central.xml clean package
```

### 只启动 H2 演示环境

```bash
java -jar target/news-system.jar --spring.profiles.active=h2
```

## 五、MySQL 配置

使用 `mysql` profile 时连接 MySQL 8，启动时自动执行 `src/main/resources/mysql/schema-mysql.sql` 建表；数据库不存在时会尝试自动创建 `news_db`（需要账号具备权限）。也可以手动执行建表脚本与演示数据脚本：

```text
src/main/resources/mysql/schema-mysql.sql   # MySQL 建表脚本
src/main/resources/data.sql                 # 演示数据脚本
```

如果此前已经运行过初始框架并存在旧版 `news_db`，旧 `news` 表可能缺少 `views`、`comment_count`、`published_at` 等字段。请先备份数据，再选择删除旧库后重建，或手动迁移旧库；不要直接让新版本连接缺少字段的旧表。

建议的数据库配置：

```sql
CREATE DATABASE IF NOT EXISTS news_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;
```

MySQL 核心表：

| 表名 | 说明 |
|---|---|
| `sys_user` | 用户、BCrypt 密码、角色、启用状态 |
| `news` | 新闻正文、状态、栏目、置顶、阅读数、评论数、发布时间、禁止原因 |
| `category` | 新闻分栏字典 |
| `news_comment` | 新闻评论（逻辑删除） |
| `news_audit` | 新闻审核/修改/禁止审计日志 |
| `search_log` | 搜索关键词日志，用于统计热门搜索 |

初始数据使用 `src/main/resources/data.sql` 写入，包含 4 个账号、6 个栏目、15 篇演示新闻、6 条评论和搜索日志。演示新闻均为课程演示用虚构内容。

## 六、主要访问地址

| 地址 | 说明 | 权限 |
|---|---|---|
| `/`、`/home` | 新闻首页（头条、最新、分栏、热门搜索） | 公开 |
| `/news/list` | 按栏目浏览新闻 | 公开 |
| `/news/{id}` | 新闻详情、评论列表、评论发表入口 | 公开（未发布稿件按角色预览） |
| `/search` | 新闻搜索 | 公开 |
| `/login`、`/register` | 登录、注册 | 公开 |
| `/editor/news` | 采编工作台：我的稿件 | 管理员、编辑 |
| `/editor/news/new` | 新增新闻 | 管理员、编辑 |
| `/editor/news/{id}/edit` | 修改新闻 | 管理员、编辑（编辑仅限本人可编辑状态） |
| `/admin` | 管理员工作台 | 管理员 |
| `/admin/audit` | 待审核队列 | 管理员 |
| `/admin/news` | 全部新闻、禁止/解禁 | 管理员 |
| `/admin/comments` | 评论管理 | 管理员 |
| `/admin/categories` | 新闻分栏管理 | 管理员 |

## 七、事务管理说明

本项目使用 Spring 的 `@Transactional` 声明式事务，事务边界位于业务 Service 层。典型场景：

1. **审核发布**：`NewsServiceImpl.approve` 中，`UPDATE news ... WHERE status='PENDING'` 与写入 `news_audit` 日志在同一事务内完成；审计日志写入失败时，新闻状态回滚为待审核。
2. **新闻禁止/解除禁止**：状态条件更新与审计日志写入在同一事务内完成，避免“新闻已禁止但日志缺失”。
3. **评论发表**：`CommentServiceImpl.addComment` 先执行评论数 `+1` 的条件更新，再插入评论；任意一步失败都会整体回滚。
4. **评论取消**：评论逻辑删除与评论数 `-1` 在同一事务内完成；取消他人评论会被服务层拒绝。
5. **栏目重命名**：`CategoryServiceImpl.rename` 同时更新栏目表与所有历史新闻的栏目字段，保证栏目名称一致。
6. **搜索日志**：`SearchLogService.record` 使用 `REQUIRES_NEW` 独立事务写入，日志写入失败不影响搜索主流程。

`TransactionRollbackTest` 通过让审计日志或评论插入的 Mapper 故意抛出异常，验证了上述“一步失败、整体回滚”的行为。

## 八、目录结构

```text
news-system/
├── pom.xml
├── settings-central.xml                   # Maven 中央仓库配置（可选）
├── src/main/java/com/news/system
│   ├── NewsSystemApplication.java
│   ├── common/                            # 角色、状态、异常、分页、高亮等通用类
│   ├── config/                            # Spring Security、MVC、OAuth2、异常处理
│   ├── controller/                        # 首页、新闻、搜索、评论、登录注册、编辑、管理员控制器
│   ├── dto/                               # 表单与搜索 DTO
│   ├── entity/                            # User、News、Category、Comment、Audit、SearchLog、SocialAccount
│   ├── mapper/                            # MyBatis Mapper 接口
│   └── service/impl/                      # 业务实现与事务边界
├── src/main/resources
│   ├── application.yml                    # 默认 H2 配置 + mysql profile
│   ├── schema.sql                         # H2 建表脚本
│   ├── data.sql                           # 演示数据初始化脚本（用户/栏目/新闻/评论/审计/搜索日志）
│   ├── mysql/schema-mysql.sql             # MySQL 建表脚本（可独立执行）
│   ├── mapper/NewsMapper.xml              # 动态查询与条件更新 SQL
│   ├── templates/                         # Thymeleaf 页面
│   └── static/                            # CSS、JS、图标
├── src/test/java/com/news/system          # 集成、事务回滚、MVC 与工具测试
└── README.md
```

## 九、测试与验证

```bash
mvn test
```

当前自动化测试覆盖：

- 新闻创建、修改、提交、审核发布、禁止/解禁完整流程；
- 编辑与管理员权限、待审核稿件可见性、栏目重命名同步；
- 评论发布与计数、取消评论与计数、越权取消、未发布新闻禁止评论；
- 关键词搜索、多词项 AND、栏目/日期筛选、排序、分页、高亮、热搜词；
- Spring Security 登录跳转、角色访问控制、CSRF、评论提交；
- 审核动作与评论写入失败时的事务回滚；
- HTML 高亮转义与摘要截取。

当前自动化测试共 7 个测试类、27 个用例，运行结果为 `Tests run: 27, Failures: 0, Errors: 0, Skipped: 0`。

系统已在 **MySQL 8.0** 环境下启动并验证（可使用 `SHOW TABLES`、`SELECT` 查看 `sys_user`、`news`、`news_comment` 等表与演示数据）。

## 十、演示数据

演示数据由数据库初始化脚本 `src/main/resources/data.sql` 在应用启动时写入（通过 `spring.sql.init.data-locations` 配置），包含 4 个账号、6 个栏目、15 篇演示新闻、6 条评论、审核审计日志与搜索日志。演示新闻、评论均为课程演示用虚构内容；如需替换演示内容可直接编辑该 SQL 脚本。

## 十一、第三方登录说明

- 系统基于 Spring Security OAuth2 Client 提供第三方登录与账号绑定能力，当前内置演示用 OAuth2 Provider（`OAuth2Config` + `DemoOAuth2Controller`），模拟第三方平台的授权、令牌与用户信息接口。
- 登录页提供“第三方账号登录（演示）”入口（`/oauth2/authorization/demo`）；未绑定过系统用户的第三方账号首次登录会自动创建系统用户并绑定。
- 账号密码登录后在顶部“账号中心”（`/account`）可查看、绑定、解绑第三方账号（`/oauth2/bind/demo`）。
- 演示 Provider 仅用于本地课程演示；接入真实微信 / QQ / 支付宝时，在 `application.yml` 中配置 `spring.security.oauth2.client.registration.*` 的真实平台参数，并移除或禁用演示 Provider 与 `DemoOAuth2Controller`。
- 相关表：`social_account`（第三方账号绑定），已包含在 `schema.sql` 与 `mysql/schema-mysql.sql` 中。

## 十二、开发提示

- 应用默认使用 H2 内存数据库一键启动；需要持久化数据时使用 `mysql` profile 连接 MySQL 8。
- 演示数据由 `data.sql` 在启动时幂等写入（H2 的 `MERGE` 语句），也可通过 `spring.sql.init.mode=never` 关闭。
- 静态资源、页面样式与 JS 均放在项目内，不依赖外部 CDN。
- 若修改了代码，建议执行 `mvn clean test` 后再打包，避免旧的编译资源残留。
