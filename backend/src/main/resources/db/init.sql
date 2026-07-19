-- ==================== 文件路径：backend/src/main/resources/db/init.sql ====================

-- ============================================================
--  AI智能日程管理助手 — 数据库初始化脚本
--  创建数据库、表结构及测试数据
-- ============================================================

-- 创建数据库（使用 utf8mb4 字符集，支持完整 Unicode 包括 emoji）
CREATE DATABASE IF NOT EXISTS schedule_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE schedule_db;

-- ============================================================
--  1. 系统用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
    username      VARCHAR(50)  NOT NULL                COMMENT '用户名',
    password      VARCHAR(255) NOT NULL                COMMENT '密码（BCrypt 加密）',
    email         VARCHAR(100) DEFAULT NULL            COMMENT '邮箱地址',
    avatar        VARCHAR(500) DEFAULT NULL            COMMENT '头像 URL',
    phone         VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
    preferences   TEXT         DEFAULT NULL            COMMENT '用户偏好（JSON格式）',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT(1)   DEFAULT 0               COMMENT '逻辑删除标志（0-未删除，1-已删除）',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ============================================================
--  2. 日程事件表（核心业务表）
-- ============================================================
CREATE TABLE IF NOT EXISTS schedule_event (
    id               BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '主键，自增',
    user_id          BIGINT       NOT NULL                 COMMENT '所属用户ID',
    title            VARCHAR(200) NOT NULL                 COMMENT '日程标题',
    description      TEXT         DEFAULT NULL             COMMENT '日程描述',
    event_type       VARCHAR(30)  DEFAULT NULL             COMMENT '事件类型（meeting/task/reminder/personal/work/ai_suggested）',
    event_date       DATE         NOT NULL                 COMMENT '事件日期',
    start_time       TIME         DEFAULT NULL             COMMENT '开始时间',
    end_time         TIME         DEFAULT NULL             COMMENT '结束时间',
    all_day          TINYINT(1)   DEFAULT 0                COMMENT '全天事件标记（0-否，1-是）',
    priority         INT          DEFAULT 2                COMMENT '优先级（1-低，2-中，3-高，4-紧急）',
    location         VARCHAR(200) DEFAULT NULL             COMMENT '地点',
    completed        TINYINT(1)   DEFAULT 0                COMMENT '完成状态（0-未完成，1-已完成）',
    repeat_rule      TEXT         DEFAULT NULL             COMMENT '重复规则（JSON格式）',
    tags             VARCHAR(200) DEFAULT NULL             COMMENT '标签（逗号分隔）',
    ai_analysis      TEXT         DEFAULT NULL             COMMENT 'AI 分析结果',
    ai_suggested_time VARCHAR(50) DEFAULT NULL             COMMENT 'AI 建议的最佳时间',
    ai_generated     TINYINT(1)   DEFAULT 0                COMMENT '是否由 AI 生成（0-否，1-是）',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT(1)   DEFAULT 0                COMMENT '逻辑删除标志（0-未删除，1-已删除）',
    PRIMARY KEY (id),
    KEY idx_user_date (user_id, event_date)  COMMENT '按用户和日期查询优化',
    KEY idx_user_type (user_id, event_type)  COMMENT '按用户和类型筛选优化',
    KEY idx_completed (user_id, completed)   COMMENT '按用户和完成状态筛选优化'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='日程事件表';

-- ============================================================
--  3. AI 分析记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS ai_analysis_record (
    id               BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '主键，自增',
    user_id          BIGINT       DEFAULT NULL             COMMENT '发起分析的用户ID',
    analysis_type    VARCHAR(50)  DEFAULT NULL             COMMENT '分析类型（schedule_optimize/conflict_detect/time_suggest/priority_sort）',
    input_summary    TEXT         DEFAULT NULL             COMMENT '输入摘要',
    analysis_result  TEXT         DEFAULT NULL             COMMENT 'AI 分析结果',
    user_adopted     TINYINT(1)   DEFAULT NULL             COMMENT '用户是否采纳建议（0-否，1-是）',
    user_feedback    TEXT         DEFAULT NULL             COMMENT '用户反馈文本',
    process_time     BIGINT       DEFAULT NULL             COMMENT 'AI 处理耗时（毫秒）',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)  COMMENT '按用户查询优化'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI分析记录表';

-- ============================================================
--  4. 测试数据
-- ============================================================

-- 插入测试用户
-- admin / admin123（BCrypt 哈希，Spring Security 可验证 $2b$ 格式）
INSERT INTO sys_user (username, password, email, avatar, phone, preferences)
VALUES ('admin', '$2b$10$7pFYrFJ9T./wS.K5hgtjLeJt9Ntqj22oki2JGqpWuHPYZyBcnw3UK',
        'admin@schedule.com', NULL, '13800000001',
        '{"theme":"light","defaultView":"week","notificationEnabled":true}');

-- test / test1234
INSERT INTO sys_user (username, password, email, avatar, phone, preferences)
VALUES ('test', '$2b$10$Dv0k6cEFLx7aeXiyyuH8VeX4G7PsaCSv07qzd5aUy95Ia5.AT.vlm',
        'test@schedule.com', NULL, '13800000002',
        '{"theme":"dark","defaultView":"month","notificationEnabled":false}');

-- 插入测试日程数据

-- 事件1：团队周会（会议类型，高优先级）
INSERT INTO schedule_event (user_id, title, description, event_type, event_date, start_time, end_time, priority, location, tags, ai_generated)
VALUES (1, '团队周会', '每周团队同步会议，回顾本周进展并规划下周任务', 'meeting', '2026-07-15', '09:00:00', '10:00:00', 3, '3楼会议室A', '团队,周会,重要', 0);

-- 事件2：牙医预约（个人类型，中优先级）
INSERT INTO schedule_event (user_id, title, description, event_type, event_date, start_time, end_time, priority, location, tags, ai_generated)
VALUES (1, '牙医预约', '定期牙齿检查', 'personal', '2026-07-14', '14:30:00', '15:30:00', 2, '市中心牙科诊所', '个人,健康', 0);

-- 事件3：完成季度报告（任务类型，高优先级，全天事件）
INSERT INTO schedule_event (user_id, title, description, event_type, event_date, all_day, priority, tags, completed, ai_generated)
VALUES (1, '完成季度报告', '提交Q2季度工作总结报告', 'task', '2026-07-17', 1, 3, '工作,报告,截止', 0, 0);

-- 事件4：客户方案评审（工作类型，紧急优先级）
INSERT INTO schedule_event (user_id, title, description, event_type, event_date, start_time, end_time, priority, location, tags, ai_generated)
VALUES (2, '客户方案评审', '与客户讨论最新技术方案的可行性', 'work', '2026-07-16', '10:00:00', '12:00:00', 4, '线上腾讯会议', '客户,方案,紧急', 0);

-- 事件5：阅读《系统设计面试》（AI建议类型，低优先级）
INSERT INTO schedule_event (user_id, title, description, event_type, event_date, start_time, end_time, priority, tags, ai_generated, ai_analysis)
VALUES (2, '阅读《系统设计面试》', '每天花1小时阅读系统设计相关书籍，AI根据空闲时间推荐', 'ai_suggested', '2026-07-18', '19:00:00', '20:30:00', 1, '学习,AI推荐,阅读', 1,
        '根据您的日程分析，周六晚间19:00-20:30为空闲时段，适合安排深度学习活动');

-- 插入 AI 分析记录测试数据
INSERT INTO ai_analysis_record (user_id, analysis_type, input_summary, analysis_result, user_adopted, process_time)
VALUES (1, 'time_suggest', '用户询问下周三下午安排团队会议的最佳时间',
        '建议14:00-15:00安排团队会议，该时段无冲突且为下午工作效率高峰期',
        1, 1200);

INSERT INTO ai_analysis_record (user_id, analysis_type, input_summary, analysis_result, user_adopted, user_feedback, process_time)
VALUES (2, 'schedule_optimize', '用户请求优化本周日程安排',
        '检测到1个时间段冲突：客户方案评审与内部培训时间重叠，建议将培训调整至14:00',
        0, '用户自行调整了日程，无需AI建议', 2300);
