-- 二手交易和租赁系统数据库迁移脚本

-- 二手订单表
CREATE TABLE IF NOT EXISTS `second_hand_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `item_id` BIGINT NOT NULL COMMENT '商品ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `price` DECIMAL(10, 2) NOT NULL COMMENT '成交价格',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/PAID/SHIPPED/COMPLETED/CANCELLED',
    `shipping_address` VARCHAR(500) NOT NULL COMMENT '收货地址',
    `receiver_name` VARCHAR(100) NOT NULL COMMENT '收货人',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `tracking_no` VARCHAR(100) DEFAULT NULL COMMENT '物流单号',
    `paid_at` DATETIME DEFAULT NULL COMMENT '支付时间',
    `shipped_at` DATETIME DEFAULT NULL COMMENT '发货时间',
    `completed_at` DATETIME DEFAULT NULL COMMENT '完成时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_item_id` (`item_id`),
    INDEX `idx_buyer_id` (`buyer_id`),
    INDEX `idx_seller_id` (`seller_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手订单表';

-- 租赁物品表
CREATE TABLE IF NOT EXISTS `rental_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '发布者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '租赁标题',
    `description` TEXT COMMENT '描述',
    `category` VARCHAR(50) NOT NULL COMMENT '类别',
    `daily_price` DECIMAL(10, 2) NOT NULL COMMENT '日租金',
    `deposit` DECIMAL(10, 2) NOT NULL COMMENT '押金',
    `images` TEXT COMMENT '图片',
    `status` VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态: AVAILABLE/RENTED/MAINTENANCE',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_category` (`category`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租赁物品表';

-- 租赁订单表
CREATE TABLE IF NOT EXISTS `rental_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `renter_id` BIGINT NOT NULL COMMENT '租借人ID',
    `owner_id` BIGINT NOT NULL COMMENT '出租人ID',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `total_days` INT NOT NULL COMMENT '总天数',
    `total_rent` DECIMAL(10, 2) NOT NULL COMMENT '总租金',
    `deposit` DECIMAL(10, 2) NOT NULL COMMENT '押金',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/PAID/ACTIVE/RETURNED/COMPLETED/CANCELLED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `paid_at` DATETIME DEFAULT NULL COMMENT '支付时间',
    `returned_at` DATETIME DEFAULT NULL COMMENT '归还时间',
    `updated_at` DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_item_id` (`item_id`),
    INDEX `idx_renter_id` (`renter_id`),
    INDEX `idx_owner_id` (`owner_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租赁订单表';

-- 插入示例租赁物品
INSERT INTO `rental_item` (`user_id`, `title`, `description`, `category`, `daily_price`, `deposit`, `status`) VALUES
(1, '山地自行车', '捷安特山地自行车，适合校园骑行，车况良好', '交通工具', 15.00, 200.00, 'AVAILABLE'),
(2, '羽毛球拍', '尤尼克斯羽毛球拍，带拍套', '体育用品', 5.00, 50.00, 'AVAILABLE'),
(1, '投影仪', '爱普生投影仪，可用于宿舍观影', '电子产品', 20.00, 300.00, 'AVAILABLE'),
(3, '露营帐篷', '双人露营帐篷，适合周末户外活动', '户外用品', 25.00, 150.00, 'AVAILABLE'),
(2, '数码相机', '佳能单反相机，配标准镜头', '摄影器材', 30.00, 500.00, 'AVAILABLE');
