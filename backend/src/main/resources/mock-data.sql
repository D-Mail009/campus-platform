-- ============================================================
-- 校园失物招领系统 - 模拟数据
-- ============================================================

-- 用户账户 (密码: admin123 对应管理员, user123 对应普通用户)
-- BCrypt 加密后的密码哈希值:
-- admin123 -> $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHCnikUdOak4VhHfM0kSJy
-- user123  -> $2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6

INSERT INTO `user` (`student_id`, `password`, `name`, `department`, `contact`, `email`, `credit_score`, `role`, `status`, `created_at`) VALUES
-- 管理员账户
('admin001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHCnikUdOak4VhHfM0kSJy', '系统管理员', '信息中心', '13900000000', 'admin@campus.edu', 100, 'ADMIN', 'ACTIVE', '2026-01-01 00:00:00'),
-- 普通用户账户（按学号顺序排列）
('2021001', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '张三', '计算机学院', '13800000001', 'zhangsan@campus.edu', 100, 'USER', 'ACTIVE', '2026-01-05 08:00:00'),
('2021002', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '李四', '电子工程学院', '13800000002', 'lisi@campus.edu', 95, 'USER', 'ACTIVE', '2026-01-10 09:00:00'),
('2021003', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '王五', '外国语学院', '13800000003', 'wangwu@campus.edu', 110, 'USER', 'ACTIVE', '2026-01-15 14:30:00'),
('2021004', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '赵六', '数学学院', '13800000004', 'zhaoliu@campus.edu', 80, 'USER', 'ACTIVE', '2026-02-01 10:00:00'),
('2021005', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '孙七', '艺术学院', '13800000005', 'sunqi@campus.edu', 60, 'USER', 'DISABLED', '2026-02-05 08:00:00'),
-- 更多测试用户（正常人名）
('2026001', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '李明', '计算机学院', '13800000010', 'liming@campus.edu', 100, 'USER', 'ACTIVE', '2026-03-01 08:00:00'),
('2026002', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '王芳', '电子工程学院', '13800000011', 'wangfang@campus.edu', 95, 'USER', 'ACTIVE', '2026-03-05 09:00:00'),
('2026003', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '林雨萱', '经济管理学院', '13800000012', 'linyuxuan@campus.edu', 100, 'USER', 'ACTIVE', '2026-03-10 10:00:00'),
('2026004', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '周子涵', '机械工程学院', '13800000013', 'zhouzihan@campus.edu', 100, 'USER', 'ACTIVE', '2026-03-15 11:00:00'),
('2026005', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '韩珅', '人工智能学院', '13800000014', 'hanshen@campus.edu', 0, 'USER', 'ACTIVE', '2026-03-20 14:00:00'),
('2026006', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '刘浩', '计算机学院', '13800000015', 'liuhao@campus.edu', 99, 'USER', 'ACTIVE', '2026-03-25 15:00:00'),
('2026007', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '陈思', '电子工程学院', '13800000016', 'chensi@campus.edu', 106, 'USER', 'ACTIVE', '2026-04-01 08:00:00'),
('2026008', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '杨洋', '外国语学院', '13800000017', 'yangyang@campus.edu', 119, 'USER', 'ACTIVE', '2026-04-05 09:00:00'),
('2026009', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '赵磊', '数学学院', '13800000018', 'zhaolei@campus.edu', 80, 'USER', 'ACTIVE', '2026-04-10 10:00:00'),
('2026010', '$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6', '孙悦', '艺术学院', '13800000019', 'sunyue@campus.edu', 116, 'USER', 'ACTIVE', '2026-04-15 14:00:00');

