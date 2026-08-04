-- ============================================================
-- 地图功能迁移脚本 - 为item_post表添加经纬度字段
-- ============================================================

ALTER TABLE item_post
ADD COLUMN latitude DECIMAL(10,7) NULL COMMENT '纬度',
ADD COLUMN longitude DECIMAL(10,7) NULL COMMENT '经度';

-- 添加地理索引，方便后续范围搜索
CREATE INDEX idx_location ON item_post(latitude, longitude);

-- 创建地点统计视图（用于高发地点统计）
CREATE VIEW location_stats AS
SELECT 
    location,
    latitude,
    longitude,
    COUNT(*) as count,
    SUM(CASE WHEN type = 'LOST' THEN 1 ELSE 0 END) as lost_count,
    SUM(CASE WHEN type = 'FOUND' THEN 1 ELSE 0 END) as found_count
FROM item_post
WHERE status = 'PUBLISHED'
GROUP BY location, latitude, longitude
ORDER BY count DESC;