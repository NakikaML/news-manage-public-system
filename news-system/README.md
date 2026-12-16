# 新闻管理与发布系统（Spring Boot 版）

课程项目“新闻管理与发布系统”的第一阶段：搭建 Spring Boot 3/4 框架，完成**新闻增加、新闻修改**等基础内容。

## 技术栈

| 层次 | 技术 |
|---|---|
| 后端框架 | Spring Boot 4.0.8（Java 17+） |
| Web | Spring MVC（服务端渲染） |
| 模板引擎 | Thymeleaf 3 |
| 持久层 | MyBatis 4（注解 SQL） |
| 数据库 | 默认 H2 内存数据库；可切换 MySQL 8 |
| 参数校验 | Jakarta Bean Validation（spring-boot-starter-validation） |
| 构建 | Maven |

## 功能（本阶段）

- 首页：热点新闻 + 新闻分栏（时政/校园/科技/体育/文化/其他）
- 新闻列表：支持按栏目筛选
- **新增新闻**：标题、栏目、作者、摘要、正文、状态、是否置顶，带表单校验
- **修改新闻**：编辑已有新闻并保存，更新“更新时间”
- 新闻详情页：展示新闻内容、状态徽标
- 新闻状态更新：草稿 / 待审核 / 已发布 / 已禁止
- 全局异常页：新闻不存在等错误友好提示

## 目录结构

```
news-system/
├── pom.xml
├── src/main/java/com/news/system
│   ├── NewsSystemApplication.java      启动类
│   ├── entity/News.java                新闻实体（含校验注解）
│   ├── mapper/NewsMapper.java          MyBatis 注解 SQL
│   ├── service/NewsService.java        业务接口
│   ├── service/impl/NewsServiceImpl.java
│   ├── controller/NewsController.java  页面与新增/修改接口
│   └── config/GlobalExceptionHandler.java
├── src/main/resources
│   ├── application.yml                 默认 H2 + mysql profile
│   ├── schema.sql / data.sql           H2 建表与演示数据
│   ├── mysql/schema-mysql.sql          MySQL 建表脚本
│   ├── templates/                      Thymeleaf 页面
│   └── static/css/style.css            页面样式
└── README.md
```

## 运行

需要 JDK 17 及以上、Maven 3.9+。

```bash
cd news-system
# 默认 H2 内存数据库，直接运行
mvn spring-boot:run
# 或者打包后运行
mvn -DskipTests package
java -jar target/news-system-1.0.0.jar
```

浏览器访问 <http://localhost:8080>。

> 若本机 Maven 镜像不可用，可指定中央仓库配置：
> `mvn -s ../settings-central.xml spring-boot:run`（示例文件见工作区 `_build/settings-central.xml`）

### 切换到 MySQL

1. 先执行 `src/main/resources/mysql/schema-mysql.sql` 建库建表（库名 `news_db`）；
2. 修改 `application.yml` 中 `mysql` profile 的数据库账号密码；
3. 启动时激活 profile：

```bash
java -jar target/news-system-1.0.0.jar --spring.profiles.active=mysql
```

## 主要访问地址

| 地址 | 说明 |
|---|---|
| `/` | 首页（热点新闻 + 新闻分栏） |
| `/news/list` | 新闻列表（可加 `?category=校园`） |
| `/news/add` | 新增新闻页面（POST 保存） |
| `/news/edit/{id}` | 修改新闻页面（POST 保存） |
| `/news/{id}` | 新闻详情 |
| `/h2-console` | H2 控制台（默认开启，JDBC URL：`jdbc:h2:mem:newsdb`，用户 `sa`，密码为空） |

## 后续可扩展

新闻审核与发布流程、新闻禁止、新闻评论与取消、新闻搜索（关键词/栏目/时间）、登录与权限控制、第三方扫码登录、AJAX 异步交互、消息推送。
