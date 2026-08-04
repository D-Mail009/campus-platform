-- ============================================================
-- 更新测试用户数据 - 将测试用户名改为正常人名
-- ============================================================

-- 更新异常用户名
UPDATE `user` SET `name` = '林雨萱', `department` = '经济管理学院' WHERE `student_id` = '2026003';
UPDATE `user` SET `name` = '周子涵', `department` = '机械工程学院' WHERE `student_id` = '2026004';
UPDATE `user` SET `name` = '韩珅', `department` = '人工智能学院' WHERE `student_id` = '2026005';

-- 更新测试用户名
UPDATE `user` SET `name` = '李明', `department` = '计算机学院', `email` = 'liming@campus.edu' WHERE `student_id` = 'PERF_TEST_USER';
UPDATE `user` SET `name` = '王芳', `department` = '计算机学院', `email` = 'wangfang@campus.edu' WHERE `student_id` = 'WEAK_PASS_USER';
UPDATE `user` SET `name` = '张伟', `department` = '计算机学院', `email` = 'zhangwei@campus.edu' WHERE `student_id` = 'INVALID_PHONE_USER';

-- 更新数字结尾的用户名
UPDATE `user` SET `name` = '刘浩', `department` = '计算机学院', `email` = 'liuhao@campus.edu' WHERE `student_id` = '2026100';
UPDATE `user` SET `name` = '陈思', `department` = '电子工程学院', `email` = 'chensi@campus.edu' WHERE `student_id` = '2026101';
UPDATE `user` SET `name` = '杨洋', `department` = '外国语学院', `email` = 'yangyang@campus.edu' WHERE `student_id` = '2026102';
UPDATE `user` SET `name` = '赵磊', `department` = '数学学院', `email` = 'zhaolei@campus.edu' WHERE `student_id` = '2026103';
UPDATE `user` SET `name` = '孙悦', `department` = '艺术学院', `email` = 'sunyue@campus.edu' WHERE `student_id` = '2026104';
UPDATE `user` SET `name` = '周杰', `department` = '物理学院', `email` = 'zhoujie@campus.edu' WHERE `student_id` = '2026105';
UPDATE `user` SET `name` = '吴敏', `department` = '化学学院', `email` = 'wumin@campus.edu' WHERE `student_id` = '2026106';
UPDATE `user` SET `name` = '郑婷', `department` = '生物学院', `email` = 'zhengting@campus.edu' WHERE `student_id` = '2026107';
UPDATE `user` SET `name` = '黄鹏', `department` = '商学院', `email` = 'huangpeng@campus.edu' WHERE `student_id` = '2026108';
UPDATE `user` SET `name` = '林涛', `department` = '法学院', `email` = 'linta@campus.edu' WHERE `student_id` = '2026109';
UPDATE `user` SET `name` = '何欣', `department` = '新闻学院', `email` = 'hexin@campus.edu' WHERE `student_id` = '2026110';
UPDATE `user` SET `name` = '罗强', `department` = '历史学院', `email` = 'luoqiang@campus.edu' WHERE `student_id` = '2026111';
UPDATE `user` SET `name` = '梁婷', `department` = '哲学学院', `email` = 'liangting@campus.edu' WHERE `student_id` = '2026112';
UPDATE `user` SET `name` = '谢军', `department` = '文学院', `email` = 'xiejun@campus.edu' WHERE `student_id` = '2026113';
UPDATE `user` SET `name` = '宋燕', `department` = '教育学院', `email` = 'songyan@campus.edu' WHERE `student_id` = '2026114';

-- 更新其他异常用户
UPDATE `user` SET `name` = '管理员', `department` = '信息中心' WHERE `student_id` = 'adminn';
UPDATE `user` SET `name` = '系统管理员', `department` = '信息中心' WHERE `student_id` = 'admin2024';

SELECT '用户数据更新完成' AS result;