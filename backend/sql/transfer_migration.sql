-- 物品转交记录数据库迁移脚本

-- 为 item_post 表添加当前持有人字段
ALTER TABLE `item_post`
ADD COLUMN IF NOT EXISTS `current_holder_id` BIGINT DEFAULT NULL COMMENT '当前持有人ID' AFTER `resolved_at`;

-- 创建 item_transfer 表
CREATE TABLE IF NOT EXISTS `item_transfer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `item_post_id` BIGINT NOT NULL COMMENT '物品ID',
    `from_user_id` BIGINT NOT NULL COMMENT '转交人ID',
    `to_user_id` BIGINT NOT NULL COMMENT '接收人ID',
    `transfer_type` VARCHAR(20) NOT NULL COMMENT '转交类型：HAND_IN-上交/MANAGE-代管/RETURN-归还',
    `location` VARCHAR(255) DEFAULT NULL COMMENT '转交地点',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_item_post_id` (`item_post_id`),
    INDEX `idx_from_user_id` (`from_user_id`),
    INDEX `idx_to_user_id` (`to_user_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品转交记录表';
