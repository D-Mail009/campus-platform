package com.campus.lostandfound.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时自动将数据库/数据表字符集收敛为 utf8mb4，避免中文写入被替换为问号。
 */
@Component
public class DatabaseCharsetInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseCharsetInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${app.db.charset-auto-fix:true}")
    private boolean charsetAutoFix;

    public DatabaseCharsetInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!charsetAutoFix) {
            return;
        }

        String dbName = resolveDatabaseName(datasourceUrl);
        if (dbName == null) {
            log.warn("无法从数据源 URL 识别数据库名，跳过字符集自动修复");
            return;
        }

        execSql("ALTER DATABASE `" + dbName + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");

        List<String> tables = List.of(
                "`user`",
                "`item_post`",
                "`post_image`",
                "`comment`",
                "`notification`");
        for (String table : tables) {
            execSql("ALTER TABLE " + table + " CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }

        // 添加经纬度字段（用于地图功能）
        initLocationFields();

        // 初始化二手物品相关表
        initSecondHandTables();
    }

    private void initSecondHandTables() {
        try {
            // 创建二手物品表
            String createItemTable = """
                    CREATE TABLE IF NOT EXISTS `second_hand_item` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT,
                        `user_id` BIGINT NOT NULL COMMENT '发布者ID',
                        `title` VARCHAR(200) NOT NULL COMMENT '物品标题',
                        `description` TEXT NOT NULL COMMENT '物品描述',
                        `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
                        `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
                        `category` VARCHAR(50) NOT NULL COMMENT '分类',
                        `condition` VARCHAR(50) NOT NULL COMMENT '成色',
                        `trade_mode` VARCHAR(50) DEFAULT 'BOTH' COMMENT '交易方式',
                        `location` VARCHAR(200) NOT NULL COMMENT '交易地点',
                        `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
                        `favorite_count` INT NOT NULL DEFAULT 0 COMMENT '收藏次数',
                        `status` ENUM('PENDING', 'PUBLISHED', 'SOLD', 'OFF_SHELF', 'REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
                        `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
                        `published_at` DATETIME DEFAULT NULL COMMENT '发布时间',
                        `sold_at` DATETIME DEFAULT NULL COMMENT '售出时间',
                        `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        PRIMARY KEY (`id`),
                        KEY `idx_user_id` (`user_id`),
                        KEY `idx_category` (`category`),
                        KEY `idx_status` (`status`),
                        KEY `idx_created_at` (`created_at`)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手物品表'
                    """;
            execSql(createItemTable);

            // 创建二手物品图片表
            String createImageTable = """
                    CREATE TABLE IF NOT EXISTS `second_hand_image` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT,
                        `item_id` BIGINT NOT NULL COMMENT '关联物品ID',
                        `image_url` VARCHAR(500) NOT NULL COMMENT '图片URL',
                        `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
                        `recognition_result` TEXT DEFAULT NULL COMMENT '识别结果',
                        `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        PRIMARY KEY (`id`),
                        KEY `idx_item_id` (`item_id`)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手物品图片表'
                    """;
            execSql(createImageTable);

            // 创建二手物品收藏表
            String createFavoriteTable = """
                    CREATE TABLE IF NOT EXISTS `second_hand_favorite` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT,
                        `user_id` BIGINT NOT NULL COMMENT '用户ID',
                        `item_id` BIGINT NOT NULL COMMENT '物品ID',
                        `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_user_item` (`user_id`, `item_id`),
                        KEY `idx_user_id` (`user_id`),
                        KEY `idx_item_id` (`item_id`)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手物品收藏表'
                    """;
            execSql(createFavoriteTable);

            // 创建二手交易表
            String createTransactionTable = """
                    CREATE TABLE IF NOT EXISTS `second_hand_transaction` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT,
                        `item_id` BIGINT NOT NULL COMMENT '物品ID',
                        `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
                        `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
                        `price` DECIMAL(10,2) NOT NULL COMMENT '成交价格',
                        `status` ENUM('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
                        `buyer_confirmed` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '买家确认',
                        `seller_confirmed` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '卖家确认',
                        `buyer_rating` INT DEFAULT NULL COMMENT '买家评分',
                        `seller_rating` INT DEFAULT NULL COMMENT '卖家评分',
                        `buyer_comment` VARCHAR(500) DEFAULT NULL COMMENT '买家评论',
                        `seller_comment` VARCHAR(500) DEFAULT NULL COMMENT '卖家评论',
                        `confirmed_at` DATETIME DEFAULT NULL COMMENT '确认时间',
                        `completed_at` DATETIME DEFAULT NULL COMMENT '完成时间',
                        `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        PRIMARY KEY (`id`),
                        KEY `idx_item_id` (`item_id`),
                        KEY `idx_buyer_id` (`buyer_id`),
                        KEY `idx_seller_id` (`seller_id`),
                        KEY `idx_status` (`status`)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='二手交易表'
                    """;
            execSql(createTransactionTable);

            // 检查是否已有测试数据
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM second_hand_item", Integer.class);

            if (count != null && count == 0) {
                log.info("插入二手物品测试数据...");

                // 插入二手物品测试数据（使用不同用户发布）
                jdbcTemplate
                        .update("""
                                INSERT INTO `second_hand_item` (`user_id`, `title`, `description`, `price`, `original_price`, `category`, `condition`, `trade_mode`, `location`, `view_count`, `favorite_count`, `status`, `published_at`, `created_at`) VALUES
                                (2, '头戴式耳机', '黑白配色头戴式耳机，音质清晰，佩戴舒适，适合学习和娱乐', 129.00, 299.00, '电子产品', '轻微使用', 'BOTH', '学校南门快递点', 88, 12, 'PUBLISHED', NOW(), NOW()),
                                (3, '蒸汽电熨斗', '金色款蒸汽电熨斗，大功率，熨烫效果好，家用必备', 89.00, 168.00, '生活电器', '轻微使用', '面交', '宿舍楼下', 66, 8, 'PUBLISHED', NOW(), NOW()),
                                (4, '红色晴雨伞', '红色长柄雨伞，防风防雨，美观大方，适合校园使用', 35.00, 69.00, '生活用品', '几乎全新', 'BOTH', '教学楼B座', 45, 5, 'PUBLISHED', NOW(), NOW()),
                                (5, '桌面小风扇', '白色静音桌面风扇，三档风速调节，USB供电，宿舍必备', 49.00, 89.00, '生活电器', '几乎全新', 'BOTH', '食堂门口', 72, 9, 'PUBLISHED', NOW(), NOW()),
                                (2, '全新小米充电宝', '小米 20000mAh 充电宝，全新未拆封，支持快充', 99.00, 149.00, '电子产品', '全新', 'BOTH', '学校南门', 120, 15, 'PUBLISHED', NOW(), NOW()),
                                (3, '高等数学同济第七版', '高等数学同济第七版上下册，有少量笔记但不影响阅读', 35.00, 89.00, '书籍资料', '轻微使用', '面交', '教学楼A座', 85, 8, 'PUBLISHED', NOW(), NOW()),
                                (4, 'Switch OLED游戏机', 'Switch OLED 白色款，95新，全套包装，带Pro手柄，游戏时间不超过50小时', 1699.00, 2299.00, '电子产品', '几乎全新', 'BOTH', '宿舍楼下', 300, 45, 'PUBLISHED', NOW(), NOW())
                                """);

                // 为二手物品添加图片
                jdbcTemplate.update("""
                        INSERT INTO `second_hand_image` (`item_id`, `image_url`, `sort_order`, `created_at`) VALUES
                        (1, '/uploads/35cf2b6b-de6a-4030-be51-40bba177cb85.jpg', 0, NOW()),
                        (2, '/uploads/2cd7b2a4-99da-4cb6-8164-d10ca3f187a8.png', 0, NOW()),
                        (3, '/uploads/3ada164f-a702-4919-93cb-d5589eed13f0.jpg', 0, NOW()),
                        (4, '/uploads/35cf2b6b-de6a-4030-be51-40bba177cb85.jpg', 0, NOW()),
                        (5, '/uploads/2cd7b2a4-99da-4cb6-8164-d10ca3f187a8.png', 0, NOW()),
                        (6, '/uploads/3ada164f-a702-4919-93cb-d5589eed13f0.jpg', 0, NOW()),
                        (7, '/uploads/35cf2b6b-de6a-4030-be51-40bba177cb85.jpg', 0, NOW())
                        """);

                log.info("二手物品测试数据插入完成！");
            } else {
                log.info("数据库中已有二手物品数据，跳过测试数据插入。");
            }

        } catch (Exception e) {
            log.error("初始化二手物品表失败", e);
        }
    }

    private void initLocationFields() {
        try {
            // 添加纬度字段（先检查是否存在）
            if (!columnExists("item_post", "latitude")) {
                execSql("ALTER TABLE `item_post` ADD COLUMN `latitude` DECIMAL(10,7) NULL COMMENT '纬度'");
            }
            // 添加经度字段（先检查是否存在）
            if (!columnExists("item_post", "longitude")) {
                execSql("ALTER TABLE `item_post` ADD COLUMN `longitude` DECIMAL(10,7) NULL COMMENT '经度'");
            }
            // 检查字段是否存在后再创建索引
            if (columnExists("item_post", "latitude") && columnExists("item_post", "longitude")) {
                createIndexIfNotExists("item_post", "idx_location");
            }
            log.info("经纬度字段初始化完成");
        } catch (Exception e) {
            log.error("初始化经纬度字段失败", e);
        }
    }

    private boolean columnExists(String tableName, String columnName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE table_name = ? AND column_name = ?",
                    Integer.class, tableName, columnName);
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("检查字段存在性失败: {}.{}", tableName, columnName);
            return false;
        }
    }

    private void createIndexIfNotExists(String tableName, String indexName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE table_name = ? AND index_name = ?",
                    Integer.class, tableName, indexName);
            if (count == null || count == 0) {
                execSql("CREATE INDEX `" + indexName + "` ON `" + tableName + "`(`latitude`, `longitude`)");
            }
        } catch (Exception e) {
            log.warn("创建索引失败: {}", indexName, e);
        }
    }

    private void execSql(String sql) {
        try {
            jdbcTemplate.execute(sql);
        } catch (Exception ex) {
            log.warn("执行字符集修复 SQL 失败: {}", sql, ex);
        }
    }

    private String resolveDatabaseName(String jdbcUrl) {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            return null;
        }

        String normalized = jdbcUrl.trim();
        if (normalized.startsWith("jdbc:mysql://")) {
            normalized = normalized.substring("jdbc:mysql://".length());
        } else if (normalized.startsWith("jdbc:mysql:")) {
            normalized = normalized.substring("jdbc:mysql:".length());
            if (normalized.startsWith("//")) {
                normalized = normalized.substring(2);
            }
        }

        // Strip query params first to avoid '/' in values like
        // serverTimezone=Asia/Shanghai
        int queryIdx = normalized.indexOf('?');
        String hostAndDb = queryIdx >= 0 ? normalized.substring(0, queryIdx) : normalized;

        int slash = hostAndDb.indexOf('/');
        if (slash < 0 || slash == hostAndDb.length() - 1) {
            return null;
        }

        String db = hostAndDb.substring(slash + 1).trim();
        int extraSlash = db.indexOf('/');
        if (extraSlash >= 0) {
            db = db.substring(0, extraSlash).trim();
        }
        return db.isBlank() ? null : db;
    }
}
