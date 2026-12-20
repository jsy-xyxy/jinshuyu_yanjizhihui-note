-- ============================================================
-- 研记智汇 —— 考研考点智能摘抄整理系统
-- 数据库初始化脚本：建表语句 + 基础测试数据
-- 数据库名：yanji_zhihui
-- 字符集：utf8mb4
-- 说明：共 5 张表，符合作业硬性约束；导入本脚本即可运行
-- ============================================================

CREATE DATABASE IF NOT EXISTS `yanji_zhihui`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `yanji_zhihui`;

-- ------------------------------------------------------------
-- 1. 管理员表 admin
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username`    VARCHAR(50)  NOT NULL                COMMENT '登录账号',
  `password`    VARCHAR(100) NOT NULL                COMMENT '登录密码（演示环境明文，生产环境应存MD5加盐）',
  `real_name`   VARCHAR(50)  DEFAULT NULL            COMMENT '姓名',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员账号表';

-- ------------------------------------------------------------
-- 2. 考研科目表 kaoyan_subject
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `kaoyan_subject`;
CREATE TABLE `kaoyan_subject` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `subject_name` VARCHAR(100) NOT NULL               COMMENT '科目名称，如：数据结构、操作系统、政治马原',
  `description` VARCHAR(255) DEFAULT NULL            COMMENT '科目描述',
  `sort_no`     INT          NOT NULL DEFAULT 0      COMMENT '排序号，越小越靠前',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_subject_name` (`subject_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考研科目表';

-- ------------------------------------------------------------
-- 3. 复习标签表 note_tag
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `note_tag`;
CREATE TABLE `note_tag` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tag_name`    VARCHAR(50) NOT NULL                COMMENT '标签名称：高频考点/错题/易混淆/背诵重点/了解即可',
  `tag_color`   VARCHAR(20) DEFAULT '#409EFF'       COMMENT '标签展示色值（前端渲染用）',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='复习标签表';

-- ------------------------------------------------------------
-- 4. 考研笔记核心表 kaoyan_note
--    说明：标签关系用 tag_ids 逗号分隔存储，避免引入第 6 张中间表，
--         严格遵守作业「共 5 张表」的硬性约束。
--    ai_* 字段全部落库，且允许人工编辑修改，用于修正大模型幻觉。
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `kaoyan_note`;
CREATE TABLE `kaoyan_note` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `subject_id`     BIGINT        NOT NULL                COMMENT '所属科目ID（外键 kaoyan_subject.id）',
  `tag_ids`        VARCHAR(255)  DEFAULT NULL            COMMENT '标签ID列表，多个用英文逗号分隔，如：1,3',
  `original_text`  TEXT          NOT NULL                COMMENT '摘抄原文（教材段落/真题题干/错题片段）',
  `source_info`    VARCHAR(255)  DEFAULT NULL            COMMENT '资料来源（教材页码、真题年份题号）',
  `ai_core_point`  TEXT          DEFAULT NULL            COMMENT 'AI提炼的核心考点（可人工修改）',
  `ai_exam_type`   VARCHAR(50)   DEFAULT NULL            COMMENT 'AI预判题型：选择题/简答题/论述题（可人工修改）',
  `ai_review_level` VARCHAR(20)  DEFAULT NULL            COMMENT 'AI复习优先级：必背/熟悉/了解（可人工修改）',
  `ai_mistake_tip` TEXT          DEFAULT NULL            COMMENT 'AI生成的易错&出题陷阱提醒（可人工修改）',
  `ai_confuse_hint` TEXT         DEFAULT NULL            COMMENT 'AI给出的潜在混淆知识点方向文字提示',
  `user_annotation` TEXT         DEFAULT NULL            COMMENT '用户批注：自己的理解、口诀、记忆技巧',
  `ai_quiz`         TEXT         DEFAULT NULL            COMMENT 'AI生成的自测题（题目+答案+解析）',
  `ai_outline`      TEXT         DEFAULT NULL            COMMENT 'AI整理的背诵提纲（结构化重排）',
  /* === 幻觉治理：AI 原始输出快照，人工修改 current 值时保留，用于「AI原判→人工修正」对照 === */
  `ai_core_point_orig`   TEXT        DEFAULT NULL        COMMENT 'AI核心考点原始输出快照',
  `ai_exam_type_orig`    VARCHAR(50) DEFAULT NULL        COMMENT 'AI题型原始输出快照',
  `ai_review_level_orig` VARCHAR(20) DEFAULT NULL        COMMENT 'AI优先级原始输出快照',
  `ai_mistake_tip_orig`  TEXT        DEFAULT NULL        COMMENT 'AI易错提醒原始输出快照',
  /* === 复习闭环：掌握度 + 排期，由 AI 优先级驱动，不新增表 === */
  `mastery_status`   VARCHAR(20) NOT NULL DEFAULT '未掌握' COMMENT '掌握度：未掌握/巩固中/已掌握',
  `last_review_time` DATETIME    DEFAULT NULL            COMMENT '上次复习时间',
  `next_review_time` DATETIME    DEFAULT NULL            COMMENT '下次复习时间（由AI优先级与掌握度推算）',
  `review_count`     INT         NOT NULL DEFAULT 0      COMMENT '累计复习次数',
  `starred`          TINYINT(1)  NOT NULL DEFAULT 0      COMMENT '星标收藏：1=星标重点题',
  `deleted`          TINYINT(1)  NOT NULL DEFAULT 0      COMMENT '回收站标记：1=已删除待恢复',
  `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
  `update_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_note_subject` (`subject_id`),
  CONSTRAINT `fk_note_subject` FOREIGN KEY (`subject_id`) REFERENCES `kaoyan_subject` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考研笔记核心表';

-- ------------------------------------------------------------
-- 5. 易混淆笔记关联表 note_confuse_relation
--    说明：一条关系 = 两条笔记互相绑定，查询时需 note_id_a 或 note_id_b 命中。
--         写入前业务层应校验 a<b，防止 (A,B) 与 (B,A) 重复绑定。
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `note_confuse_relation`;
CREATE TABLE `note_confuse_relation` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `note_id_a`   BIGINT   NOT NULL                COMMENT '笔记A的ID',
  `note_id_b`   BIGINT   NOT NULL                COMMENT '笔记B的ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_note_pair` (`note_id_a`, `note_id_b`),
  KEY `idx_note_b` (`note_id_b`),
  CONSTRAINT `fk_rel_a` FOREIGN KEY (`note_id_a`) REFERENCES `kaoyan_note` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_rel_b` FOREIGN KEY (`note_id_b`) REFERENCES `kaoyan_note` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='易混淆笔记关联表（人工确认绑定）';

-- ============================================================
-- 基础测试数据
-- ============================================================

-- 管理员账号（演示账号：admin / 123456）
INSERT INTO `admin` (`username`, `password`, `real_name`) VALUES
('admin', '123456', '系统管理员');

-- 考研科目
INSERT INTO `kaoyan_subject` (`subject_name`, `description`, `sort_no`) VALUES
('数据结构', '408统考科目，重点：线性表、栈队列、树、图、排序查找', 1),
('操作系统', '408统考科目，重点：进程调度、内存管理、文件IO', 2),
('计算机组成原理', '408统考科目，重点：数据表示、存储系统、指令系统', 3),
('政治马原', '考研政治，重点：唯物论、辩证法、认识论', 4);

-- 复习标签
INSERT INTO `note_tag` (`tag_name`, `tag_color`) VALUES
('高频考点', '#F56C6C'),
('错题', '#E6A23C'),
('易混淆', '#909399'),
('背诵重点', '#409EFF'),
('了解即可', '#67C23A');

-- 考研笔记
-- 说明：note 1/2/3 已演示 AI 解析后的完整落库效果；
--       note 4/5 的 ai_* 字段为空，用于演示「未解析」状态与 AI 按钮调用效果。
INSERT INTO `kaoyan_note`
(`subject_id`, `tag_ids`, `original_text`, `source_info`,
 `ai_core_point`, `ai_exam_type`, `ai_review_level`, `ai_mistake_tip`, `ai_confuse_hint`, `create_time`)
VALUES
(1, '1,3,4',
 '栈是只允许在一端进行插入或删除操作的线性表，允许操作的一端称为栈顶（Top），另一端称为栈底（Bottom）。栈的修改原则是后进先出（LIFO）。栈的基本操作有入栈（push）和出栈（pop）。',
 '《数据结构》严蔚敏版 教材 P58；2022年408真题 第2题',
 '栈的定义与后进先出（LIFO）特性，栈顶栈底概念，push/pop 基本操作',
 '选择题',
 '必背',
 '易错点：题目常问"出栈序列是否合法"，需注意入栈过程中可以随时出栈，不是全部入栈后再出栈。另需区分栈底元素一定最先入栈但最后出栈。',
 '容易与"队列（先进先出 FIFO）"混淆，也容易与"线性表的顺序存储"混淆。建议在库中检索"队列"相关笔记进行对比。',
 '2026-12-01 10:20:00'),

(1, '1,3',
 '队列是只允许在一端插入、在另一端删除的线性表，允许插入的一端叫队尾（rear），允许删除的一端叫队头（front）。队列的修改原则是先进先出（FIFO）。循环队列用模运算解决假溢出问题。',
 '《数据结构》严蔚敏版 教材 P64；2021年408真题 第3题',
 '队列的先进先出（FIFO）特性、队头队尾定义、循环队列判空判满条件',
 '选择题',
 '熟悉',
 '陷阱：循环队列队空队满条件都可能为 front==rear，常用 sacrificed one slot 方案，队满为 (rear+1)%m==front，此时可用容量为 m-1，考试常考这个减一。',
 '与"栈（LIFO）"极易混淆，请与栈的笔记对比复习循环队列的判空判满条件。',
 '2026-12-01 10:35:00'),

(2, '1,4',
 '进程是程序的一次执行过程，是系统运行程序的基本单位。进程由程序段、数据段、进程控制块PCB三部分组成。PCB是进程存在的唯一标志。进程的基本状态包括就绪、执行、阻塞。',
 '《操作系统概念》教材 P108；2023年408真题 第15题',
 '进程的概念、组成（程序段/数据段/PCB）、PCB是进程唯一标志、进程三态转换',
 '简答题',
 '必背',
 '高频坑：进程是动态概念、程序是静态概念，二者不可等同。PCB是进程存在的唯一标志，不是程序计数器PC。状态转换中"阻塞→执行"是不允许的，必须经过就绪态。',
 '易与"线程"概念混淆（线程是CPU调度的基本单位，进程是资源分配的基本单位），也易与"程序"混淆。',
 '2026-12-02 09:15:00'),

(4, '2,4',
 '矛盾的特殊性是指具体事物在其运动中的矛盾及每一矛盾的各个方面都有其特点。方法论要求：具体问题具体分析，这是马克思主义活的灵魂。',
 '《马克思主义基本原理》教材 P52；2020年考研政治真题 第4题',
 NULL, NULL, NULL, NULL, NULL,
 '2026-12-03 14:50:00'),

(3, '5',
 'Cache 是位于 CPU 与主存之间的高速小容量存储器，用于缓解 CPU 与主存速度差异。Cache 命中率与块大小、相联度、替换算法有关。',
 '《计算机组成原理》唐朔飞版 教材 P186',
 NULL, NULL, NULL, NULL, NULL,
 '2026-12-04 16:05:00');

-- 易混淆关联：栈 <-> 队列（note 1 与 note 2）
INSERT INTO `note_confuse_relation` (`note_id_a`, `note_id_b`, `create_time`) VALUES
(1, 2, '2026-12-05 11:00:00');

-- ============================================================
-- 创新点演示数据：幻觉治理 + 复习闭环（导入后即可看到效果）
-- ============================================================

-- 1) 幻觉对照演示：note1 的核心考点被人工修正过，保留 AI 原判快照。
--    详情页会显示「AI原判 → 人工修正」对照，体现处理大模型幻觉的工程意识。
UPDATE `kaoyan_note`
SET `ai_core_point_orig` = '栈是一种线性表',
    `ai_review_level_orig` = '熟悉'
WHERE `id` = 1;

-- 2) 复习排期演示：把若干笔记的下次复习时间设为过去，使首页「今日待复习」有真实数据。
--    note1 必背（过去1天）、note2 熟悉（过去2天）、note3 必背（过去1天）。
UPDATE `kaoyan_note` SET `next_review_time` = DATE_SUB(NOW(), INTERVAL 1 DAY) WHERE `id` = 1;
UPDATE `kaoyan_note` SET `next_review_time` = DATE_SUB(NOW(), INTERVAL 2 DAY) WHERE `id` = 2;
UPDATE `kaoyan_note` SET `next_review_time` = DATE_SUB(NOW(), INTERVAL 1 DAY), `mastery_status` = '巩固中', `review_count` = 1 WHERE `id` = 3;

-- ============================================================
-- 校验（可选执行）
-- SELECT COUNT(*) FROM admin;              -- 1
-- SELECT COUNT(*) FROM kaoyan_subject;     -- 4
-- SELECT COUNT(*) FROM note_tag;           -- 5
-- SELECT COUNT(*) FROM kaoyan_note;        -- 5
-- SELECT COUNT(*) FROM note_confuse_relation; -- 1
-- ============================================================
