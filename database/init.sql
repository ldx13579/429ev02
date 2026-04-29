-- 创建数据库
CREATE DATABASE IF NOT EXISTS edu_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE edu_system;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/账号',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(加密)',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `role` VARCHAR(20) NOT NULL COMMENT '角色：STUDENT-学生, TEACHER-教师, ADMIN-管理员',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '电话',
    `gender` VARCHAR(10) COMMENT '性别',
    `department` VARCHAR(100) COMMENT '院系',
    `major` VARCHAR(100) COMMENT '专业(学生)',
    `grade` VARCHAR(20) COMMENT '年级(学生)',
    `title` VARCHAR(50) COMMENT '职称(教师)',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用, 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_username` (`username`),
    INDEX `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 课程表
CREATE TABLE IF NOT EXISTS `course` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    `course_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '课程代码',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `teacher_id` BIGINT COMMENT '授课教师ID',
    `credits` DECIMAL(3,1) NOT NULL COMMENT '学分',
    `total_hours` INT COMMENT '总学时',
    `department` VARCHAR(100) COMMENT '开课院系',
    `max_students` INT DEFAULT 50 COMMENT '最大选课人数',
    `selected_count` INT DEFAULT 0 COMMENT '已选人数',
    `description` TEXT COMMENT '课程描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-开放, 0-关闭',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_course_code` (`course_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 学生选课表
CREATE TABLE IF NOT EXISTS `student_course` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `select_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-已选, 0-已退选',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生选课表';

-- 成绩表
CREATE TABLE IF NOT EXISTS `grade` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '成绩ID',
    `student_course_id` BIGINT NOT NULL COMMENT '选课记录ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `daily_score` DECIMAL(5,2) COMMENT '平时成绩',
    `final_score` DECIMAL(5,2) COMMENT '期末成绩',
    `total_score` DECIMAL(5,2) COMMENT '总评成绩',
    `gpa` DECIMAL(3,2) COMMENT '绩点',
    `is_passed` TINYINT COMMENT '是否及格：1-及格, 0-不及格',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-未录入, 1-已录入, 2-已提交',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_student_course_grade` (`student_id`, `course_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 教室表
CREATE TABLE IF NOT EXISTS `classroom` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '教室ID',
    `room_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '教室编号',
    `room_name` VARCHAR(100) NOT NULL COMMENT '教室名称',
    `building` VARCHAR(100) COMMENT '所在教学楼',
    `capacity` INT NOT NULL COMMENT '容纳人数',
    `type` VARCHAR(50) COMMENT '教室类型：普通教室, 多媒体教室, 实验室等',
    `description` TEXT COMMENT '描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-可用, 0-不可用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_room_code` (`room_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教室表';

-- 排课表
CREATE TABLE IF NOT EXISTS `schedule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '排课ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `classroom_id` BIGINT COMMENT '教室ID',
    `weekday` INT NOT NULL COMMENT '星期几：1-周一, 2-周二, ..., 7-周日',
    `start_section` INT NOT NULL COMMENT '开始节次：1-第1节, 2-第2节等',
    `end_section` INT NOT NULL COMMENT '结束节次',
    `start_week` INT DEFAULT 1 COMMENT '开始周',
    `end_week` INT DEFAULT 16 COMMENT '结束周',
    `semester` VARCHAR(50) COMMENT '学期：如2024-2025-1',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-有效, 0-无效',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_classroom_id` (`classroom_id`),
    INDEX `idx_semester` (`semester`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排课表';

-- 考勤记录表
CREATE TABLE IF NOT EXISTS `attendance` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '考勤ID',
    `schedule_id` BIGINT NOT NULL COMMENT '排课ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `attendance_date` DATE NOT NULL COMMENT '考勤日期',
    `weekday` INT NOT NULL COMMENT '星期几',
    `section` INT NOT NULL COMMENT '节次',
    `status` VARCHAR(20) NOT NULL COMMENT '状态：PRESENT-出勤, ABSENT-缺勤, LATE-迟到, LEAVE-请假',
    `remark` VARCHAR(255) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_attendance_unique` (`schedule_id`, `student_id`, `attendance_date`, `section`),
    INDEX `idx_schedule_id` (`schedule_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_attendance_date` (`attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- 选课时间配置表
CREATE TABLE IF NOT EXISTS `select_course_config` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `semester` VARCHAR(50) NOT NULL COMMENT '学期',
    `start_time` DATETIME NOT NULL COMMENT '选课开始时间',
    `end_time` DATETIME NOT NULL COMMENT '选课结束时间',
    `drop_end_time` DATETIME COMMENT '退课截止时间',
    `description` VARCHAR(255) COMMENT '描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用, 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_semester` (`semester`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课时间配置表';

-- 初始化数据 - 管理员账号 (密码: admin123, 使用BCrypt加密)
INSERT INTO `user` (`username`, `password`, `name`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 'ADMIN', 1);

-- 初始化数据 - 教师账号 (密码: teacher123)
INSERT INTO `user` (`username`, `password`, `name`, `role`, `department`, `title`, `status`) VALUES
('t1001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张教授', 'TEACHER', '计算机学院', '教授', 1),
('t1002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李副教授', 'TEACHER', '计算机学院', '副教授', 1),
('t1003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '王讲师', 'TEACHER', '数学学院', '讲师', 1);

-- 初始化数据 - 学生账号 (密码: student123)
INSERT INTO `user` (`username`, `password`, `name`, `role`, `department`, `major`, `grade`, `gender`, `status`) VALUES
('s2021001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '学生一', 'STUDENT', '计算机学院', '计算机科学与技术', '2021级', '男', 1),
('s2021002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '学生二', 'STUDENT', '计算机学院', '软件工程', '2021级', '女', 1),
('s2022001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '学生三', 'STUDENT', '计算机学院', '计算机科学与技术', '2022级', '男', 1),
('s2022002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '学生四', 'STUDENT', '数学学院', '数学与应用数学', '2022级', '女', 1);

-- 初始化数据 - 教室
INSERT INTO `classroom` (`room_code`, `room_name`, `building`, `capacity`, `type`, `status`) VALUES
('A101', 'A栋101教室', '教学楼A栋', 60, '普通教室', 1),
('A102', 'A栋102教室', '教学楼A栋', 60, '普通教室', 1),
('A201', 'A栋201多媒体教室', '教学楼A栋', 80, '多媒体教室', 1),
('B101', 'B栋101实验室', '教学楼B栋', 40, '实验室', 1),
('C301', 'C栋301机房', '教学楼C栋', 50, '机房', 1);

-- 初始化数据 - 课程
INSERT INTO `course` (`course_code`, `course_name`, `teacher_id`, `credits`, `total_hours`, `department`, `max_students`, `selected_count`, `status`) VALUES
('CS101', '数据结构与算法', 2, 4.0, 64, '计算机学院', 50, 0, 1),
('CS102', 'Java程序设计', 2, 3.5, 56, '计算机学院', 50, 0, 1),
('CS103', '数据库原理', 3, 3.0, 48, '计算机学院', 45, 0, 1),
('MA101', '高等数学', 4, 5.0, 80, '数学学院', 60, 0, 1),
('MA102', '线性代数', 4, 3.0, 48, '数学学院', 60, 0, 1);

-- 初始化数据 - 选课时间配置
INSERT INTO `select_course_config` (`semester`, `start_time`, `end_time`, `drop_end_time`, `description`, `status`) VALUES
('2024-2025-2', '2024-09-01 00:00:00', '2025-08-30 23:59:59', '2025-09-15 23:59:59', '2024-2025学年第二学期选课', 1);
