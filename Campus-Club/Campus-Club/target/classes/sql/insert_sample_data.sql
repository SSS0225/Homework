-- 插入普通用户数据（使用INSERT INTO ... SELECT ... WHERE NOT EXISTS语法避免重复）
INSERT INTO `users` (`username`, `password`, `name`, `email`, `phone`, `student_id`, `role`) 
SELECT 'user1', '$2a$10$7cGJQV5wQ3yJQ4Q5wQ6yJQ7cGJQV5wQ3yJQ4Q5wQ6yJQ7', '张三', 'zhangsan@campusclub.com', '13800138001', '20240001', 'MEMBER'
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE `username` = 'user1');

INSERT INTO `users` (`username`, `password`, `name`, `email`, `phone`, `student_id`, `role`) 
SELECT 'user2', '$2a$10$7cGJQV5wQ3yJQ4Q5wQ6yJQ7cGJQV5wQ3yJQ4Q5wQ6yJQ7', '李四', 'lisi@campusclub.com', '13800138002', '20240002', 'MEMBER'
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE `username` = 'user2');

INSERT INTO `users` (`username`, `password`, `name`, `email`, `phone`, `student_id`, `role`) 
SELECT 'user3', '$2a$10$7cGJQV5wQ3yJQ4Q5wQ6yJQ7cGJQV5wQ3yJQ4Q5wQ6yJQ7', '王五', 'wangwu@campusclub.com', '13800138003', '20240003', 'MEMBER'
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE `username` = 'user3');

INSERT INTO `users` (`username`, `password`, `name`, `email`, `phone`, `student_id`, `role`) 
SELECT 'user4', '$2a$10$7cGJQV5wQ3yJQ4Q5wQ6yJQ7cGJQV5wQ3yJQ4Q5wQ6yJQ7', '赵六', 'zhaoliu@campusclub.com', '13800138004', '20240004', 'MEMBER'
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE `username` = 'user4');

INSERT INTO `users` (`username`, `password`, `name`, `email`, `phone`, `student_id`, `role`) 
SELECT 'user5', '$2a$10$7cGJQV5wQ3yJQ4Q5wQ6yJQ7cGJQV5wQ3yJQ4Q5wQ6yJQ7', '孙七', 'sunqi@campusclub.com', '13800138005', '20240005', 'MEMBER'
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE `username` = 'user5');

-- 插入社团数据（使用INSERT INTO ... SELECT ... WHERE NOT EXISTS语法避免重复）
INSERT INTO `club` (`name`, `description`, `category`, `logo`, `contact_email`, `contact_phone`) 
SELECT '计算机协会', '致力于推广计算机技术，组织编程竞赛和技术分享活动', '学术科技', 'https://example.com/club1-logo.png', 'cs@campusclub.com', '13800138010'
WHERE NOT EXISTS (SELECT 1 FROM `club` WHERE `name` = '计算机协会');

INSERT INTO `club` (`name`, `description`, `category`, `logo`, `contact_email`, `contact_phone`) 
SELECT '足球协会', '热爱足球运动，组织日常训练和比赛活动', '文化体育', 'https://example.com/club2-logo.png', 'football@campusclub.com', '13800138011'
WHERE NOT EXISTS (SELECT 1 FROM `club` WHERE `name` = '足球协会');

INSERT INTO `club` (`name`, `description`, `category`, `logo`, `contact_email`, `contact_phone`) 
SELECT '志愿者协会', '组织各类志愿服务活动，传递爱心和温暖', '公益服务', 'https://example.com/club3-logo.png', 'volunteer@campusclub.com', '13800138012'
WHERE NOT EXISTS (SELECT 1 FROM `club` WHERE `name` = '志愿者协会');

INSERT INTO `club` (`name`, `description`, `category`, `logo`, `contact_email`, `contact_phone`) 
SELECT '摄影协会', '交流摄影技巧，记录校园生活美好瞬间', '兴趣爱好', 'https://example.com/club4-logo.png', 'photography@campusclub.com', '13800138013'
WHERE NOT EXISTS (SELECT 1 FROM `club` WHERE `name` = '摄影协会');

INSERT INTO `club` (`name`, `description`, `category`, `logo`, `contact_email`, `contact_phone`) 
SELECT '创业协会', '提供创业资源和平台，培养创新创业能力', '创业实践', 'https://example.com/club5-logo.png', 'startup@campusclub.com', '13800138014'
WHERE NOT EXISTS (SELECT 1 FROM `club` WHERE `name` = '创业协会');

-- 插入社团成员数据（使用INSERT INTO ... SELECT ... WHERE NOT EXISTS语法避免重复）
INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'PRESIDENT', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '计算机协会' AND u.`username` = 'user2'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'VICE_PRESIDENT', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '计算机协会' AND u.`username` = 'user3'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'MEMBER', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '计算机协会' AND u.`username` = 'user4'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'PRESIDENT', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '足球协会' AND u.`username` = 'user5'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'MEMBER', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '足球协会' AND u.`username` = 'user2'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'PRESIDENT', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '志愿者协会' AND u.`username` = 'user3'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'PRESIDENT', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '摄影协会' AND u.`username` = 'user4'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

