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

-- 培养方案表
CREATE TABLE IF NOT EXISTS `program` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '培养方案ID',
    `program_name` VARCHAR(100) NOT NULL COMMENT '培养方案名称',
    `major` VARCHAR(100) NOT NULL COMMENT '专业',
    `department` VARCHAR(100) COMMENT '院系',
    `grade` VARCHAR(20) COMMENT '年级',
    `total_credits` DECIMAL(5,1) NOT NULL COMMENT '毕业总学分要求',
    `major_credits` DECIMAL(5,1) COMMENT '专业必修学分要求',
    `elective_credits` DECIMAL(5,1) COMMENT '选修学分要求',
    `general_credits` DECIMAL(5,1) COMMENT '通识教育学分要求',
    `description` TEXT COMMENT '培养方案描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用, 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_major` (`major`),
    INDEX `idx_grade` (`grade`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培养方案表';

-- 培养方案课程关联表
CREATE TABLE IF NOT EXISTS `program_course` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `program_id` BIGINT NOT NULL COMMENT '培养方案ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `course_type` VARCHAR(20) NOT NULL COMMENT '课程类型：MAJOR_REQUIRED-专业必修, MAJOR_ELECTIVE-专业选修, GENERAL-通识教育',
    `semester` VARCHAR(50) COMMENT '建议修读学期',
    `sort_order` INT DEFAULT 0 COMMENT '排序序号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_program_course` (`program_id`, `course_id`),
    INDEX `idx_program_id` (`program_id`),
    INDEX `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培养方案课程关联表';

-- 教学评价表
CREATE TABLE IF NOT EXISTS `evaluation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `semester` VARCHAR(50) NOT NULL COMMENT '学期',
    `score` INT NOT NULL COMMENT '评分：1-5分',
    `content` TEXT COMMENT '反馈意见/评价内容',
    `is_anonymous` TINYINT DEFAULT 1 COMMENT '是否匿名：1-是, 0-否',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-有效, 0-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_student_course_eval` (`student_id`, `course_id`, `semester`),
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_semester` (`semester`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学评价表';

-- 预警消息表
CREATE TABLE IF NOT EXISTS `warning` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预警ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `warning_type` VARCHAR(30) NOT NULL COMMENT '预警类型：GRADE-挂科预警, ATTENDANCE-缺勤预警, CREDIT-学分预警',
    `warning_level` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '预警级别：NORMAL-一般, IMPORTANT-重要, URGENT-紧急',
    `title` VARCHAR(200) NOT NULL COMMENT '预警标题',
    `content` TEXT COMMENT '预警内容',
    `related_course_id` BIGINT COMMENT '关联课程ID',
    `related_value` VARCHAR(50) COMMENT '相关数值（如：挂科次数、缺勤次数等）',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：1-是, 0-否',
    `read_time` DATETIME COMMENT '阅读时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-有效, 0-已处理/取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_warning_type` (`warning_type`),
    INDEX `idx_is_read` (`is_read`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警消息表';

-- 初始化数据 - 培养方案
INSERT INTO `program` (`program_name`, `major`, `department`, `grade`, `total_credits`, `major_credits`, `elective_credits`, `general_credits`, `description`, `status`) VALUES
('计算机科学与技术专业培养方案', '计算机科学与技术', '计算机学院', '2021级', 140.0, 60.0, 30.0, 50.0, '2021级计算机科学与技术专业本科培养方案', 1),
('软件工程专业培养方案', '软件工程', '计算机学院', '2021级', 140.0, 55.0, 35.0, 50.0, '2021级软件工程专业本科培养方案', 1);

-- 初始化数据 - 培养方案课程关联
INSERT INTO `program_course` (`program_id`, `course_id`, `course_type`, `semester`, `sort_order`) VALUES
(1, 1, 'MAJOR_REQUIRED', '第1学期', 1),
(1, 2, 'MAJOR_REQUIRED', '第2学期', 2),
(1, 3, 'MAJOR_ELECTIVE', '第3学期', 3),
(1, 4, 'GENERAL', '第1学期', 4),
(1, 5, 'GENERAL', '第1学期', 5),
(2, 1, 'MAJOR_REQUIRED', '第1学期', 1),
(2, 2, 'MAJOR_REQUIRED', '第2学期', 2),
(2, 3, 'MAJOR_REQUIRED', '第3学期', 3);

-- 作业表
CREATE TABLE IF NOT EXISTS `homework` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '作业ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `title` VARCHAR(200) NOT NULL COMMENT '作业标题',
    `content` TEXT COMMENT '作业内容',
    `publish_time` DATETIME NOT NULL COMMENT '发布时间',
    `deadline` DATETIME NOT NULL COMMENT '截止时间',
    `total_score` DECIMAL(5,2) DEFAULT 100.00 COMMENT '总分',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-已发布, 0-已撤销',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表';

-- 作业提交表
CREATE TABLE IF NOT EXISTS `homework_submit` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提交记录ID',
    `homework_id` BIGINT NOT NULL COMMENT '作业ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `submit_content` TEXT COMMENT '提交内容',
    `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `is_late` TINYINT DEFAULT 0 COMMENT '是否迟交：1-是, 0-否',
    `score` DECIMAL(5,2) COMMENT '得分',
    `feedback` TEXT COMMENT '教师评语',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-已提交, 0-已撤回',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_homework_student` (`homework_id`, `student_id`),
    INDEX `idx_homework_id` (`homework_id`),
    INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';

-- 期中成绩表
CREATE TABLE IF NOT EXISTS `midterm_grade` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '期中成绩ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `score` DECIMAL(5,2) COMMENT '期中成绩',
    `rank` INT COMMENT '班级排名',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-未录入, 1-已录入, 2-已提交',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='期中成绩表';

-- 学生标签表
CREATE TABLE IF NOT EXISTS `student_tag` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT COMMENT '课程ID（可为空，表示全局标签）',
    `tag_code` VARCHAR(50) NOT NULL COMMENT '标签代码：CONTINUOUS_ABSENT-连续缺课, LATE_HOMEWORK-迟交作业, LOW_SCORE-低分预警',
    `tag_name` VARCHAR(100) NOT NULL COMMENT '标签名称',
    `tag_level` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '标签级别：NORMAL-一般, IMPORTANT-重要, URGENT-紧急',
    `description` TEXT COMMENT '标签描述',
    `related_value` VARCHAR(50) COMMENT '相关数值',
    `is_active` TINYINT DEFAULT 1 COMMENT '是否有效：1-有效, 0-已解除',
    `is_notified` TINYINT DEFAULT 0 COMMENT '是否已通知教师：1-是, 0-否',
    `start_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '标签生效时间',
    `end_time` DATETIME COMMENT '标签解除时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_tag_code` (`tag_code`),
    INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生标签表';

-- 补考场次表
CREATE TABLE IF NOT EXISTS `makeup_exam` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '补考ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `classroom_id` BIGINT COMMENT '教室ID',
    `exam_date` DATE COMMENT '补考日期',
    `start_section` INT COMMENT '开始节次',
    `end_section` INT COMMENT '结束节次',
    `total_students` INT DEFAULT 0 COMMENT '补考总人数',
    `batch_number` INT DEFAULT 1 COMMENT '批次号（拆分时使用）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-已安排, 0-已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_classroom_id` (`classroom_id`),
    INDEX `idx_exam_date` (`exam_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='补考场次表';

-- 补考学生关联表
CREATE TABLE IF NOT EXISTS `makeup_exam_student` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `makeup_exam_id` BIGINT NOT NULL COMMENT '补考ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `original_score` DECIMAL(5,2) COMMENT '原成绩',
    `makeup_score` DECIMAL(5,2) COMMENT '补考成绩',
    `is_passed` TINYINT COMMENT '补考是否通过',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-有效, 0-已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_makeup_student` (`makeup_exam_id`, `student_id`),
    INDEX `idx_makeup_exam_id` (`makeup_exam_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='补考学生关联表';

-- 调课申请表
CREATE TABLE IF NOT EXISTS `course_swap_apply` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    `original_schedule_id` BIGINT NOT NULL COMMENT '原排课ID',
    `teacher_id` BIGINT NOT NULL COMMENT '申请教师ID',
    `target_weekday` INT NOT NULL COMMENT '目标星期几',
    `target_start_section` INT NOT NULL COMMENT '目标开始节次',
    `target_end_section` INT NOT NULL COMMENT '目标结束节次',
    `target_classroom_id` BIGINT COMMENT '目标教室ID',
    `start_week` INT NOT NULL DEFAULT 1 COMMENT '生效开始周次',
    `end_week` INT NOT NULL DEFAULT 20 COMMENT '生效结束周次',
    `reason` TEXT NOT NULL COMMENT '调课原因',
    `applicant_id` BIGINT COMMENT '申请人ID（教学秘书或教师）',
    `reviewer_id` BIGINT COMMENT '审核人ID（教学秘书）',
    `review_comment` TEXT COMMENT '审核意见',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-待审核, 1-已通过, 2-已拒绝, 3-已撤销',
    `apply_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `review_time` DATETIME COMMENT '审核时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_original_schedule_id` (`original_schedule_id`),
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调课申请表';

-- 排课例外表（存储临时调课记录，不覆盖原排课）
CREATE TABLE IF NOT EXISTS `schedule_exception` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '例外记录ID',
    `original_schedule_id` BIGINT NOT NULL COMMENT '原排课ID',
    `course_swap_apply_id` BIGINT COMMENT '关联调课申请ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `classroom_id` BIGINT NOT NULL COMMENT '教室ID',
    `weekday` INT NOT NULL COMMENT '星期几',
    `start_section` INT NOT NULL COMMENT '开始节次',
    `end_section` INT NOT NULL COMMENT '结束节次',
    `start_week` INT NOT NULL COMMENT '生效开始周次',
    `end_week` INT NOT NULL COMMENT '生效结束周次',
    `exception_type` VARCHAR(20) NOT NULL DEFAULT 'SWAP' COMMENT '例外类型：SWAP-调课, CANCEL-停课',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-有效, 0-已撤销',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_original_schedule_id` (`original_schedule_id`),
    INDEX `idx_course_swap_apply_id` (`course_swap_apply_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_weekday` (`weekday`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排课例外表';

-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    `teacher_id` BIGINT NOT NULL COMMENT '接收教师ID',
    `student_id` BIGINT COMMENT '关联学生ID',
    `course_id` BIGINT COMMENT '关联课程ID',
    `student_tag_id` BIGINT COMMENT '关联学生标签ID',
    `notification_type` VARCHAR(30) NOT NULL COMMENT '通知类型：TAG-标签通知, COURSE_SWAP-调课通知, SYSTEM-系统通知',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `tag_code` VARCHAR(50) COMMENT '标签代码（标签通知专用）',
    `tag_name` VARCHAR(100) COMMENT '标签名称（标签通知专用）',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：1-是, 0-否',
    `read_time` DATETIME COMMENT '阅读时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-有效, 0-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_is_read` (`is_read`),
    INDEX `idx_notification_type` (`notification_type`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- 初始化数据 - 作业示例
INSERT INTO `homework` (`course_id`, `teacher_id`, `title`, `content`, `publish_time`, `deadline`, `total_score`) VALUES
(1, 2, '数据结构第一次作业', '请完成第一章课后习题', NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 100.00),
(1, 2, '数据结构第二次作业', '请完成第二章课后习题', NOW(), DATE_ADD(NOW(), INTERVAL 14 DAY), 100.00);

-- 初始化数据 - 作业提交示例
INSERT INTO `homework_submit` (`homework_id`, `student_id`, `submit_content`, `submit_time`, `is_late`, `score`) VALUES
(1, 5, '已完成所有习题', NOW(), 0, 85.50),
(1, 6, '已完成', DATE_ADD(NOW(), INTERVAL 2 DAY), 1, 70.00);

-- 初始化数据 - 期中成绩示例
INSERT INTO `midterm_grade` (`student_id`, `course_id`, `score`, `rank`, `status`) VALUES
(5, 1, 55.00, 45, 2),
(6, 1, 45.00, 48, 2),
(7, 1, 90.00, 5, 2);

-- 初始化数据 - 教学秘书用户
INSERT INTO `user` (`username`, `password`, `name`, `role`, `department`, `status`) VALUES
('sec1001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '王秘书', 'SECRETARY', '计算机学院', 1);
