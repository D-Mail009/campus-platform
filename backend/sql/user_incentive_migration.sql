-- 用户激励系统数据库迁移脚本

-- 创建积分商品表
CREATE TABLE IF NOT EXISTS `point_goods` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '商品描述',
    `image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    `points` INT NOT NULL COMMENT '所需积分',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
    `status` VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态：AVAILABLE/SOLD_OUT',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商品表';

-- 创建积分订单表
CREATE TABLE IF NOT EXISTS `point_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `points` INT NOT NULL COMMENT '消耗积分',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/SHIPPED/DELIVERED/COMPLETED/CANCELLED',
    `address` VARCHAR(255) NOT NULL COMMENT '收货地址',
    `contact_name` VARCHAR(50) NOT NULL COMMENT '收货人',
    `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `express_no` VARCHAR(50) DEFAULT NULL COMMENT '快递单号',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分订单表';

-- 创建徽章表
CREATE TABLE IF NOT EXISTS `badge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `code` VARCHAR(50) NOT NULL COMMENT '徽章代码',
    `name` VARCHAR(50) NOT NULL COMMENT '徽章名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '徽章描述',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '徽章图标',
    `criteria` VARCHAR(50) NOT NULL COMMENT '获取条件',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='徽章表';

-- 创建用户徽章关联表
CREATE TABLE IF NOT EXISTS `user_badge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `badge_id` BIGINT NOT NULL COMMENT '徽章ID',
    `earned_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_badge_id` (`badge_id`),
    UNIQUE KEY `uk_user_badge` (`user_id`, `badge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户徽章关联表';

-- 创建签到记录表
CREATE TABLE IF NOT EXISTS `sign_in_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `sign_date` DATE NOT NULL COMMENT '签到日期',
    `bonus_points` INT NOT NULL DEFAULT 0 COMMENT '奖励积分',
    `consecutive_days` INT NOT NULL DEFAULT 0 COMMENT '连续签到天数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `sign_date`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- 插入默认徽章数据
INSERT INTO `badge` (`code`, `name`, `description`, `criteria`) VALUES
('FIRST_POST', '初出茅庐', '发布第一篇失物招领信息', 'FIRST_POST'),
('POST_10', '热心达人', '发布10篇失物招领信息', 'POST_10'),
('RESOLVED_5', '火眼金睛', '成功找回5件物品', 'RESOLVED_5'),
('CREDIT_LEVEL_5', '信用之星', '信用等级达到5级', 'CREDIT_LEVEL_5'),
('SIGN_IN_7', '坚持不懈', '连续签到7天', 'SIGN_IN_7'),
('SIGN_IN_30', '持之以恒', '连续签到30天', 'SIGN_IN_30');

-- 插入示例积分商品
INSERT INTO `point_goods` (`name`, `description`, `points`, `stock`, `status`) VALUES
('校园文创笔记本', '精美校园文创笔记本，封面印有校徽', 100, 50, 'AVAILABLE'),
('校园明信片套装', '一套10张校园风景明信片', 50, 100, 'AVAILABLE'),
('校园纪念书签', '金属材质，激光刻印校徽', 80, 30, 'AVAILABLE'),
('积分充值卡 10元', '可用于校园一卡通充值', 200, 20, 'AVAILABLE'),
('咖啡券', '校园咖啡厅通用券', 150, 40, 'AVAILABLE');