INSERT INTO `club_member` (`club_id`, `user_id`, `role`, `status`) 
SELECT c.id, u.id, 'PRESIDENT', 'ACTIVE'
FROM `club` c, `users` u
WHERE c.`name` = '创业协会' AND u.`username` = 'user5'
  AND NOT EXISTS (SELECT 1 FROM `club_member` WHERE `club_id` = c.id AND `user_id` = u.id);

-- 插入活动数据（使用INSERT INTO ... SELECT ... WHERE NOT EXISTS语法避免重复）
INSERT INTO `activity` (`club_id`, `title`, `description`, `start_time`, `end_time`, `location`, `max_participants`, `current_participants`, `status`) 
SELECT c.id, '编程竞赛', '校园编程竞赛，展示编程技能', '2024-10-15 14:00:00', '2024-10-15 18:00:00', '图书馆报告厅', 100, 85, 'PUBLISHED'
FROM `club` c
WHERE c.`name` = '计算机协会'
  AND NOT EXISTS (SELECT 1 FROM `activity` WHERE `club_id` = c.id AND `title` = '编程竞赛');

INSERT INTO `activity` (`club_id`, `title`, `description`, `start_time`, `end_time`, `location`, `max_participants`, `current_participants`, `status`) 
SELECT c.id, '技术分享会', '邀请行业专家分享最新技术动态', '2024-10-20 19:00:00', '2024-10-20 21:00:00', '教学楼A301', 50, 42, 'PUBLISHED'
FROM `club` c
WHERE c.`name` = '计算机协会'
  AND NOT EXISTS (SELECT 1 FROM `activity` WHERE `club_id` = c.id AND `title` = '技术分享会');

INSERT INTO `activity` (`club_id`, `title`, `description`, `start_time`, `end_time`, `location`, `max_participants`, `current_participants`, `status`) 
SELECT c.id, '足球友谊赛', '与邻校进行足球友谊赛', '2024-10-16 15:00:00', '2024-10-16 17:00:00', '学校足球场', 22, 22, 'ONGOING'
FROM `club` c
WHERE c.`name` = '足球协会'
  AND NOT EXISTS (SELECT 1 FROM `activity` WHERE `club_id` = c.id AND `title` = '足球友谊赛');

INSERT INTO `activity` (`club_id`, `title`, `description`, `start_time`, `end_time`, `location`, `max_participants`, `current_participants`, `status`) 
SELECT c.id, '社区服务', '前往社区开展志愿服务活动', '2024-10-17 09:00:00', '2024-10-17 11:30:00', '阳光社区', 30, 28, 'COMPLETED'
FROM `club` c
WHERE c.`name` = '志愿者协会'
  AND NOT EXISTS (SELECT 1 FROM `activity` WHERE `club_id` = c.id AND `title` = '社区服务');

INSERT INTO `activity` (`club_id`, `title`, `description`, `start_time`, `end_time`, `location`, `max_participants`, `current_participants`, `status`) 
SELECT c.id, '摄影展', '展示协会成员优秀摄影作品', '2024-10-22 10:00:00', '2024-10-24 16:00:00', '艺术楼展厅', 200, 150, 'PUBLISHED'
FROM `club` c
WHERE c.`name` = '摄影协会'
  AND NOT EXISTS (SELECT 1 FROM `activity` WHERE `club_id` = c.id AND `title` = '摄影展');

INSERT INTO `activity` (`club_id`, `title`, `description`, `start_time`, `end_time`, `location`, `max_participants`, `current_participants`, `status`) 
SELECT c.id, '创业讲座', '创业经验分享与指导', '2024-10-25 18:30:00', '2024-10-25 20:30:00', '学术中心', 80, 75, 'PUBLISHED'
FROM `club` c
WHERE c.`name` = '创业协会'
  AND NOT EXISTS (SELECT 1 FROM `activity` WHERE `club_id` = c.id AND `title` = '创业讲座');

-- 插入活动参与者数据（使用INSERT INTO ... SELECT ... WHERE NOT EXISTS语法避免重复）
INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '编程竞赛' AND u.`username` = 'user2'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '编程竞赛' AND u.`username` = 'user3'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '编程竞赛' AND u.`username` = 'user4'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '技术分享会' AND u.`username` = 'user2'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '技术分享会' AND u.`username` = 'user5'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'ATTENDED'
FROM `activity` a, `users` u
WHERE a.`title` = '足球友谊赛' AND u.`username` = 'user5'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'ATTENDED'
FROM `activity` a, `users` u
WHERE a.`title` = '足球友谊赛' AND u.`username` = 'user2'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'ATTENDED'
FROM `activity` a, `users` u
WHERE a.`title` = '社区服务' AND u.`username` = 'user3'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'ATTENDED'
FROM `activity` a, `users` u
WHERE a.`title` = '社区服务' AND u.`username` = 'user4'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '摄影展' AND u.`username` = 'user4'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '创业讲座' AND u.`username` = 'user5'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);

INSERT INTO `activity_participant` (`activity_id`, `user_id`, `status`) 
SELECT a.id, u.id, 'JOINED'
FROM `activity` a, `users` u
WHERE a.`title` = '创业讲座' AND u.`username` = 'user2'
  AND NOT EXISTS (SELECT 1 FROM `activity_participant` WHERE `activity_id` = a.id AND `user_id` = u.id);