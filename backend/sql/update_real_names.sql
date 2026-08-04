-- ============================================================
-- 更新测试用户名为真实人名
-- ============================================================

-- 更新数字结尾的用户名，替换为真实人名
UPDATE `user` SET `name` = '张宇轩', `email` = 'zhangyuxuan@campus.edu' WHERE `student_id` = '2026100';
UPDATE `user` SET `name` = '李思涵', `email` = 'lisihan@campus.edu' WHERE `student_id` = '2026101';
UPDATE `user` SET `name` = '王子豪', `email` = 'wangzihao@campus.edu' WHERE `student_id` = '2026102';
UPDATE `user` SET `name` = '赵欣怡', `email` = 'zhaoxinyi@campus.edu' WHERE `student_id` = '2026103';
UPDATE `user` SET `name` = '孙浩宇', `email` = 'sunhaoyu@campus.edu' WHERE `student_id` = '2026104';
UPDATE `user` SET `name` = '周雨桐', `email` = 'zhouyutong@campus.edu' WHERE `student_id` = '2026105';
UPDATE `user` SET `name` = '吴嘉怡', `email` = 'wujiayi@campus.edu' WHERE `student_id` = '2026106';
UPDATE `user` SET `name` = '郑博文', `email` = 'zhengbowen@campus.edu' WHERE `student_id` = '2026107';
UPDATE `user` SET `name` = '钱梦琪', `email` = 'qianmengqi@campus.edu' WHERE `student_id` = '2026108';
UPDATE `user` SET `name` = '刘宇轩', `email` = 'liuyuxuan@campus.edu' WHERE `student_id` = '2026109';
UPDATE `user` SET `name` = '陈诗涵', `email` = 'chenshihan@campus.edu' WHERE `student_id` = '2026110';
UPDATE `user` SET `name` = '杨浩宇', `email` = 'yanghaoyu@campus.edu' WHERE `student_id` = '2026111';
UPDATE `user` SET `name` = '黄雨萱', `email` = 'huangyuxuan@campus.edu' WHERE `student_id` = '2026112';
UPDATE `user` SET `name` = '冯子涵', `email` = 'fengzihan@campus.edu' WHERE `student_id` = '2026113';
UPDATE `user` SET `name` = '褚佳琪', `email` = 'chujiaqi@campus.edu' WHERE `student_id` = '2026114';

SELECT '用户姓名更新完成' AS result;