-- 物品信息 (混合 LOST/FOUND，各种状态)
INSERT INTO `item_post` (`user_id`, `type`, `category`, `item_name`, `description`, `location`, `event_time`, `reward`, `status`, `created_at`) VALUES
-- 张三的帖子
(2, 'LOST', '电子设备', 'iPhone 15 Pro', '黑色iPhone 15 Pro，屏幕有一道小划痕，手机壳是透明的。丢失时电量大约50%。', '图书馆三楼自习室', '2026-02-15 14:00:00', 200.00, 'PUBLISHED', '2026-02-15 16:30:00'),
(2, 'FOUND', '证件', '校园卡', '在食堂二楼捡到一张校园卡，卡面有些磨损，看不清名字。', '第二食堂二楼', '2026-02-18 12:00:00', NULL, 'PUBLISHED', '2026-02-18 13:00:00'),
(2, 'LOST', '生活用品', '蓝色保温杯', '象印牌蓝色保温杯，500ml，杯底有贴纸。', '教学楼A座301教室', '2026-02-20 10:00:00', NULL, 'RESOLVED', '2026-02-20 11:00:00'),

-- 李四的帖子
(3, 'FOUND', '电子设备', 'AirPods Pro', '在操场跑道旁边的长椅上捡到一副AirPods Pro，白色充电盒。', '田径场西侧长椅', '2026-02-16 17:00:00', NULL, 'PUBLISHED', '2026-02-16 18:30:00'),
(3, 'LOST', '书籍', '高等数学教材', '同济版高等数学上册，书里夹了很多笔记和便签纸。', '教学楼B座201教室', '2026-02-19 09:00:00', 20.00, 'PUBLISHED', '2026-02-19 10:00:00'),
(3, 'LOST', '钥匙', '宿舍钥匙', '一串钥匙，有3把，挂着一个小熊挂件。', '校园超市附近', '2026-02-21 20:00:00', 50.00, 'PENDING', '2026-02-21 21:00:00'),

-- 王五的帖子
(4, 'FOUND', '衣物', '黑色羽绒服', '在图书馆一楼大厅座位上发现一件黑色羽绒服，品牌是优衣库，L码。', '图书馆一楼大厅', '2026-02-17 21:00:00', NULL, 'PUBLISHED', '2026-02-17 22:00:00'),
(4, 'LOST', '电子设备', 'iPad Air', '银色iPad Air 5，有一个深蓝色的Smart Cover保护套。桌面壁纸是风景照。', '实验楼C座402实验室', '2026-02-22 15:00:00', 300.00, 'PUBLISHED', '2026-02-22 16:00:00'),

-- 赵六的帖子
(5, 'FOUND', '证件', '身份证', '在校门口附近捡到一张身份证，已交到保卫处。', '学校南门', '2026-02-18 08:00:00', NULL, 'PUBLISHED', '2026-02-18 09:30:00'),
(5, 'LOST', '其他', '黑色双肩包', '黑色Nike双肩包，里面有笔记本电脑和一些课本。非常着急！', '地铁站到学校的路上', '2026-02-23 07:30:00', 500.00, 'PENDING', '2026-02-23 08:00:00'),

-- 管理员发的帖子
(1, 'FOUND', '电子设备', 'U盘', '在行政楼前台捡到一个金士顿32G U盘。', '行政楼一楼前台', '2026-02-20 14:00:00', NULL, 'PUBLISHED', '2026-02-20 15:00:00'),

-- 一条被拒绝的帖子
(5, 'LOST', '其他', '测试物品', '描述信息不完整', '未知地点', '2026-02-10 12:00:00', NULL, 'REJECTED', '2026-02-10 12:30:00');

-- 评论数据
INSERT INTO `comment` (`post_id`, `user_id`, `parent_id`, `content`, `created_at`) VALUES
-- 对 iPhone 帖子的评论
(1, 3, NULL, '我今天在图书馆三楼好像看到有人捡到一部手机，你可以去服务台问问。', '2026-02-15 17:00:00'),
(1, 4, NULL, '建议你也去学校保卫处登记一下，他们有失物招领处。', '2026-02-15 18:00:00'),
(1, 2, 1, '谢谢！我马上去问一下。', '2026-02-15 18:30:00'),
(1, 3, 3, '不客气，希望能找到！', '2026-02-15 19:00:00'),

