-- =====================================================
-- 智能失物招领功能数据库初始化脚本
-- =====================================================

USE campus_lost_found_v2;

-- 物品识别记录表
CREATE TABLE IF NOT EXISTS `item_recognition` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '识别记录ID',
    `post_id` BIGINT NOT NULL COMMENT '关联物品信息ID',
    `image_url` VARCHAR(500) NOT NULL COMMENT '识别图片URL',
    `recognition_type` ENUM('OBJECT', 'OCR', 'COMPREHENSIVE') NOT NULL COMMENT '识别类型',
    `recognition_result` JSON NOT NULL COMMENT '识别结果JSON',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '识别物品类别',
    `confidence` DECIMAL(5,2) DEFAULT NULL COMMENT '识别置信度',
    `processed` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已处理',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_category` (`category`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品识别记录表';

-- 物品匹配记录表
CREATE TABLE IF NOT EXISTS `item_match` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '匹配记录ID',
    `lost_post_id` BIGINT NOT NULL COMMENT '失物信息ID',
    `found_post_id` BIGINT NOT NULL COMMENT '招领信息ID',
    `match_score` INT NOT NULL COMMENT '匹配分数(0-100)',
    `match_reasons` JSON NOT NULL COMMENT '匹配原因JSON',
    `status` ENUM('PENDING', 'CONFIRMED', 'REJECTED', 'EXPIRED') NOT NULL DEFAULT 'PENDING' COMMENT '匹配状态',
    `viewed` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已查看',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_lost_post_id` (`lost_post_id`),
    KEY `idx_found_post_id` (`found_post_id`),
    KEY `idx_match_score` (`match_score`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品匹配记录表';

-- 物品分类表
CREATE TABLE IF NOT EXISTS `item_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
    `keywords` JSON DEFAULT NULL COMMENT '分类关键词',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父分类ID',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    `status` ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品分类表';

-- =====================================================
-- 初始化物品分类数据
-- =====================================================

INSERT INTO `item_category` (`name`, `description`, `keywords`, `sort_order`, `status`) VALUES
('电子产品', '手机、电脑、平板等电子设备', '["手机", "电脑", "平板", "耳机", "充电器", "iPhone", "iPad", "MacBook", "AirPods", "U盘", "鼠标", "键盘"]', 1, 'ACTIVE'),
('生活用品', '日常生活的各类物品', '["水杯", "雨伞", "眼镜", "钥匙", "钱包", "背包", "保温杯", "雨伞", "水壶", "手表"]', 2, 'ACTIVE'),
('学习用品', '学习所需的各类用品', '["书", "笔记本", "笔", "书包", "课本", "教材", "文具", "计算器", "文件夹"]', 3, 'ACTIVE'),
('证件', '身份证、校园卡等重要证件', '["身份证", "校园卡", "学生证", "银行卡", "驾照", "卡", "会员卡"]', 4, 'ACTIVE'),
('衣物', '衣服、裤子、鞋子等穿戴物品', '["衣服", "裤子", "裙子", "外套", "帽子", "围巾", "手套", "鞋子", "袜子"]', 5, 'ACTIVE'),
('箱包', '行李箱、背包、手提包等', '["行李箱", "背包", "手提包", "钱包", "挎包", "腰包", "旅行包"]', 6, 'ACTIVE'),
('其他', '无法归类的其他物品', '["其他", "杂物"]', 99, 'ACTIVE');
