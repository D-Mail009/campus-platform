-- 信用体系数据库迁移脚本

-- 为 user 表添加信用相关字段
ALTER TABLE `user`
ADD COLUMN IF NOT EXISTS `credit_score` INT NOT NULL DEFAULT 100 COMMENT '信用积分，默认100' AFTER `last_remind_time`,
ADD COLUMN IF NOT EXISTS `credit_level` INT NOT NULL DEFAULT 3 COMMENT '信用等级：1-5级，默认3级（银牌）' AFTER `credit_score`,
ADD COLUMN IF NOT EXISTS `level_updated_at` DATETIME DEFAULT NULL COMMENT '等级更新时间' AFTER `credit_level`;

-- 创建 credit_log 表
CREATE TABLE IF NOT EXISTS `credit_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` INT NOT NULL COMMENT '积分变动数量（正数增加，负数减少）',
    `reason` VARCHAR(255) DEFAULT NULL COMMENT '变动原因',
    `total_score` INT DEFAULT NULL COMMENT '变动后的总积分',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信用积分变动日志表';
