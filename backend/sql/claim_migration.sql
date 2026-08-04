-- 物品认领系统数据库迁移脚本

-- 为 item_post 表添加认领相关字段
ALTER TABLE `item_post`
ADD COLUMN IF NOT EXISTS `claimant_id` BIGINT DEFAULT NULL COMMENT '认领者ID' AFTER `status`,
ADD COLUMN IF NOT EXISTS `resolved_at` DATETIME DEFAULT NULL COMMENT '认领时间' AFTER `claimant_id`;

-- 创建 claim_request 表
CREATE TABLE IF NOT EXISTS `claim_request` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `post_id` BIGINT NOT NULL COMMENT '物品ID',
    `requester_id` BIGINT NOT NULL COMMENT '申请人ID',
    `reason` VARCHAR(500) NOT NULL COMMENT '认领原因',
    `id_card_image` VARCHAR(500) DEFAULT NULL COMMENT '身份证件图片',
    `contact_method` VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
    `review_comment` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reviewed_at` DATETIME DEFAULT NULL COMMENT '审核时间',
    PRIMARY KEY (`id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_requester_id` (`requester_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品认领申请表';
