-- ============================================================
-- 插入二手物品测试数据（使用用户提供的图片）
-- ============================================================

USE campus_lost_found_v2;

-- 用户2发布：耳机
INSERT INTO `second_hand_item` (`user_id`, `title`, `description`, `price`, `original_price`, `category`, `condition`, `trade_mode`, `location`, `view_count`, `favorite_count`, `status`, `published_at`, `created_at`) VALUES
(2, '头戴式耳机', '黑白配色头戴式耳机，音质清晰，佩戴舒适，适合学习和娱乐', 129.00, 299.00, '电子产品', '轻微使用', 'BOTH', '学校南门快递点', 88, 12, 'PUBLISHED', NOW(), NOW());

-- 用户3发布：电熨斗
INSERT INTO `second_hand_item` (`user_id`, `title`, `description`, `price`, `original_price`, `category`, `condition`, `trade_mode`, `location`, `view_count`, `favorite_count`, `status`, `published_at`, `created_at`) VALUES
(3, '蒸汽电熨斗', '金色款蒸汽电熨斗，大功率，熨烫效果好，家用必备', 89.00, 168.00, '生活电器', '轻微使用', '面交', '宿舍楼下', 66, 8, 'PUBLISHED', NOW(), NOW());

-- 用户4发布：雨伞
INSERT INTO `second_hand_item` (`user_id`, `title`, `description`, `price`, `original_price`, `category`, `condition`, `trade_mode`, `location`, `view_count`, `favorite_count`, `status`, `published_at`, `created_at`) VALUES
(4, '红色晴雨伞', '红色长柄雨伞，防风防雨，美观大方，适合校园使用', 35.00, 69.00, '生活用品', '几乎全新', 'BOTH', '教学楼B座', 45, 5, 'PUBLISHED', NOW(), NOW());

-- 用户5发布：小风扇
INSERT INTO `second_hand_item` (`user_id`, `title`, `description`, `price`, `original_price`, `category`, `condition`, `trade_mode`, `location`, `view_count`, `favorite_count`, `status`, `published_at`, `created_at`) VALUES
(5, '桌面小风扇', '白色静音桌面风扇，三档风速调节，USB供电，宿舍必备', 49.00, 89.00, '生活电器', '几乎全新', 'BOTH', '食堂门口', 72, 9, 'PUBLISHED', NOW(), NOW());

-- 为物品添加图片（使用已存在的图片）
INSERT INTO `second_hand_image` (`item_id`, `image_url`, `sort_order`, `created_at`) VALUES
(LAST_INSERT_ID()-3, '/uploads/35cf2b6b-de6a-4030-be51-40bba177cb85.jpg', 0, NOW()),
(LAST_INSERT_ID()-2, '/uploads/2cd7b2a4-99da-4cb6-8164-d10ca3f187a8.png', 0, NOW()),
(LAST_INSERT_ID()-1, '/uploads/3ada164f-a702-4919-93cb-d5589eed13f0.jpg', 0, NOW()),
(LAST_INSERT_ID(), '/uploads/35cf2b6b-de6a-4030-be51-40bba177cb85.jpg', 0, NOW());

SELECT '二手物品数据插入成功！' AS result;