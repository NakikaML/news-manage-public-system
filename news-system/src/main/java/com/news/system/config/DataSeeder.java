package com.news.system.config;

import com.news.system.common.AuditAction;
import com.news.system.common.NewsStatus;
import com.news.system.common.Role;
import com.news.system.entity.Category;
import com.news.system.entity.Comment;
import com.news.system.entity.News;
import com.news.system.entity.NewsAuditLog;
import com.news.system.entity.SearchLog;
import com.news.system.entity.User;
import com.news.system.mapper.CategoryMapper;
import com.news.system.mapper.CommentMapper;
import com.news.system.mapper.NewsAuditMapper;
import com.news.system.mapper.NewsMapper;
import com.news.system.mapper.SearchLogMapper;
import com.news.system.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 首次启动时写入演示数据。所有内容均为课程演示用虚构新闻，不代表真实报道。
 * 通过 app.seed.enabled=false 可关闭。
 * @author lzlzlxlxl
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final NewsMapper newsMapper;
    private final NewsAuditMapper newsAuditMapper;
    private final CommentMapper commentMapper;
    private final SearchLogMapper searchLogMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    private Long adminId;
    private Long editorId;

    public DataSeeder(UserMapper userMapper, CategoryMapper categoryMapper, NewsMapper newsMapper,
                      NewsAuditMapper newsAuditMapper, CommentMapper commentMapper,
                      SearchLogMapper searchLogMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.newsMapper = newsMapper;
        this.newsAuditMapper = newsAuditMapper;
        this.commentMapper = commentMapper;
        this.searchLogMapper = searchLogMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            log.info("演示数据初始化已关闭（app.seed.enabled=false）");
            return;
        }
        if (userMapper.countAll() > 0 || categoryMapper.countAll() > 0 || newsMapper.countAll() > 0) {
            log.info("数据库已有数据，跳过演示数据初始化");
            return;
        }

        LocalDateTime now = LocalDateTime.now().withNano(0);
        User admin = seedUser("admin", "admin123", "系统管理员", Role.ADMIN, now.minusDays(120));
        User editor = seedUser("editor", "editor123", "采编编辑", Role.EDITOR, now.minusDays(120));
        User reader = seedUser("user", "user123", "普通读者", Role.USER, now.minusDays(40));
        User reader2 = seedUser("campus", "user123", "校园观察员", Role.USER, now.minusDays(20));
        adminId = admin.getId();
        editorId = editor.getId();

        Map<String, Category> categories = new LinkedHashMap<>();
        categories.put("时政", seedCategory("时政", 1, now));
        categories.put("校园", seedCategory("校园", 2, now));
        categories.put("科技", seedCategory("科技", 3, now));
        categories.put("体育", seedCategory("体育", 4, now));
        categories.put("文化", seedCategory("文化", 5, now));
        categories.put("其他", seedCategory("其他", 6, now));

        News meeting = seedNews("学校召开2026年高质量发展工作推进会", "时政", "校办",
                "会议系统总结年度重点任务进展，围绕人才培养、学科建设和校园治理部署下一阶段工作。",
                "近日，学校2026年高质量发展工作推进会在行政楼报告厅召开。校领导、各职能部门负责人和学院代表参加会议，围绕年度重点任务完成情况进行了交流。\n\n"
                        + "会议指出，要坚持以人才培养为中心，把学科建设、科研创新和社会服务贯通起来，进一步提升办学质量和治理效能。各学院要结合自身实际，形成可量化、可检验的年度任务清单。\n\n"
                        + "会议强调，下一阶段要重点抓好课程质量提升、青年教师成长支持、校园公共服务优化等工作，建立定期调度和反馈机制，确保各项任务落地见效。",
                NewsStatus.PUBLISHED, true, 2860, 0,
                now.minusDays(9).minusHours(2), now.minusDays(8).minusHours(2),
                now.minusDays(8).minusHours(2), null, null);

        News aiCourse = seedNews("人工智能通识课程面向全体本科生开放选修", "科技", "教务处",
                "课程涵盖机器学习基础、自然语言处理与科技伦理，采用“课堂讲授 + 项目实践”的教学方式。",
                "从下学期开始，学校将面向全体本科生开设人工智能通识课程，内容涵盖机器学习基础、自然语言处理、生成式人工智能应用与科技伦理等模块。\n\n"
                        + "课程采用“课堂讲授 + 项目实践”的方式，不设置先修编程门槛。学生可以围绕校园生活中的真实问题组建小组，在教师指导下完成简单的数据分析与智能应用实践。\n\n"
                        + "教务处表示，课程将同步建设在线学习资源，并邀请企业工程师参与案例教学，帮助学生在理解技术原理的同时形成正确的技术伦理意识。",
                NewsStatus.PUBLISHED, true, 3120, 2,
                now.minusDays(7).minusHours(5), now.minusDays(6).minusHours(4),
                now.minusDays(6).minusHours(4), null, null);

        News cultureFestival = seedNews("校园文化节开幕：让传统与青春同台", "文化", "文化宣传部",
                "本届文化节以“传承、创新、共享”为主题，设置非遗体验、青春歌会、创意市集等多项活动。",
                "校园文化节近日在中心广场开幕。本届文化节以“传承、创新、共享”为主题，设置非遗体验、青春歌会、创意市集、戏剧展演等多个板块。\n\n"
                        + "开幕式上，学生社团带来民乐、舞蹈和朗诵等节目，非遗传承人现场展示剪纸、扎染等传统技艺。不少同学在体验区亲手完成了自己的第一件作品。\n\n"
                        + "文化节将持续两周，相关活动面向全校师生开放。主办方希望通过青年化的表达方式，让传统文化可看、可听、可参与。",
                NewsStatus.PUBLISHED, false, 1980, 3,
                now.minusDays(6).minusHours(2), now.minusDays(5).minusHours(2),
                now.minusDays(5).minusHours(2), null, null);

        News sportsMeet = seedNews("2026年校运会开幕 万名师生共赴青春赛场", "体育", "体育部",
                "开幕式上，各学院方阵创意入场，田径、球类和趣味项目将陆续展开。",
                "2026年校运会近日开幕。各学院方阵依次入场，用创意队形和队列表演展现专业特色与青春活力。\n\n"
                        + "本届校运会设置田径、球类、拔河和趣味协作等多个项目。除学生组外，还设置了教职工组比赛，鼓励师生共同参与体育锻炼。\n\n"
                        + "赛事期间，志愿者和医疗团队将在各赛场提供保障服务。组委会提醒参赛选手提前热身，量力而行，享受运动带来的快乐。",
                NewsStatus.PUBLISHED, false, 1500, 0,
                now.minusDays(5).minusHours(3), now.minusDays(4).minusHours(3),
                now.minusDays(4).minusHours(3), null, null);

        News library = seedNews("图书馆“深夜自习室”上线 夜间学习更有温度", "校园", "图书馆",
                "自习室延长开放至次日零点，并配备饮水、充电和应急药品等便民设施。",
                "为满足同学们期末复习和日常学习需求，图书馆“深夜自习室”近日正式上线，开放时间延长至次日零点。\n\n"
                        + "自习室设置安静自习区、小组讨论区和临时休息区，提供饮水、充电插座、应急药品等便民设施。图书馆还安排了值班老师，负责秩序维护和突发情况处理。\n\n"
                        + "读者可通过图书馆预约系统选择座位，并在离馆时完成签退。图书馆提醒，夜间开放期间请同学们注意作息，合理安排学习时间。",
                NewsStatus.PUBLISHED, false, 1260, 1,
                now.minusDays(4).minusHours(5), now.minusDays(3).minusHours(4),
                now.minusDays(3).minusHours(4), null, null);

        News icpc = seedNews("学生团队在国际大学生程序设计竞赛中获金奖", "科技", "计算机学院",
                "团队在区域赛中凭借稳定发挥摘得金奖，展现了学校在程序设计人才培养方面的积累。",
                "在近日结束的国际大学生程序设计竞赛区域赛中，我校学生团队获得金奖，并获得晋级下一阶段比赛的资格。\n\n"
                        + "团队由三名本科生组成，在五个小时的比赛中完成了多道算法题的建模与实现。备赛期间，队员们围绕图论、动态规划和数据结构等专题进行了系统训练。\n\n"
                        + "指导教师表示，竞赛训练不仅提升了学生的算法能力，也锻炼了团队协作和时间管理能力，学院将继续完善创新实践平台的建设。",
                NewsStatus.PUBLISHED, false, 2300, 0,
                now.minusDays(3).minusHours(6), now.minusDays(2).minusHours(5),
                now.minusDays(2).minusHours(5), null, null);

        News heritage = seedNews("“非遗进校园”系列活动本周末启幕", "文化", "文化宣传部",
                "剪纸、扎染、古琴等体验项目将陆续开放，学生可现场预约参与。",
                "“非遗进校园”系列活动将于本周末在大学生活动中心启幕。活动邀请多位非遗传承人走进校园，通过展示、讲座和体验课等形式介绍传统技艺。\n\n"
                        + "首期活动包括剪纸、扎染、古琴和传统糕点制作等项目，每场活动设置人数上限，学生可通过第二课堂平台预约报名。\n\n"
                        + "主办方表示，后续还将推出非遗主题摄影展和青年创作者沙龙，鼓励同学们用新的视角记录和传播传统文化。",
                NewsStatus.PUBLISHED, false, 960, 0,
                now.minusDays(2).minusHours(5), now.minusHours(28),
                now.minusHours(28), null, null);

        News traffic = seedNews("校园交通优化方案正式实施 新增三条慢行线路", "时政", "保卫处",
                "方案聚焦步行安全、非机动车停放和上下课高峰疏导，分阶段优化校园通行秩序。",
                "校园交通优化方案近日正式实施。方案在充分征求师生意见的基础上，对主要道路的步行空间、非机动车停放区和高峰时段通行路线进行了调整。\n\n"
                        + "本次优化新增三条校园慢行线路，连接教学楼、图书馆、食堂和学生公寓等主要区域，并设置了清晰的导向标识。上下课高峰时段，重点路口将安排志愿者进行引导。\n\n"
                        + "保卫处提醒，师生骑行非机动车时应控制车速，按规定区域停放，共同维护安全、有序的校园交通环境。",
                NewsStatus.PUBLISHED, false, 840, 0,
                now.minusDays(2).minusHours(2), now.minusHours(20),
                now.minusHours(20), null, null);

        News jobFair = seedNews("秋季双选会提供岗位八千余个 人工智能相关需求增长", "校园", "就业指导中心",
                "双选会吸引三百余家用人单位参会，设置政策咨询、简历诊断和面试指导等服务专区。",
                "学校秋季双选会近日举行，三百余家用人单位提供岗位八千余个，覆盖信息技术、智能制造、金融服务、文化传媒等多个行业。\n\n"
                        + "从岗位需求看，人工智能、数据分析、软件开发和智能制造相关职位增长明显。多家企业表示，更看重毕业生的学习能力、项目经验和团队协作意识。\n\n"
                        + "双选会现场设置政策咨询、简历诊断和面试指导等服务专区，就业指导教师为同学们提供一对一建议。学校还将持续开展专场招聘和线上双选活动。",
                NewsStatus.PUBLISHED, false, 1680, 0,
                now.minusDays(2).minusHours(1), now.minusDays(1).minusHours(3),
                now.minusDays(1).minusHours(3), null, null);

        News market = seedNews("校园文创市集开始招募摊主", "其他", "校团委",
                "市集面向学生社团和个人开放报名，鼓励围绕校园文化进行原创设计。",
                "校园文创市集将于本月下旬开市，现面向学生社团和个人招募摊主。市集设置原创设计、手作体验、旧物交换和互动游戏等区域。\n\n"
                        + "报名项目需为原创作品或经过授权的产品，市集不收取摊位费，但会对食品类、涉电类项目进行安全审核。主办方将为入选摊主提供基础展位和统一视觉物料。\n\n"
                        + "校团委表示，希望同学们在参与市集的过程中锻炼创意表达和运营能力，共同营造有活力的校园文化氛围。",
                NewsStatus.PUBLISHED, false, 430, 0,
                now.minusDays(1).minusHours(5), now.minusHours(12),
                now.minusHours(12), null, null);

        News lab = seedNews("实验室开放日：近距离触摸前沿科技", "科技", "实验室管理处",
                "开放日设置互动体验和科普讲解环节，帮助学生了解学校科研平台与创新成果。",
                "实验室开放日将于下周举行，多个重点实验室和工程训练中心将面向师生开放。活动设置互动体验、科普讲解和师生交流等环节。\n\n"
                        + "参观者可以了解智能制造、新材料、人工智能等领域的科研项目，并在安全指导下参与部分演示实验。部分实验室还将展示学生科创团队的作品。\n\n"
                        + "因场地容量有限，开放日采用预约制。实验室管理处提醒，参观期间须遵守安全规范，听从工作人员引导。",
                NewsStatus.PENDING, false, 0, 0,
                now.minusDays(2).minusHours(4), null,
                now.minusHours(18), null, null);

        News marathon = seedNews("校园马拉松报名启动 首次设置亲子跑", "体育", "体育部",
                "赛事设置迷你跑、健康跑和亲子跑三个项目，报名通道将持续开放两周。",
                "校园马拉松报名通道近日开启。赛事设置迷你跑、健康跑和亲子跑三个项目，其中亲子跑为今年首次设置。\n\n"
                        + "赛事路线经过图书馆、中心湖和体育馆等校园地标，沿线将设置补给站和医疗点。组委会建议参赛者根据自身情况选择项目，提前进行适应性训练。\n\n"
                        + "报名期间，组委会将组织志愿者开展路线指引和赛事服务培训。具体参赛物资领取安排将通过学校体育公众号发布。",
                NewsStatus.PENDING, false, 0, 0,
                now.minusDays(3).minusHours(3), null,
                now.minusHours(10), null, null);

        News readingWeek = seedNews("数字阅读推广周活动方案（征求意见稿）", "校园", "图书馆",
                "拟开展电子资源使用培训、阅读打卡和数据库检索挑战等活动，现面向师生征求意见。",
                "数字阅读推广周活动方案（征求意见稿）已形成，拟于下月开展电子资源使用培训、阅读打卡、数据库检索挑战等活动。\n\n"
                        + "方案计划联合各学院开展嵌入式信息素养课程，并在图书馆设置数字阅读体验区。现面向全校师生征求意见，欢迎通过校园门户提交建议。\n\n"
                        + "图书馆将根据反馈进一步优化活动安排，具体时间和报名方式另行通知。",
                NewsStatus.DRAFT, false, 0, 0,
                now.minusDays(1).minusHours(2), null,
                now.minusDays(1).minusHours(2), null, null);

        News clubFee = seedNews("关于个别社团违规收费问题的说明", "校园", "学生工作部",
                "近期有同学反映个别社团在活动招募中存在收费不规范的情况，现将有关情况说明如下。",
                "近期有同学反映个别社团在活动招募中存在收费不规范的情况。学生工作部已成立工作小组开展核查。\n\n"
                        + "经初步了解，相关社团在会员招募过程中未及时公示费用用途，部分活动收费标准的告知不够清晰。工作小组已要求相关社团暂停收费并进行整改。\n\n"
                        + "后续处理结果将另行通报。请各学生社团严格按照学校规定开展活动，主动接受师生监督。",
                NewsStatus.REJECTED, false, 0, 0,
                now.minusDays(6).minusHours(4), null,
                now.minusDays(1).minusHours(4),
                "缺少核查结论和具体整改依据，请补充采访记录及主管部门意见后重新提交。", null);

        News fakeRecruit = seedNews("某机构冒用学校名义发布虚假招聘信息", "其他", "保卫处",
                "保卫处提醒毕业生通过学校就业平台核实招聘信息，谨防以培训费、押金等名义实施的诈骗。",
                "保卫处近日接到学生反映，有机构以学校名义在社交平台发布虚假招聘信息，并要求应聘者缴纳培训费、押金等费用。\n\n"
                        + "学校就业平台发布的信息均经过审核，任何以学校名义开展的招聘活动均可在就业指导中心官网查询。请同学们通过官方渠道核实信息，切勿向陌生账户转账。\n\n"
                        + "如发现可疑招聘信息或遭遇诈骗，请及时向保卫处和公安机关反映。",
                NewsStatus.BANNED, false, 0, 0,
                now.minusDays(12).minusHours(2), now.minusDays(10).minusHours(2),
                now.minusDays(1).minusHours(1), null,
                "文中具体主体名称和事实细节尚未完成权威核实，暂予禁止发布，待补充调查报告后再行处理。");

        seedComment(aiCourse.getId(), reader.getId(), "希望课程能多一些上机实践，而不是只有理论讲授。", now.minusDays(5).minusHours(2));
        seedComment(aiCourse.getId(), reader2.getId(), "非计算机专业也能选，这个安排很友好。", now.minusDays(4).minusHours(6));
        seedComment(cultureFestival.getId(), reader.getId(), "期待今年的非遗展区，已经和室友约好周末一起去。", now.minusDays(4).minusHours(8));
        seedComment(cultureFestival.getId(), reader2.getId(), "去年没赶上，今年一定要去现场感受一下。", now.minusDays(3).minusHours(9));
        seedComment(cultureFestival.getId(), reader.getId(), "希望多一些学生社团自己的创意节目。", now.minusDays(2).minusHours(6));
        seedComment(library.getId(), reader2.getId(), "深夜自习室的设置很贴心，预约流程也很清楚。", now.minusDays(2).minusHours(4));

        seedSearchLogs(now, reader.getId());
        log.info("演示数据初始化完成：新闻 {} 篇，评论 {} 条，用户 {} 位",
                newsMapper.countAll(), commentMapper.countAll(), userMapper.countAll());
    }

    private User seedUser(String username, String password, String displayName, Role role, LocalDateTime createdAt) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(displayName);
        user.setRole(role);
        user.setEnabled(Boolean.TRUE);
        user.setCreatedAt(createdAt);
        userMapper.insert(user);
        return user;
    }

    private Category seedCategory(String name, int sortNo, LocalDateTime now) {
        Category category = new Category();
        category.setName(name);
        category.setSortNo(sortNo);
        category.setCreatedAt(now.minusDays(100));
        categoryMapper.insert(category);
        return category;
    }

    private News seedNews(String title, String category, String author, String summary, String content,
                          NewsStatus status, boolean top, long views, int commentCount,
                          LocalDateTime createdAt, LocalDateTime publishedAt, LocalDateTime updatedAt,
                          String rejectReason, String banReason) {
        News news = new News();
        news.setTitle(title);
        news.setCategory(category);
        news.setAuthor(author);
        news.setSummary(summary);
        news.setContent(content);
        news.setStatus(status);
        news.setTop(top);
        news.setViews(views);
        news.setCommentCount(commentCount);
        news.setPublishedAt(publishedAt);
        news.setCreatedBy(editorId);
        news.setUpdatedBy(status == NewsStatus.PENDING || status == NewsStatus.REJECTED
                || status == NewsStatus.BANNED ? adminId : editorId);
        news.setBanReason(banReason);
        news.setCreatedAt(createdAt);
        news.setUpdatedAt(updatedAt);
        newsMapper.insert(news);

        seedAudit(news.getId(), AuditAction.CREATE, null, NewsStatus.DRAFT, editorId, "创建新闻草稿", createdAt);
        if (status == NewsStatus.PENDING) {
            seedAudit(news.getId(), AuditAction.SUBMIT, NewsStatus.DRAFT, NewsStatus.PENDING,
                    editorId, "提交编辑部审核", updatedAt.minusHours(2));
        } else if (status == NewsStatus.PUBLISHED) {
            seedAudit(news.getId(), AuditAction.SUBMIT, NewsStatus.DRAFT, NewsStatus.PENDING,
                    editorId, "提交编辑部审核", createdAt.plusHours(1));
            seedAudit(news.getId(), AuditAction.APPROVE, NewsStatus.PENDING, NewsStatus.PUBLISHED,
                    adminId, "审核通过，准予发布", publishedAt);
        } else if (status == NewsStatus.REJECTED) {
            seedAudit(news.getId(), AuditAction.SUBMIT, NewsStatus.DRAFT, NewsStatus.PENDING,
                    editorId, "提交编辑部审核", createdAt.plusHours(1));
            seedAudit(news.getId(), AuditAction.REJECT, NewsStatus.PENDING, NewsStatus.REJECTED,
                    adminId, rejectReason, updatedAt);
        } else if (status == NewsStatus.BANNED) {
            seedAudit(news.getId(), AuditAction.SUBMIT, NewsStatus.DRAFT, NewsStatus.PENDING,
                    editorId, "提交编辑部审核", createdAt.plusHours(1));
            seedAudit(news.getId(), AuditAction.APPROVE, NewsStatus.PENDING, NewsStatus.PUBLISHED,
                    adminId, "审核通过，准予发布", publishedAt);
            seedAudit(news.getId(), AuditAction.BAN, NewsStatus.PUBLISHED, NewsStatus.BANNED,
                    adminId, banReason, updatedAt);
        }
        return news;
    }

    private void seedAudit(Long newsId, AuditAction action, NewsStatus from, NewsStatus to,
                           Long operatorId, String remark, LocalDateTime time) {
        NewsAuditLog audit = new NewsAuditLog();
        audit.setNewsId(newsId);
        audit.setAction(action);
        audit.setFromStatus(from);
        audit.setToStatus(to);
        audit.setOperatorId(operatorId);
        audit.setRemark(remark);
        audit.setCreatedAt(time);
        newsAuditMapper.insert(audit);
    }

    private void seedComment(Long newsId, Long userId, String content, LocalDateTime time) {
        Comment comment = new Comment();
        comment.setNewsId(newsId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setDeleted(Boolean.FALSE);
        comment.setCreatedAt(time);
        comment.setUpdatedAt(time);
        commentMapper.insert(comment);
    }

    private void seedSearchLogs(LocalDateTime now, Long userId) {
        String[] keywords = {"人工智能", "校园文化节", "图书馆", "运动会", "招聘", "非遗", "双选会", "文创市集"};
        int[] counts = {9, 6, 5, 4, 3, 2, 2, 1};
        int sequence = 0;
        for (int i = 0; i < keywords.length; i++) {
            for (int j = 0; j < counts[i]; j++) {
                SearchLog log = new SearchLog();
                log.setKeyword(keywords[i]);
                log.setUserId(userId);
                log.setCreatedAt(now.minusHours(2L + sequence * 5L));
                searchLogMapper.insert(log);
                sequence++;
            }
        }
    }
}
