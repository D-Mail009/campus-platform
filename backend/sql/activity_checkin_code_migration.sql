-- 活动签到码迁移脚本
-- 将签到码从activity_registration表移到activity表

-- 1. 为activity表添加check_in_code字段
ALTER TABLE activity ADD COLUMN check_in_code VARCHAR(100) DEFAULT NULL COMMENT '活动签到码' AFTER contact_email;

-- 2. 可以选择性地移除activity_registration表中的check_in_code字段（谨慎操作）
-- ALTER TABLE activity_registration DROP COLUMN check_in_code;
