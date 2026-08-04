-- ============================================================
-- 校园失物招领系统 - MySQL 数据库初始化脚本
-- ============================================================

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `student_id` VARCHAR(20) NOT NULL COMMENT '学号/工号',
    `password` VARCHAR(255) NOT NULL COMMENT 'BCrypt加密密码',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `department` VARCHAR(100) NOT NULL COMMENT '院系/单位',
    `contact` VARCHAR(50) NOT NULL COMMENT '联系方式',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `credit_score` INT NOT NULL DEFAULT 100 COMMENT '信用积分',
    `role` ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER' COMMENT '角色',
    `status` ENUM('ACTIVE', 'DISABLED') NOT NULL DEFAULT 'ACTIVE' COMMENT '账户状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 物品信息表
CREATE TABLE IF NOT EXISTS `item_post` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '发布者ID',
    `type` ENUM('LOST', 'FOUND') NOT NULL COMMENT '信息类型',
    `category` VARCHAR(50) NOT NULL COMMENT '物品类别',
    `item_name` VARCHAR(100) NOT NULL COMMENT '物品名称',
    `description` TEXT NOT NULL COMMENT '文字描述',
    `location` VARCHAR(200) NOT NULL COMMENT '地点',
    `latitude` DECIMAL(10,7) NULL COMMENT '纬度',
    `longitude` DECIMAL(10,7) NULL COMMENT '经度',
    `event_time` DATETIME NOT NULL COMMENT '丢失/拾获时间',
    `reward` DECIMAL(10, 2) DEFAULT NULL COMMENT '悬赏金额',
    `status` ENUM('PENDING', 'PUBLISHED', 'RESOLVED', 'REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_category` (`category`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_event_time` (`event_time`),
    KEY `idx_location` (`latitude`, `longitude`),
    CONSTRAINT `fk_item_post_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品信息表';

-- 物品图片表
CREATE TABLE IF NOT EXISTS `post_image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `post_id` BIGINT NOT NULL COMMENT '关联物品信息ID',
    `image_url` VARCHAR(500) NOT NULL COMMENT '图片存储路径',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    `recognition_result` TEXT DEFAULT NULL COMMENT '图片识别结果',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    CONSTRAINT `fk_post_image_post` FOREIGN KEY (`post_id`) REFERENCES `item_post` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品图片表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `post_id` BIGINT NOT NULL COMMENT '关联物品信息ID',
    `user_id` BIGINT NOT NULL COMMENT '评论者ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID（回复）',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    CONSTRAINT `fk_comment_post` FOREIGN KEY (`post_id`) REFERENCES `item_post` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '接收者ID',
    `type` ENUM('COMMENT', 'REPLY', 'SYSTEM', 'CREDIT') NOT NULL COMMENT '通知类型',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT NOT NULL COMMENT '通知内容',
    `is_read` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已读',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_user_read` (`user_id`, `is_read`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

-- 信用积分变动日志表
CREATE TABLE IF NOT EXISTS `credit_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` INT NOT NULL COMMENT '积分变动数量（正数增加，负数减少）',
    `reason` VARCHAR(255) DEFAULT NULL COMMENT '变动原因',
    `total_score` INT DEFAULT NULL COMMENT '变动后的总积分',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='信用积分变动日志表';

-- 信用申诉表
CREATE TABLE IF NOT EXISTS `credit_appeal` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `reason` TEXT NOT NULL COMMENT '申诉理由',
    `evidence` TEXT DEFAULT NULL COMMENT '证据材料',
    `status` ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `review_comment` TEXT DEFAULT NULL COMMENT '审核意见',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reviewed_at` DATETIME DEFAULT NULL COMMENT '审核时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_credit_appeal_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='信用申诉表';
