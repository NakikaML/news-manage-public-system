-- 初始化演示数据（使用 MERGE 避免主键冲突，H2/MySQL 通用写法会略作区分，这里用 H2 语法）
MERGE INTO news (id, title, category, author, summary, content, status, top, created_at, updated_at) KEY(id) VALUES
(1, '新闻管理与发布系统正式上线', '校园', '校园新闻中心',
 '学校新闻管理与发布系统正式上线运行，实现新闻的统一管理与发布。',
 '学校新闻管理与发布系统正式上线运行，系统围绕新闻的增加、修改、审核、发布与展示等核心业务进行设计，为师生提供更加便捷的新闻信息服务。本系统采用 Spring Boot 框架与 B/S 架构，后台管理功能完善。',
 'PUBLISHED', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '2026年校园文化节开幕', '文化', '文化宣传处',
 '校园文化节在中心广场开幕，多项文化活动陆续开展。',
 '2026年校园文化节在中心广场开幕。本届文化节以“青春·创新·共享”为主题，后续将开展主题展览、文艺汇演、社团展示等多项活动。',
 'PUBLISHED', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '学校新增人工智能相关课程', '科技', '教务处',
 '学校将在本学期新增人工智能相关课程，供学生选修。',
 '为适应科技发展与学生培养需求，学校将在本学期新增人工智能相关课程，内容涵盖机器学习基础、自然语言处理等，供本科生与研究生选修。',
 'PUBLISHED', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 初始化演示账号（密码为 BCrypt 哈希）
-- admin / admin123（管理员），editor / editor123（编辑），user / user123（普通用户）
MERGE INTO sys_user (id, username, password, nickname, role, enabled) KEY(id) VALUES
(1, 'admin', '$2a$10$Eu6XexNDdUTy1glj8MTxo.16L97jqC5e06/KNiulcvTU5ne5wEgE.', '系统管理员', 'ADMIN', 1),
(2, 'editor', '$2a$10$Ah8SvjpYGb.kjwx.LlajzeI1ithfFKnTU7uKb9QusY6lZVJ4ArYJ6', '新闻编辑', 'EDITOR', 1),
(3, 'user', '$2a$10$eN7rmSy1jAxi1kUklCOjDuBbzYpmsnF2ZaUuMvTUrCU/yH7X5RI5m', '普通用户', 'USER', 1);
