DROP DATABASE IF EXISTS student;
CREATE DATABASE student DEFAULT CHARACTER SET utf8mb4;
USE student;

DROP TABLE IF EXISTS stu_test_record;
DROP TABLE IF EXISTS stu_info;

CREATE TABLE stu_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stu_no VARCHAR(30) NOT NULL UNIQUE,
    stu_name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    age INT,
    class_name VARCHAR(50),
    department VARCHAR(100) DEFAULT '' COMMENT '院系',
    phone VARCHAR(20) DEFAULT '' COMMENT '联系方式',
    enrollment_date DATE DEFAULT NULL COMMENT '入学时间',
    height DOUBLE,
    weight DOUBLE,
    score DOUBLE
);

CREATE TABLE stu_test_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stu_no VARCHAR(30) NOT NULL,
    term VARCHAR(30) NOT NULL,
    height DOUBLE,
    weight DOUBLE,
    bmi DOUBLE,
    score_total DOUBLE,
    warning_tag VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_stu_term (stu_no, term)
);

-- 插入 5 条测试学生信息
INSERT INTO stu_info (stu_no, stu_name, gender, age, class_name, department, phone, enrollment_date, height, weight, score)
VALUES
('S2025001', '张三', '男', 18, '1班', '计算机学院', '13800138001', '2024-09-01', 175.5, 68.2, 85.5),
('S2025002', '李四', '女', 17, '1班', '计算机学院', '13800138002', '2024-09-01', 162.3, 52.1, 92.0),
('S2025003', '王五', '男', 18, '2班', '数学学院', '13800138003', '2024-09-01', 180.0, 75.3, 78.5),
('S2025004', '赵六', '女', 17, '2班', '数学学院', '13800138004', '2024-09-01', 158.6, 48.7, 89.5),
('S2025005', '孙七', '男', 18, '1班', '计算机学院', '13800138005', '2024-09-01', 172.8, 65.9, 81.0);

-- 插入 5 条测试记录
INSERT INTO stu_test_record (stu_no, term, height, weight, bmi, score_total, warning_tag)
VALUES
('S2025001', '2024-2025', 175.5, 68.2, 22.1, 88.0, ''),
('S2025002', '2024-2025', 162.3, 52.1, 19.8, 95.0, ''),
('S2025003', '2024-2025', 180.0, 75.3, 23.2, 82.5, ''),
('S2025004', '2024-2025', 158.6, 48.7, 19.3, 91.0, ''),
('S2025005', '2024-2025', 172.8, 65.9, 22.0, 85.5, '');

-- =============================================
-- 用户 / 权限模块
-- =============================================
DROP TABLE IF EXISTS sys_login_log;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT 'ADMIN / TEACHER / STUDENT',
    avatar VARCHAR(255) DEFAULT '',
    status TINYINT DEFAULT 1 COMMENT '1=启用 0=禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE sys_login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    ip VARCHAR(50) DEFAULT '',
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    user_agent VARCHAR(500) DEFAULT '',
    status VARCHAR(10) NOT NULL DEFAULT 'SUCCESS' COMMENT 'SUCCESS / FAIL',
    message VARCHAR(255) DEFAULT ''
);

-- 默认用户(密码都是 123456)
INSERT INTO sys_user (username, password, nickname, role) VALUES
('admin',  '$2a$10$fj5kelyLHIDUCVQ636zRw.4jY1koUnCMxjtTBIu1IdW.T/70gjRQy', '管理员', 'ADMIN'),
('teacher', '$2a$10$fj5kelyLHIDUCVQ636zRw.4jY1koUnCMxjtTBIu1IdW.T/70gjRQy', '张老师', 'TEACHER'),
('student', '$2a$10$fj5kelyLHIDUCVQ636zRw.4jY1koUnCMxjtTBIu1IdW.T/70gjRQy', '李同学', 'STUDENT');
