
-- 先删除表（如果存在），确保从干净状态开始
DROP TABLE IF EXISTS `activity_participant` CASCADE;
DROP TABLE IF EXISTS `activity` CASCADE;
DROP TABLE IF EXISTS `club_member` CASCADE;
DROP TABLE IF EXISTS `club_category` CASCADE;
DROP TABLE IF EXISTS `club` CASCADE;
DROP TABLE IF EXISTS `users` CASCADE;

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `student_id` VARCHAR(20) COMMENT '学号',
    `role` VARCHAR(20) NOT NULL DEFAULT 'GUEST' COMMENT '角色',
    `avatar` VARCHAR(200) COMMENT '头像',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 社团表
CREATE TABLE IF NOT EXISTS `club` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '社团ID',
    `name` VARCHAR(100) NOT NULL COMMENT '社团名称',
    `description` TEXT COMMENT '社团简介',
    `introduction` TEXT COMMENT '社团详细介绍',
    `category` VARCHAR(50) COMMENT '社团分类',
    `logo` VARCHAR(500) COMMENT '社团Logo',
    `location` VARCHAR(200) COMMENT '社团地址',
    `contact_email` VARCHAR(100) COMMENT '联系邮箱',
    `contact_phone` VARCHAR(20) COMMENT '联系电话',
    `president` VARCHAR(50) COMMENT '社长姓名',
    `member_count` INT NOT NULL DEFAULT 0 COMMENT '成员数量',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态：1正常，0暂停',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社团表';

-- 社团成员表
CREATE TABLE IF NOT EXISTS `club_member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成员ID',
    `club_id` BIGINT NOT NULL COMMENT '社团ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL DEFAULT 'MEMBER' COMMENT '成员角色',
    `join_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '成员状态',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_club_user` (`club_id`, `user_id`),
    FOREIGN KEY (`club_id`) REFERENCES `club` (`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社团成员表';

-- 活动表
CREATE TABLE IF NOT EXISTS `activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    `club_id` BIGINT NOT NULL COMMENT '社团ID',
    `title` VARCHAR(100) NOT NULL COMMENT '活动标题',
    `description` TEXT COMMENT '活动描述',
    `summary` VARCHAR(500) COMMENT '活动简介',
    `cover_image` VARCHAR(500) COMMENT '活动封面图片',
    `start_time` DATETIME NOT NULL COMMENT '活动开始时间',
    `end_time` DATETIME NOT NULL COMMENT '活动结束时间',
    `location` VARCHAR(100) COMMENT '活动地点',
    `max_participants` INT COMMENT '最大参与人数',
    `current_participants` INT NOT NULL DEFAULT 0 COMMENT '当前参与人数',
    `status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '活动状态',
    `organizer` VARCHAR(50) COMMENT '组织者',
    `contact_person` VARCHAR(50) COMMENT '联系人',
    `contact_phone` VARCHAR(20) COMMENT '联系电话',
    `type` VARCHAR(50) COMMENT '活动类型',
    `is_public` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否公开',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    FOREIGN KEY (`club_id`) REFERENCES `club` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';

-- 活动参与者表
CREATE TABLE IF NOT EXISTS `activity_participant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '参与者ID',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `join_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    `status` VARCHAR(20) NOT NULL DEFAULT 'JOINED' COMMENT '参与状态',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
    FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动参与者表';

-- 社团分类表
CREATE TABLE IF NOT EXISTS `club_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(200) COMMENT '分类描述',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社团分类表';

-- 初始化数据
-- 插入默认角色的用户（使用INSERT INTO ... SELECT ... WHERE NOT EXISTS语法避免重复）
-- 密码: admin123 (使用有效的BCrypt加密)
INSERT INTO `users` (`username`, `password`, `name`, `email`, `phone`, `student_id`, `role`) 
SELECT 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin@campusclub.com', '13800138000', '20240000', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE `username` = 'admin');

-- 插入社团分类（使用INSERT INTO ... SELECT ... WHERE NOT EXISTS语法避免重复）
INSERT INTO `club_category` (`name`, `description`) 
SELECT '学术科技', '学术研究与科技创新类社团'
WHERE NOT EXISTS (SELECT 1 FROM `club_category` WHERE `name` = '学术科技');

INSERT INTO `club_category` (`name`, `description`) 
SELECT '文化体育', '文化艺术与体育健身类社团'
WHERE NOT EXISTS (SELECT 1 FROM `club_category` WHERE `name` = '文化体育');

INSERT INTO `club_category` (`name`, `description`) 
SELECT '公益服务', '公益活动与志愿服务类社团'
WHERE NOT EXISTS (SELECT 1 FROM `club_category` WHERE `name` = '公益服务');

INSERT INTO `club_category` (`name`, `description`) 
SELECT '兴趣爱好', '各种兴趣爱好交流类社团'
WHERE NOT EXISTS (SELECT 1 FROM `club_category` WHERE `name` = '兴趣爱好');

INSERT INTO `club_category` (`name`, `description`) 
SELECT '创业实践', '创业实践与职业发展类社团'
WHERE NOT EXISTS (SELECT 1 FROM `club_category` WHERE `name` = '创业实践');