-- 对 AirPods 帖子的评论
(4, 2, NULL, '请问是第一代还是第二代的？我丢了一副AirPods Pro 2。', '2026-02-16 19:00:00'),
(4, 3, 5, '充电盒上有USB-C接口，应该是第二代的。', '2026-02-16 19:30:00'),
(4, 2, 6, '太好了，应该是我的！我怎么联系你取回？', '2026-02-16 20:00:00'),

-- 对高数教材帖子的评论
(5, 5, NULL, '我在B座201上课的时候看到讲台下面有一本书，不知道是不是你的。', '2026-02-19 11:00:00'),

-- 对羽绒服帖子的评论
(7, 5, NULL, '这件衣服现在还在图书馆吗？我朋友好像丢了一件类似的。', '2026-02-18 08:00:00'),
(7, 4, 9, '我已经交给图书馆前台了，可以去那里认领。', '2026-02-18 09:00:00'),

-- 对 iPad 帖子的评论
(8, 2, NULL, '实验楼有监控，可以让老师帮忙查一下。', '2026-02-22 17:00:00'),
(8, 3, NULL, '我也在那个实验室上课，帮你留意一下。', '2026-02-22 18:00:00'),
(8, 4, 11, '谢谢大家，我已经联系了实验室管理员。', '2026-02-22 19:00:00');

-- 通知数据
INSERT INTO `notification` (`user_id`, `type`, `title`, `content`, `is_read`, `created_at`) VALUES
-- 张三的通知
(2, 'COMMENT', '新评论通知', '李四评论了你的帖子「iPhone 15 Pro」', TRUE, '2026-02-15 17:00:00'),
(2, 'COMMENT', '新评论通知', '王五评论了你的帖子「iPhone 15 Pro」', TRUE, '2026-02-15 18:00:00'),
(2, 'REPLY', '回复通知', '李四回复了你在「iPhone 15 Pro」的评论', FALSE, '2026-02-15 19:00:00'),
(2, 'SYSTEM', '帖子审核通过', '你发布的「蓝色保温杯」已审核通过', TRUE, '2026-02-20 11:30:00'),
(2, 'SYSTEM', '物品已找回', '你的帖子「蓝色保温杯」已标记为已解决', TRUE, '2026-02-21 10:00:00'),

-- 李四的通知
(3, 'COMMENT', '新评论通知', '张三评论了你的帖子「AirPods Pro」', TRUE, '2026-02-16 19:00:00'),
(3, 'REPLY', '回复通知', '张三回复了你在「AirPods Pro」的评论', FALSE, '2026-02-16 20:00:00'),
(3, 'COMMENT', '新评论通知', '赵六评论了你的帖子「高等数学教材」', FALSE, '2026-02-19 11:00:00'),

-- 王五的通知
(4, 'COMMENT', '新评论通知', '赵六评论了你的帖子「黑色羽绒服」', TRUE, '2026-02-18 08:00:00'),
(4, 'COMMENT', '新评论通知', '张三评论了你的帖子「iPad Air」', FALSE, '2026-02-22 17:00:00'),
(4, 'COMMENT', '新评论通知', '李四评论了你的帖子「iPad Air」', FALSE, '2026-02-22 18:00:00'),

-- 赵六的通知
(5, 'SYSTEM', '帖子被拒绝', '你发布的「测试物品」未通过审核，原因：描述信息不完整', TRUE, '2026-02-10 13:00:00'),
(5, 'CREDIT', '信用积分变动', '因发布不规范信息，信用积分扣除20分', TRUE, '2026-02-10 13:00:00'),

-- 孙七的通知（被禁用账户）
(6, 'SYSTEM', '账户已禁用', '由于多次违规操作，您的账户已被禁用', TRUE, '2026-02-06 10:00:00'),
(6, 'CREDIT', '信用积分变动', '信用积分扣除40分，当前积分60', TRUE, '2026-02-06 10:00:00');
