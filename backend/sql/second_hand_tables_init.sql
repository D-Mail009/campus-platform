-- ============================================================
-- 二手物品交易系统数据库初始化脚本
-- ============================================================

USE campus_lost_found_v2;

-- 二手物品表
CREATE TABLE IF NOT EXISTS `second_hand_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '发布者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '物品标题',
    `description` TEXT NOT NULL COMMENT '物品描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `category` VARCHAR(50) NOT NULL COMMENT '分类',
    `condition` VARCHAR(50) NOT NULL COMMENT '成色',
    `trade_mode` VARCHAR(50) DEFAULT 'BOTH' COMMENT '交易方式',
    `location` VARCHAR(200) NOT NULL COMMENT '交易地点',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `favorite_count` INT NOT NULL DEFAULT 0 COMMENT '收藏次数',
    `status` ENUM('PENDING', 'PUBLISHED', 'SOLD', 'OFF_SHELF', 'REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    `published_at` DATETIME DEFAULT NULL COMMENT '发布时间',
    `sold_at` DATETIME DEFAULT NULL COMMENT '售出时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手物品表';

-- 二手物品图片表
CREATE TABLE IF NOT EXISTS `second_hand_image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `item_id` BIGINT NOT NULL COMMENT '关联物品ID',
    `image_url` VARCHAR(500) NOT NULL COMMENT '图片URL',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    `recognition_result` TEXT DEFAULT NULL COMMENT '识别结果',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_item_id` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手物品图片表';

-- 二手物品收藏表
CREATE TABLE IF NOT EXISTS `second_hand_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_item` (`user_id`, `item_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_item_id` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手物品收藏表';

-- 二手交易表
CREATE TABLE IF NOT EXISTS `second_hand_transaction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `price` DECIMAL(10,2) NOT NULL COMMENT '成交价格',
    `status` ENUM('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `buyer_confirmed` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '买家确认',
    `seller_confirmed` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '卖家确认',
    `buyer_rating` INT DEFAULT NULL COMMENT '买家评分',
    `seller_rating` INT DEFAULT NULL COMMENT '卖家评分',
    `buyer_comment` VARCHAR(500) DEFAULT NULL COMMENT '买家评论',
    `seller_comment` VARCHAR(500) DEFAULT NULL COMMENT '卖家评论',
    `confirmed_at` DATETIME DEFAULT NULL COMMENT '确认时间',
    `completed_at` DATETIME DEFAULT NULL COMMENT '完成时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_item_id` (`item_id`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手交易表';

-- ============================================================
-- 插入测试数据
-- ============================================================

-- 插入二手物品测试数据
INSERT INTO `second_hand_item` (`user_id`, `title`, `description`, `price`, `original_price`, `category`, `condition`, `trade_mode`, `location`, `view_count`, `favorite_count`, `status`, `published_at`, `created_at`) VALUES
(2, '全新小米充电宝', '小米 20000mAh 充电宝，全新未拆封，支持快充', 99.00, 149.00, '电子产品', '全新', 'BOTH', '学校南门', 120, 15, 'PUBLISHED', NOW(), NOW()),
(2, '九成新iPad Air 5', 'iPad Air 5 256G 深空灰色，购于去年，使用不到10次，带原装充电器和保护套', 3999.00, 4999.00, '电子产品', '几乎全新', 'BOTH', '图书馆门口', 250, 32, 'PUBLISHED', NOW(), NOW()),
(3, '高等数学同济第七版', '高等数学同济第七版上下册，有少量笔记但不影响阅读', 35.00, 89.00, '书籍资料', '轻微使用', '面交', '教学楼A座', 85, 8, 'PUBLISHED', NOW(), NOW()),
(3, '山地自行车捷安特ATX', '捷安特ATX山地自行车，26寸，21速，骑了一年，平时保养良好', 899.00, 1599.00, '运动器材', '轻微使用', 'BOTH', '体育场门口', 150, 20, 'PUBLISHED', NOW(), NOW()),
(4, 'Switch OLED游戏机', 'Switch OLED 白色款，95新，全套包装，带Pro手柄，游戏时间不超过50小时', 1699.00, 2299.00, '电子产品', '几乎全新', 'BOTH', '宿舍楼下', 300, 45, 'PUBLISHED', NOW(), NOW());

-- 为二手物品添加图片（使用现有的图片文件）
INSERT INTO `second_hand_image` (`item_id`, `image_url`, `sort_order`, `created_at`) VALUES
(1, '/uploads/35cf2b6b-de6a-4030-be51-40bba177cb85.jpg', 0, NOW()),
(2, '/uploads/2cd7b2a4-99da-4cb6-8164-d10ca3f187a8.png', 0, NOW()),
(5, '/uploads/35cf2b6b-de6a-4030-be51-40bba177cb85.jpg', 0, NOW());

