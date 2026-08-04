-- 校园失物招领系统 - AI提醒功能数据库迁移脚本

-- 为user表添加失物统计相关字段
ALTER TABLE `user`
ADD COLUMN IF NOT EXISTS `lost_count` INT NOT NULL DEFAULT 0 COMMENT '失物次数，默认为0' AFTER `status`,
ADD COLUMN IF NOT EXISTS `frequent_lost_locations` TEXT DEFAULT NULL COMMENT '频繁丢失地点，采用JSON格式存储' AFTER `lost_count`,
ADD COLUMN IF NOT EXISTS `last_remind_time` DATETIME DEFAULT NULL COMMENT '上次提醒时间，用于防重复提醒机制' AFTER `frequent_lost_locations`;

-- 为item_post表添加丢失地点索引（如果不存在）
-- 注意：location字段已存在，此处仅为确保索引存在
ALTER TABLE `item_post`
ADD INDEX IF NOT EXISTS `idx_location` (`location`);
