-- =============================================
-- 社区论坛管理系统数据库脚本
-- 数据库: community_forum
-- 作者: haohao
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `community_forum` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `community_forum`;

-- =============================================
-- 系统管理模块
-- =============================================

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `signature` VARCHAR(255) DEFAULT NULL COMMENT '个性签名',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
    `login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_key` VARCHAR(50) NOT NULL COMMENT '角色标识',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 用户角色关联表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 菜单权限表
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `menu_type` CHAR(1) DEFAULT 'M' COMMENT '菜单类型：M-目录 C-菜单 B-按钮',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    `component` VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    `perms` VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `visible` TINYINT DEFAULT 1 COMMENT '是否可见：0-隐藏 1-显示',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单权限表';

-- 角色菜单关联表
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- =============================================
-- 论坛核心模块
-- =============================================

-- 板块分类表
DROP TABLE IF EXISTS `forum_section`;
CREATE TABLE `forum_section` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '板块ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父板块ID',
    `section_name` VARCHAR(50) NOT NULL COMMENT '板块名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '板块描述',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '板块图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `post_count` INT DEFAULT 0 COMMENT '帖子数量',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='板块分类表';

-- 帖子表
DROP TABLE IF EXISTS `forum_post`;
CREATE TABLE `forum_post` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
    `section_id` BIGINT NOT NULL COMMENT '板块ID',
    `user_id` BIGINT NOT NULL COMMENT '作者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '帖子标题',
    `content` TEXT NOT NULL COMMENT '帖子内容',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '内容摘要',
    `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT DEFAULT 0 COMMENT '评论数',
    `collect_count` INT DEFAULT 0 COMMENT '收藏数',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
    `is_essence` TINYINT DEFAULT 0 COMMENT '是否精华：0-否 1-是',
    `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核 1-审核通过 2-审核不通过',
    `audit_remark` VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-已下架',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',
    PRIMARY KEY (`id`),
    KEY `idx_section_id` (`section_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_audit_status` (`audit_status`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    FULLTEXT KEY `ft_title_content` (`title`, `content`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子表';

-- 评论表
DROP TABLE IF EXISTS `forum_comment`;
CREATE TABLE `forum_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `post_id` BIGINT NOT NULL COMMENT '帖子ID',
    `user_id` BIGINT NOT NULL COMMENT '评论用户ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID（0表示一级评论）',
    `reply_user_id` BIGINT DEFAULT NULL COMMENT '回复的用户ID',
    `content` VARCHAR(1000) NOT NULL COMMENT '评论内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `audit_status` TINYINT DEFAULT 1 COMMENT '审核状态：0-待审核 1-审核通过 2-审核不通过',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-隐藏 1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 点赞表
DROP TABLE IF EXISTS `forum_like`;
CREATE TABLE `forum_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `target_id` BIGINT NOT NULL COMMENT '目标ID（帖子ID或评论ID）',
    `target_type` TINYINT NOT NULL COMMENT '目标类型：1-帖子 2-评论',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`user_id`, `target_id`, `target_type`),
    KEY `idx_target` (`target_id`, `target_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞表';

-- 收藏表
DROP TABLE IF EXISTS `forum_collect`;
CREATE TABLE `forum_collect` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `post_id` BIGINT NOT NULL COMMENT '帖子ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_post` (`user_id`, `post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 关注表
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `target_user_id` BIGINT NOT NULL COMMENT '被关注用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`user_id`, `target_user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_target_user_id` (`target_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注表';

-- 举报表
DROP TABLE IF EXISTS `forum_report`;
CREATE TABLE `forum_report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '举报ID',
    `user_id` BIGINT NOT NULL COMMENT '举报人ID',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `target_type` TINYINT NOT NULL COMMENT '目标类型：1-帖子 2-评论 3-用户',
    `report_type` TINYINT NOT NULL COMMENT '举报类型：1-垃圾广告 2-违规内容 3-恶意攻击 4-其他',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '举报原因',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '举报图片（JSON数组）',
    `status` TINYINT DEFAULT 0 COMMENT '处理状态：0-待处理 1-已处理 2-已驳回',
    `handle_user_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handle_remark` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_target` (`target_id`, `target_type`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报表';

-- =============================================
-- 内容审核模块
-- =============================================

-- 审核记录表
DROP TABLE IF EXISTS `forum_audit`;
CREATE TABLE `forum_audit` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '审核ID',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `target_type` TINYINT NOT NULL COMMENT '目标类型：1-帖子 2-评论',
    `audit_type` TINYINT DEFAULT 1 COMMENT '审核类型：1-自动审核 2-人工审核',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_status` TINYINT NOT NULL COMMENT '审核结果：0-待审核 1-通过 2-不通过',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `violation_type` VARCHAR(100) DEFAULT NULL COMMENT '违规类型',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_target` (`target_id`, `target_type`),
    KEY `idx_audit_status` (`audit_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审核记录表';

-- 敏感词表
DROP TABLE IF EXISTS `forum_sensitive_word`;
CREATE TABLE `forum_sensitive_word` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `word` VARCHAR(100) NOT NULL COMMENT '敏感词',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类',
    `level` TINYINT DEFAULT 1 COMMENT '级别：1-轻微 2-一般 3-严重',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_word` (`word`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感词表';

-- =============================================
-- 系统日志模块
-- =============================================

-- 操作日志表
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `operation` VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    `request_url` VARCHAR(255) DEFAULT NULL COMMENT '请求URL',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
    `response_result` TEXT DEFAULT NULL COMMENT '响应结果',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT '操作IP',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '操作地点',
    `browser` VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
    `os` VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
    `execute_time` BIGINT DEFAULT NULL COMMENT '执行时长(毫秒)',
    `status` TINYINT DEFAULT 1 COMMENT '操作状态：0-失败 1-成功',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 登录日志表
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT '登录IP',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '登录地点',
    `browser` VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
    `os` VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
    `status` TINYINT DEFAULT 1 COMMENT '登录状态：0-失败 1-成功',
    `msg` VARCHAR(255) DEFAULT NULL COMMENT '提示信息',
    `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录日志表';

-- =============================================
-- 消息通知模块
-- =============================================

-- 通知消息表
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
    `sender_id` BIGINT DEFAULT NULL COMMENT '发送者ID（系统通知为空）',
    `type` TINYINT NOT NULL COMMENT '通知类型：1-系统通知 2-评论 3-点赞 4-关注 5-私信',
    `title` VARCHAR(100) DEFAULT NULL COMMENT '通知标题',
    `content` VARCHAR(500) NOT NULL COMMENT '通知内容',
    `target_id` BIGINT DEFAULT NULL COMMENT '关联目标ID',
    `target_type` TINYINT DEFAULT NULL COMMENT '目标类型：1-帖子 2-评论',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知消息表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `sort`, `status`, `remark`) VALUES
(1, '超级管理员', 'ROLE_ADMIN', 1, 1, '拥有系统所有权限'),
(2, '版主', 'ROLE_MODERATOR', 2, 1, '版块管理员，可管理帖子和评论'),
(3, '普通用户', 'ROLE_USER', 3, 1, '普通注册用户');

-- 初始化用户账号（密码统一为: 123456）
-- 密码加密值: $2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `avatar`, `gender`, `signature`, `status`) VALUES
-- 管理员
(1, 'admin', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '超级管理员', 'admin@example.com', '13800000001', NULL, 1, '系统管理员', 1),
-- 版主
(2, 'moderator1', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '版主小王', 'mod1@example.com', '13800000002', NULL, 1, '技术交流板块版主', 1),
(3, 'moderator2', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '版主小李', 'mod2@example.com', '13800000003', NULL, 2, '资源分享板块版主', 1),
-- 普通用户
(4, 'zhangsan', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '张三', 'zhangsan@example.com', '13800000004', NULL, 1, '热爱编程的张三', 1),
(5, 'lisi', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '李四', 'lisi@example.com', '13800000005', NULL, 1, '全栈开发爱好者', 1),
(6, 'wangwu', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '王五', 'wangwu@example.com', '13800000006', NULL, 2, '前端开发工程师', 1),
(7, 'zhaoliu', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '赵六', 'zhaoliu@example.com', '13800000007', NULL, 1, '后端开发工程师', 1),
(8, 'sunqi', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '孙七', 'sunqi@example.com', '13800000008', NULL, 0, '新手小白', 1),
(9, 'zhouba', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '周八', 'zhouba@example.com', '13800000009', NULL, 1, '大数据开发者', 1),
(10, 'wujiu', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '吴九', 'wujiu@example.com', '13800000010', NULL, 2, '测试账号-已禁用', 0);

-- 关联用户角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES 
(1, 1),  -- admin -> 管理员
(2, 2),  -- moderator1 -> 版主
(3, 2),  -- moderator2 -> 版主
(4, 3),  -- zhangsan -> 普通用户
(5, 3),  -- lisi -> 普通用户
(6, 3),  -- wangwu -> 普通用户
(7, 3),  -- zhaoliu -> 普通用户
(8, 3),  -- sunqi -> 普通用户
(9, 3),  -- zhouba -> 普通用户
(10, 3); -- wujiu -> 普通用户(已禁用)

-- 初始化菜单权限
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`, `create_time`, `update_time`) VALUES
-- 数据统计
(1, 0, '数据统计', 'C', '/dashboard', 'Dashboard', 'statistics:view', 'chart', 1, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
-- 论坛管理
(10, 0, '论坛管理', 'M', '/forum', '', '', 'document', 2, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
(11, 10, '板块管理', 'C', '/sections', 'section/SectionList', 'forum:section:list', 'component', 1, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
(12, 10, '帖子管理', 'C', '/posts', 'post/PostList', 'forum:post:list', 'edit', 2, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
(13, 10, '评论管理', 'C', '/comments', 'comment/CommentList', 'forum:comment:list', 'message', 3, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
-- 内容审核
(20, 0, '内容审核', 'M', '/audit', '', '', 'eye-open', 3, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
(21, 20, '帖子审核', 'C', '/audit/posts', 'audit/PostAudit', 'audit:post:list', 'form', 1, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
(22, 20, '评论审核', 'C', '/audit/comments', 'audit/CommentAudit', 'audit:comment:list', 'message', 2, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
(23, 20, '敏感词管理', 'C', '/audit/sensitive', 'audit/SensitiveWords', 'audit:sensitive:list', 'list', 3, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24'),
-- 用户管理
(30, 0, '用户管理', 'C', '/users', 'user/UserList', 'system:user:list', 'user', 4, 1, 1, '2025-12-06 21:21:24', '2025-12-06 21:21:24');

-- 管理员拥有所有菜单权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1), (1, 10), (1, 11), (1, 12), (1, 13), (1, 20), (1, 21), (1, 22), (1, 23), (1, 30);

-- 版主权限 (数据统计 + 论坛管理 + 内容审核)
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1),
(2, 10), (2, 11), (2, 12), (2, 13),
(2, 20), (2, 21), (2, 22), (2, 23);

-- 初始化默认板块
INSERT INTO `forum_section` (`id`, `section_name`, `description`, `sort`, `status`) VALUES
(1, '技术交流', '技术问题讨论与经验分享', 1, 1),
(2, '资源分享', '优质学习资源分享', 2, 1),
(3, '问答求助', '遇到问题来这里寻求帮助', 3, 1),
(4, '灌水闲聊', '轻松愉快的交流区', 4, 1),
(5, '公告通知', '官方公告与通知', 5, 1);

-- 初始化敏感词
INSERT INTO `forum_sensitive_word` (`word`, `category`, `level`) VALUES
('垃圾', '低俗', 1),
('广告', '广告', 2),
('代开发票', '违法', 3);

-- =============================================
-- 初始化测试数据
-- =============================================

-- 初始化帖子数据
INSERT INTO `forum_post` (`id`, `section_id`, `user_id`, `title`, `content`, `summary`, `view_count`, `like_count`, `comment_count`, `collect_count`, `is_top`, `is_essence`, `audit_status`, `status`, `publish_time`, `create_time`) VALUES
-- 技术交流板块
(1, 1, 4, 'Spring Boot 3.0 新特性解析', 'Spring Boot 3.0 带来了许多新特性，包括Java 17基线、GraalVM原生镜像支持、可观测性增强等。本文将详细介绍这些新特性...', 'Spring Boot 3.0新特性介绍', 256, 45, 12, 8, 1, 1, 1, 1, '2025-12-01 10:00:00', '2025-12-01 09:30:00'),
(2, 1, 5, 'Vue3 Composition API 实战教程', '本教程将从实际项目出发，讲解Vue3 Composition API的使用技巧，包括ref、reactive、computed等核心API...', 'Vue3 Composition API实战', 189, 32, 8, 5, 0, 1, 1, 1, '2025-12-02 14:00:00', '2025-12-02 13:00:00'),
(3, 1, 6, 'React Hooks 最佳实践', '分享一些React Hooks的最佳实践，包括useState、useEffect、useCallback等常用Hook的使用场景和注意事项...', 'React Hooks最佳实践总结', 145, 28, 6, 4, 0, 0, 1, 1, '2025-12-03 09:00:00', '2025-12-03 08:30:00'),
(4, 1, 7, 'MySQL 索引优化完全指南', '数据库性能优化的核心在于索引，本文将详细介绍如何创建和使用索引，以及常见的索引失效场景...', 'MySQL索引优化指南', 312, 56, 15, 12, 1, 1, 1, 1, '2025-12-04 11:00:00', '2025-12-04 10:00:00'),
-- 资源分享板块
(5, 2, 4, '推荐几本必读的Java书籍', '今天给大家推荐几本Java必读的经典书籍：《Effective Java》、《Java并发编程实战》、《深入理解JVM》...', 'Java必读书籍推荐', 423, 89, 23, 45, 1, 1, 1, 1, '2025-12-01 15:00:00', '2025-12-01 14:30:00'),
(6, 2, 5, '免费的在线编程学习平台汇总', '整理了一些免费的在线编程学习平台，包括LeetCode、freeCodeCamp、Coursera等，希望对大家有所帮助...', '免费编程学习资源', 287, 67, 18, 32, 0, 1, 1, 1, '2025-12-02 16:00:00', '2025-12-02 15:30:00'),
-- 问答求助板块
(7, 3, 8, '新手求助：Spring Boot启动报错怎么解决？', '刚学Spring Boot，启动项目时报错：Failed to configure a DataSource，请问这是什么问题？', '求助Spring Boot启动错误', 98, 5, 8, 1, 0, 0, 1, 1, '2025-12-05 09:00:00', '2025-12-05 08:45:00'),
(8, 3, 8, 'Vue项目中npm install报错', '执行npm install时出现ERESOLVE unable to resolve dependency tree错误，试了很多方法都不行...', 'npm依赖安装问题', 76, 3, 5, 0, 0, 0, 1, 1, '2025-12-05 14:00:00', '2025-12-05 13:50:00'),
-- 灌水闲聊板块
(9, 4, 9, '今天终于完成了第一个项目！', '学习编程三个月，今天终于独立完成了第一个项目，虽然很简单但是很有成就感！', '新手成就分享', 156, 45, 12, 3, 0, 0, 1, 1, '2025-12-04 20:00:00', '2025-12-04 19:45:00'),
(10, 4, 6, '周末大家都在干嘛？', '周末无聊，大家都在干嘛呢？有没有什么好玩的推荐？', '周末聊天', 89, 12, 25, 0, 0, 0, 1, 1, '2025-12-06 10:00:00', '2025-12-06 09:55:00'),
-- 待审核帖子
(11, 1, 7, 'Redis集群部署教程', 'Redis集群部署详细步骤，包括主从复制、哨兵模式、Cluster集群等内容...', 'Redis集群部署', 0, 0, 0, 0, 0, 0, 0, 1, NULL, '2025-12-07 08:00:00'),
(12, 2, 9, '分享一些学习资料', '这里有一些学习资料分享给大家，包含Java、Python等多种语言的教程...', '学习资料分享', 0, 0, 0, 0, 0, 0, 0, 1, NULL, '2025-12-07 09:00:00'),
-- 审核不通过的帖子
(13, 4, 10, '广告帖-测试数据', '这是一个广告测试帖子，包含敏感词内容...', '测试广告帖', 0, 0, 0, 0, 0, 0, 2, 1, NULL, '2025-12-06 15:00:00');

-- 初始化评论数据
INSERT INTO `forum_comment` (`id`, `post_id`, `user_id`, `parent_id`, `reply_user_id`, `content`, `like_count`, `audit_status`, `status`, `create_time`) VALUES
-- 帖子1的评论
(1, 1, 5, 0, NULL, '写得非常详细，学习了！', 8, 1, 1, '2025-12-01 11:00:00'),
(2, 1, 6, 0, NULL, 'Spring Boot 3.0确实很强大，期待更多特性介绍', 5, 1, 1, '2025-12-01 12:00:00'),
(3, 1, 7, 1, 5, '同感，这篇文章很有帮助', 3, 1, 1, '2025-12-01 13:00:00'),
(4, 1, 4, 2, 6, '后续会更新更多内容', 2, 1, 1, '2025-12-01 14:00:00'),
-- 帖子2的评论
(5, 2, 4, 0, NULL, 'Vue3的Composition API确实比Options API灵活很多', 6, 1, 1, '2025-12-02 15:00:00'),
(6, 2, 7, 0, NULL, '请问有完整的示例代码吗？', 2, 1, 1, '2025-12-02 16:00:00'),
(7, 2, 5, 6, 7, '有的，稍后我补充到文章里', 1, 1, 1, '2025-12-02 17:00:00'),
-- 帖子4的评论
(8, 4, 5, 0, NULL, 'MySQL索引优化是很重要的技能！', 10, 1, 1, '2025-12-04 12:00:00'),
(9, 4, 6, 0, NULL, '补充一下，组合索引的最左前缀原则也很重要', 8, 1, 1, '2025-12-04 13:00:00'),
(10, 4, 8, 8, 5, '请问联合索引和组合索引有什么区别？', 3, 1, 1, '2025-12-04 14:00:00'),
(11, 4, 7, 10, 8, '联合索引就是组合索引，只是叫法不同', 5, 1, 1, '2025-12-04 15:00:00'),
-- 帖子5的评论
(12, 5, 6, 0, NULL, '这些书我都看过，确实很经典！', 12, 1, 1, '2025-12-01 16:00:00'),
(13, 5, 7, 0, NULL, '《Effective Java》必读！', 15, 1, 1, '2025-12-01 17:00:00'),
(14, 5, 8, 0, NULL, '新手先看哪本比较好？', 4, 1, 1, '2025-12-01 18:00:00'),
(15, 5, 4, 14, 8, '建议先看《Java编程思想》打基础', 6, 1, 1, '2025-12-01 19:00:00'),
-- 帖子7的评论（求助帖）
(16, 7, 4, 0, NULL, '你没有配置数据库连接信息，在application.yml里配置一下', 5, 1, 1, '2025-12-05 10:00:00'),
(17, 7, 5, 0, NULL, '或者你可以排除spring-boot-starter-jdbc依赖', 3, 1, 1, '2025-12-05 11:00:00'),
(18, 7, 8, 16, 4, '解决了！谢谢大佬！', 2, 1, 1, '2025-12-05 12:00:00'),
-- 帖子9的评论
(19, 9, 4, 0, NULL, '恭喜恭喜，继续加油！', 8, 1, 1, '2025-12-04 21:00:00'),
(20, 9, 5, 0, NULL, '第一个项目总是最难忘的！', 6, 1, 1, '2025-12-04 22:00:00'),
-- 待审核评论
(21, 3, 10, 0, NULL, '这是一条待审核的评论', 0, 0, 1, '2025-12-07 10:00:00'),
(23, 1, 9, 0, NULL, '待审核：这篇文章写得真好！', 0, 0, 1, '2025-12-07 11:00:00'),
(24, 2, 8, 0, NULL, '待审核：学习了，感谢分享', 0, 0, 1, '2025-12-07 11:30:00'),
(25, 4, 7, 0, NULL, '待审核：索引优化确实很重要', 0, 0, 1, '2025-12-07 12:00:00'),
(26, 5, 6, 0, NULL, '待审核：这些书我都想看', 0, 0, 1, '2025-12-07 12:30:00'),
-- 审核不通过评论
(22, 4, 10, 0, NULL, '垃圾内容测试', 0, 2, 1, '2025-12-06 16:00:00');

-- 初始化点赞数据
INSERT INTO `forum_like` (`user_id`, `target_id`, `target_type`, `create_time`) VALUES
-- 帖子点赞 (target_type=1)
(4, 2, 1, '2025-12-02 14:30:00'),
(4, 4, 1, '2025-12-04 11:30:00'),
(5, 1, 1, '2025-12-01 10:30:00'),
(5, 4, 1, '2025-12-04 12:00:00'),
(5, 5, 1, '2025-12-01 15:30:00'),
(6, 1, 1, '2025-12-01 11:00:00'),
(6, 2, 1, '2025-12-02 15:00:00'),
(6, 5, 1, '2025-12-01 16:00:00'),
(7, 1, 1, '2025-12-01 12:00:00'),
(7, 4, 1, '2025-12-04 12:30:00'),
(7, 5, 1, '2025-12-01 17:00:00'),
(8, 4, 1, '2025-12-04 13:00:00'),
(8, 5, 1, '2025-12-01 18:00:00'),
(9, 9, 1, '2025-12-04 20:30:00'),
-- 评论点赞 (target_type=2)
(4, 1, 2, '2025-12-01 11:30:00'),
(5, 2, 2, '2025-12-01 12:30:00'),
(6, 8, 2, '2025-12-04 12:30:00'),
(7, 12, 2, '2025-12-01 16:30:00'),
(8, 13, 2, '2025-12-01 17:30:00');

-- 初始化收藏数据
INSERT INTO `forum_collect` (`user_id`, `post_id`, `create_time`) VALUES
(4, 2, '2025-12-02 14:30:00'),
(4, 4, '2025-12-04 11:30:00'),
(4, 6, '2025-12-02 16:30:00'),
(5, 1, '2025-12-01 10:30:00'),
(5, 4, '2025-12-04 12:00:00'),
(5, 5, '2025-12-01 15:30:00'),
(6, 1, '2025-12-01 11:00:00'),
(6, 5, '2025-12-01 16:00:00'),
(7, 4, '2025-12-04 12:30:00'),
(7, 5, '2025-12-01 17:00:00'),
(7, 6, '2025-12-02 17:00:00'),
(8, 4, '2025-12-04 13:00:00'),
(8, 5, '2025-12-01 18:00:00'),
(8, 6, '2025-12-02 18:00:00'),
(9, 5, '2025-12-01 19:00:00');

-- 初始化审核记录
INSERT INTO `forum_audit` (`id`, `target_id`, `target_type`, `audit_type`, `audit_user_id`, `audit_status`, `audit_remark`, `violation_type`, `create_time`) VALUES
-- 帖子审核记录 (target_type=1)
(1, 1, 1, 2, 2, 1, '内容质量优质，审核通过', NULL, '2025-12-01 09:45:00'),
(2, 2, 1, 2, 2, 1, '内容符合规范', NULL, '2025-12-02 13:30:00'),
(3, 3, 1, 1, NULL, 1, '自动审核通过', NULL, '2025-12-03 08:35:00'),
(4, 4, 1, 2, 2, 1, '优质技术文章，设为精华', NULL, '2025-12-04 10:15:00'),
(5, 5, 1, 2, 3, 1, '资源分享类，审核通过', NULL, '2025-12-01 14:45:00'),
(6, 13, 1, 1, NULL, 2, '自动审核不通过，含有敏感词', '广告', '2025-12-06 15:05:00'),
-- 评论审核记录 (target_type=2)
(7, 22, 2, 1, NULL, 2, '自动审核不通过，含有敏感词', '低俗', '2025-12-06 16:05:00');

-- 初始化通知消息
INSERT INTO `sys_notification` (`id`, `user_id`, `sender_id`, `type`, `title`, `content`, `target_id`, `target_type`, `is_read`, `create_time`) VALUES
-- 系统通知 (type=1)
(1, 4, NULL, 1, '欢迎加入社区', '您好，欢迎加入社区论坛！请遵守社区规范，友善交流。', NULL, NULL, 1, '2025-12-01 08:00:00'),
(2, 5, NULL, 1, '欢迎加入社区', '您好，欢迎加入社区论坛！请遵守社区规范，友善交流。', NULL, NULL, 1, '2025-12-01 08:00:00'),
(3, 6, NULL, 1, '欢迎加入社区', '您好，欢迎加入社区论坛！请遵守社区规范，友善交流。', NULL, NULL, 1, '2025-12-01 08:00:00'),
-- 评论通知 (type=2)
(4, 4, 5, 2, '新评论', '李四评论了您的帖子《Spring Boot 3.0 新特性解析》', 1, 1, 1, '2025-12-01 11:00:00'),
(5, 4, 6, 2, '新评论', '王五评论了您的帖子《Spring Boot 3.0 新特性解析》', 1, 1, 1, '2025-12-01 12:00:00'),
(6, 5, 4, 2, '新评论', '张三评论了您的帖子《Vue3 Composition API 实战教程》', 2, 1, 0, '2025-12-02 15:00:00'),
-- 点赞通知 (type=3)
(7, 4, 5, 3, '新点赞', '李四赞了您的帖子《Spring Boot 3.0 新特性解析》', 1, 1, 1, '2025-12-01 10:30:00'),
(8, 4, 6, 3, '新点赞', '王五赞了您的帖子《Spring Boot 3.0 新特性解析》', 1, 1, 0, '2025-12-01 11:00:00'),
(9, 5, 6, 3, '新点赞', '王五赞了您的帖子《Vue3 Composition API 实战教程》', 2, 1, 0, '2025-12-02 15:00:00'),
-- 回复通知
(10, 5, 7, 2, '新回复', '赵六回复了您的评论', 3, 2, 0, '2025-12-01 13:00:00'),
(11, 8, 4, 2, '新回复', '张三回复了您的求助帖', 16, 2, 1, '2025-12-05 10:00:00');

-- 初始化举报记录
INSERT INTO `forum_report` (`id`, `user_id`, `target_id`, `target_type`, `report_type`, `reason`, `status`, `handle_user_id`, `handle_remark`, `handle_time`, `create_time`) VALUES
(1, 4, 13, 1, 1, '这是广告帖，请处理', 1, 2, '已处理，该帖子审核不通过', '2025-12-06 16:00:00', '2025-12-06 15:30:00'),
(2, 5, 22, 2, 2, '评论内容低俗', 1, 2, '已处理，该评论已被隐藏', '2025-12-06 17:00:00', '2025-12-06 16:30:00'),
(3, 6, 10, 3, 4, '该用户发布多条垃圾信息', 0, NULL, NULL, NULL, '2025-12-07 08:00:00');
