-- =====================================================
-- 智能识物功能扩展 - 颜色、形状、尺寸字段迁移脚本
-- =====================================================

USE campus_lost_found_v2;

-- 为物品信息表添加颜色、尺寸、形状字段
ALTER TABLE `item_post`
    ADD COLUMN `color` VARCHAR(50) DEFAULT NULL COMMENT '颜色' AFTER `location`,
    ADD COLUMN `dimensions` VARCHAR(100) DEFAULT NULL COMMENT '尺寸（格式：长x宽x高，单位cm）' AFTER `color`,
    ADD COLUMN `shape` VARCHAR(50) DEFAULT NULL COMMENT '形状描述' AFTER `dimensions`;

-- 创建索引以优化匹配查询
ALTER TABLE `item_post`
    ADD KEY `idx_color` (`color`),
    ADD KEY `idx_shape` (`shape`);

-- =====================================================
-- 初始化常用颜色数据（可选，用于参考）
-- =====================================================

-- 创建颜色参考表（可选）
CREATE TABLE IF NOT EXISTS `item_color` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '颜色ID',
    `name` VARCHAR(50) NOT NULL COMMENT '颜色名称',
    `parent_color` VARCHAR(50) DEFAULT NULL COMMENT '父颜色（用于颜色分类）',
    `hex_code` VARCHAR(20) DEFAULT NULL COMMENT '十六进制颜色码',
    `status` ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品颜色参考表';

-- 插入常见颜色数据
INSERT INTO `item_color` (`name`, `parent_color`, `hex_code`) VALUES
('红色', '红色系', '#FF0000'),
('深红', '红色系', '#8B0000'),
('浅红', '红色系', '#FFB6C1'),
('粉红', '红色系', '#FFC0CB'),
('蓝色', '蓝色系', '#0000FF'),
('深蓝', '蓝色系', '#00008B'),
('浅蓝', '蓝色系', '#ADD8E6'),
('绿色', '绿色系', '#00FF00'),
('墨绿', '绿色系', '#006400'),
('翠绿', '绿色系', '#00FF7F'),
('黑色', '黑色系', '#000000'),
('深黑', '黑色系', '#1C1C1C'),
('白色', '白色系', '#FFFFFF'),
('米白', '白色系', '#F5F5DC'),
('乳白', '白色系', '#FFFFF0'),
('象牙白', '白色系', '#FFFFF0'),
('灰色', '灰色系', '#808080'),
('银色', '灰色系', '#C0C0C0'),
('黄色', '黄色系', '#FFFF00'),
('金色', '黄色系', '#FFD700'),
('紫色', '紫色系', '#800080'),
('浅紫', '紫色系', '#DDA0DD'),
('橙色', '橙色系', '#FFA500'),
('深橙', '橙色系', '#FF8C00'),
('棕色', '棕色系', '#A0522D'),
('咖啡色', '棕色系', '#8B4513');

-- =====================================================
-- 创建形状参考表（可选）
-- =====================================================

CREATE TABLE IF NOT EXISTS `item_shape` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '形状ID',
    `name` VARCHAR(50) NOT NULL COMMENT '形状名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '形状描述',
    `aspect_ratio_min` DECIMAL(5,2) DEFAULT NULL COMMENT '最小宽高比',
    `aspect_ratio_max` DECIMAL(5,2) DEFAULT NULL COMMENT '最大宽高比',
    `status` ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品形状参考表';

-- 插入常见形状数据
INSERT INTO `item_shape` (`name`, `description`, `aspect_ratio_min`, `aspect_ratio_max`) VALUES
('方形', '宽高比接近1的形状', 0.9, 1.1),
('长方形', '宽度略大于高度的矩形', 1.1, 1.5),
('长条形', '宽度明显大于高度', 1.5, 10.0),
('竖长方形', '高度略大于宽度的矩形', 0.67, 0.9),
('竖长条形', '高度明显大于宽度', 0.1, 0.67),
('圆形', '圆形或近似圆形', 0.9, 1.1),
('椭圆形', '椭圆形状', 1.1, 3.0),
('不规则', '不规则形状', NULL, NULL);

SELECT 'Migration completed successfully' AS result;