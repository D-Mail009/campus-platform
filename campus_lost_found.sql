/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80033 (8.0.33)
 Source Host           : localhost:3306
 Source Schema         : campus_lost_found

 Target Server Type    : MySQL
 Target Server Version : 80033 (8.0.33)
 File Encoding         : 65001

 Date: 09/04/2026 14:42:24
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `post_id` bigint NOT NULL COMMENT '鍏宠仈鐗╁搧淇℃伅ID',
  `user_id` bigint NOT NULL COMMENT '璇勮?鑰匢D',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '鐖惰瘎璁篒D锛堝洖澶嶏級',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '璇勮?鍐呭?',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  CONSTRAINT `fk_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_post` FOREIGN KEY (`post_id`) REFERENCES `item_post` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '璇勮?琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------

-- ----------------------------
-- Table structure for item_post
-- ----------------------------
DROP TABLE IF EXISTS `item_post`;
CREATE TABLE `item_post`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '鍙戝竷鑰匢D',
  `type` enum('LOST','FOUND') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '淇℃伅绫诲瀷',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鐗╁搧绫诲埆',
  `item_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鐗╁搧鍚嶇О',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鏂囧瓧鎻忚堪',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鍦扮偣',
  `event_time` datetime NOT NULL COMMENT '涓㈠け/鎷捐幏鏃堕棿',
  `reward` decimal(10, 2) NULL DEFAULT NULL COMMENT '鎮?祻閲戦?',
  `status` enum('PENDING','PUBLISHED','RESOLVED','REJECTED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING' COMMENT '鐘舵?',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_event_time`(`event_time` ASC) USING BTREE,
  CONSTRAINT `fk_item_post_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '鐗╁搧淇℃伅琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of item_post
-- ----------------------------
INSERT INTO `item_post` VALUES (1, 2, 'LOST', '电子设备', 'iPhone 15 Pro', '黑色iPhone 15 Pro，屏幕有一道小划痕，手机壳是透明的。', '图书馆三楼自习室', '2026-02-15 14:00:00', 200.00, 'PUBLISHED', '2026-02-23 21:42:31', '2026-02-23 21:42:31');
INSERT INTO `item_post` VALUES (2, 2, 'FOUND', '证件', '校园卡', '在食堂二楼捡到一张校园卡，卡面有些磨损，看不清名字。', '第二食堂二楼', '2026-02-18 12:00:00', NULL, 'PUBLISHED', '2026-02-23 21:43:03', '2026-02-23 21:43:03');
INSERT INTO `item_post` VALUES (3, 2, 'LOST', '生活用品', '蓝色保温杯', '象印牌蓝色保温杯，500ml，杯底有贴纸。上课忘在教室了。', '教学楼A座301教室', '2026-02-20 10:00:00', NULL, 'PUBLISHED', '2026-02-23 21:43:03', '2026-02-23 21:43:03');
INSERT INTO `item_post` VALUES (4, 2, 'LOST', '书籍', '高等数学教材', '同济版高等数学上册，书里夹了很多笔记和便签纸，对我很重要。', '教学楼B座201教室', '2026-02-19 09:00:00', 20.00, 'PUBLISHED', '2026-02-23 21:43:03', '2026-02-23 21:43:03');
INSERT INTO `item_post` VALUES (5, 2, 'FOUND', '电子设备', 'AirPods Pro', '在操场跑道旁边的长椅上捡到一副AirPods Pro，白色充电盒。', '田径场西侧长椅', '2026-02-16 17:00:00', NULL, 'PUBLISHED', '2026-02-23 21:43:03', '2026-02-23 21:43:03');
INSERT INTO `item_post` VALUES (6, 1, 'FOUND', '电子设备', 'U盘', '在行政楼前台捡到一个金士顿32G U盘，请失主携带证明来认领。', '行政楼一楼前台', '2026-02-20 14:00:00', NULL, 'PUBLISHED', '2026-02-23 21:43:24', '2026-02-23 21:43:24');
INSERT INTO `item_post` VALUES (7, 1, 'FOUND', '衣物', '黑色羽绒服', '在图书馆一楼大厅座位上发现一件黑色羽绒服，优衣库L码，已交前台保管。', '图书馆一楼大厅', '2026-02-17 21:00:00', NULL, 'PUBLISHED', '2026-02-23 21:43:25', '2026-02-23 21:43:25');
INSERT INTO `item_post` VALUES (8, 1, 'LOST', '其他', '黑色双肩包', '黑色Nike双肩包，里面有笔记本电脑和课本。从地铁站到学校路上丢失，非常着急！', '地铁站到学校的路上', '2026-02-23 07:30:00', 500.00, 'PUBLISHED', '2026-02-23 21:43:25', '2026-02-23 21:43:25');

-- ----------------------------
-- Table structure for notification
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '鎺ユ敹鑰匢D',
  `type` enum('COMMENT','REPLY','SYSTEM','CREDIT') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '閫氱煡绫诲瀷',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '閫氱煡鏍囬?',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '閫氱煡鍐呭?',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '鏄?惁宸茶?',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_read`(`user_id` ASC, `is_read` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '閫氱煡琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notification
-- ----------------------------

-- ----------------------------
-- Table structure for post_image
-- ----------------------------
DROP TABLE IF EXISTS `post_image`;
CREATE TABLE `post_image`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `post_id` bigint NOT NULL COMMENT '鍏宠仈鐗╁搧淇℃伅ID',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鍥剧墖瀛樺偍璺?緞',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '鎺掑簭搴忓彿',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  CONSTRAINT `fk_post_image_post` FOREIGN KEY (`post_id`) REFERENCES `item_post` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '鐗╁搧鍥剧墖琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post_image
-- ----------------------------

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '瀛﹀彿/宸ュ彿',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'BCrypt鍔犲瘑瀵嗙爜',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '濮撳悕',
  `department` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '闄㈢郴/鍗曚綅',
  `contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鑱旂郴鏂瑰紡',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '閭??',
  `credit_score` int NOT NULL DEFAULT 100 COMMENT '淇＄敤绉?垎',
  `role` enum('USER','ADMIN') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'USER' COMMENT '瑙掕壊',
  `status` enum('ACTIVE','DISABLED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE' COMMENT '璐︽埛鐘舵?',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_student_id`(`student_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '鐢ㄦ埛琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin001', '$2a$10$z47baWKBSJc6yS3LJW/8TuAgucssijzgM/7IW0VTOlmb5MF4cChBK', '管理员', '信息中心', '10000000000', 'admin@campus.edu', 100, 'ADMIN', 'ACTIVE', '2026-02-23 21:25:16', '2026-04-06 10:56:20');
INSERT INTO `user` VALUES (2, '2021001', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '张三', '计算机学院', '13800138000', 'zhangsan@campus.edu', 100, 'USER', 'ACTIVE', '2026-02-23 21:25:27', '2026-02-23 21:25:27');
INSERT INTO `user` VALUES (3, '2021002', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '李四', '电子工程学院', '13800000002', 'lisi@campus.edu', 95, 'USER', 'ACTIVE', '2026-01-10 09:00:00', NULL);
INSERT INTO `user` VALUES (4, '2021003', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '王五', '外国语学院', '13800000003', 'wangwu@campus.edu', 110, 'USER', 'ACTIVE', '2026-01-15 14:30:00', NULL);
INSERT INTO `user` VALUES (5, '2021004', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '赵六', '数学学院', '13800000004', 'zhaoliu@campus.edu', 80, 'USER', 'ACTIVE', '2026-02-01 10:00:00', NULL);
INSERT INTO `user` VALUES (6, '2021005', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '孙七', '艺术学院', '13800000005', 'sunqi@campus.edu', 60, 'USER', 'DISABLED', '2026-02-05 08:00:00', NULL);
INSERT INTO `user` VALUES (16, 'adminn', '$2a$10$WnutLC28/0hE9l.NOxaoHuLPxYu8bXzxH/Xj0OpjK.bCERer8PGxK', '11', '11', '12253214556', '', 100, 'USER', 'ACTIVE', '2026-03-27 11:50:15', '2026-03-27 11:50:15');
INSERT INTO `user` VALUES (17, 'admin2024', '$2a$10$40avQWkOb7tEanPhRJz5n.KN0uqqcOQow6DRwxAp0gY..ND//oEb6', 'Admin', 'test', '13800000000', NULL, 100, 'USER', 'ACTIVE', '2026-03-27 12:31:35', '2026-03-27 12:31:35');
INSERT INTO `user` VALUES (18, '111111', '$2a$10$z47baWKBSJc6yS3LJW/8TuAgucssijzgM/7IW0VTOlmb5MF4cChBK', '张三', '计算机工程系', '15542123226', '', 100, 'USER', 'ACTIVE', '2026-04-06 10:52:44', '2026-04-06 10:52:44');

SET FOREIGN_KEY_CHECKS = 1;
