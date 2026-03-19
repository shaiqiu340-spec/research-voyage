-- 创建数据库
CREATE DATABASE IF NOT EXISTS research_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE research_db;

-- 用户表
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    employee_no VARCHAR(20),
    gender INT DEFAULT 0,
    email VARCHAR(100),
    phone VARCHAR(20),
    dept_id BIGINT,
    role VARCHAR(20) NOT NULL DEFAULT 'teacher',
    status INT DEFAULT 1,
    avatar VARCHAR(255),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 部门表
DROP TABLE IF EXISTS t_department;
CREATE TABLE t_department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dept_name VARCHAR(100) NOT NULL,
    dept_code VARCHAR(50),
    parent_id BIGINT DEFAULT 0,
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 项目表
DROP TABLE IF EXISTS t_project;
CREATE TABLE t_project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_code VARCHAR(50),
    project_name VARCHAR(200) NOT NULL,
    project_type VARCHAR(50),
    leader_id BIGINT,
    description TEXT,
    start_date DATE,
    end_date DATE,
    budget DECIMAL(15,2) DEFAULT 0,
    used_budget DECIMAL(15,2) DEFAULT 0,
    status INT DEFAULT 0,
    progress INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 项目成员表
DROP TABLE IF EXISTS t_project_member;
CREATE TABLE t_project_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(50),
    join_time DATE,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 审批表
DROP TABLE IF EXISTS t_approval;
CREATE TABLE t_approval (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    approval_no VARCHAR(50),
    applicant_id BIGINT NOT NULL,
    approval_type VARCHAR(50),
    business_id BIGINT,
    title VARCHAR(200),
    content TEXT,
    status INT DEFAULT 0,
    approver_id BIGINT,
    approve_opinion TEXT,
    approve_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 经费支出表
DROP TABLE IF EXISTS t_expense;
CREATE TABLE t_expense (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    expense_item VARCHAR(200),
    expense_amount DECIMAL(15,2),
    expense_date DATE,
    description TEXT,
    invoice_url VARCHAR(255),
    status INT DEFAULT 0,
    applicant_id BIGINT,
    approver_id BIGINT,
    approve_opinion TEXT,
    approve_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 预算表
DROP TABLE IF EXISTS t_budget;
CREATE TABLE t_budget (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    budget_item VARCHAR(200),
    budget_amount DECIMAL(15,2),
    used_amount DECIMAL(15,2) DEFAULT 0,
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 成果表
DROP TABLE IF EXISTS t_achievement;
CREATE TABLE t_achievement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT,
    achievement_name VARCHAR(200),
    achievement_type VARCHAR(50),
    author VARCHAR(200),
    publish_date DATE,
    journal_or_patent VARCHAR(200),
    impact_factor DECIMAL(5,2),
    partition_level VARCHAR(50),
    summary TEXT,
    status INT DEFAULT 0,
    applicant_id BIGINT,
    reviewer_id BIGINT,
    review_opinion TEXT,
    review_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 文档表
DROP TABLE IF EXISTS t_document;
CREATE TABLE t_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT,
    document_name VARCHAR(200),
    document_type VARCHAR(50),
    file_path VARCHAR(255),
    file_size BIGINT,
    version VARCHAR(20),
    description TEXT,
    uploader_id BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 通知表
DROP TABLE IF EXISTS t_notification;
CREATE TABLE t_notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(200),
    content TEXT,
    type VARCHAR(50),
    is_read INT DEFAULT 0,
    related_id BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 插入部门数据
INSERT INTO t_department (dept_name, dept_code, parent_id, sort, status) VALUES
('计算机科学学院', 'CS', 0, 1, 1),
('软件工程系', 'SE', 1, 1, 1),
('人工智能系', 'AI', 1, 2, 1),
('数据科学系', 'DS', 1, 3, 1);

-- 插入管理员账号 (密码：admin123)
-- 注意：BCrypt 加密后的密码每次生成不同，请以 DataInitializer.java 运行时生成的为准
INSERT INTO t_user (username, password, real_name, employee_no, gender, email, phone, dept_id, role, status) VALUES
('admin', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6C8VBDxLZGG6', '系统管理员', 'A001', 1, 'admin@example.com', '13800138000', 1, 'admin', 1);

-- 插入教师账号 (密码：teacher123)
INSERT INTO t_user (username, password, real_name, employee_no, gender, email, phone, dept_id, role, status) VALUES
('teacher1', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6C8VBDxLZGG6', '张三', 'T001', 1, 'zhangsan@example.com', '13800138001', 2, 'teacher', 1),
('teacher2', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6C8VBDxLZGG6', '李四', 'T002', 0, 'lisi@example.com', '13800138002', 3, 'teacher', 1),
('teacher3', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6C8VBDxLZGG6', '王五', 'T003', 1, 'wangwu@example.com', '13800138003', 4, 'teacher', 1);

-- 插入示例项目
INSERT INTO t_project (project_code, project_name, project_type, leader_id, description, start_date, end_date, budget, used_budget, status, progress) VALUES
('P2024001', '人工智能算法研究', '科研项目', 2, '基于深度学习的图像识别算法研究', '2024-01-01', '2024-12-31', 500000.00, 150000.00, 1, 30),
('P2024002', '大数据分析平台', '科研项目', 3, '企业级大数据分析平台开发', '2024-03-01', '2025-02-28', 300000.00, 50000.00, 1, 15);

-- 插入项目成员
INSERT INTO t_project_member (project_id, user_id, role, join_time) VALUES
(1, 2, '负责人', '2024-01-01'),
(1, 3, '成员', '2024-01-15'),
(2, 3, '负责人', '2024-03-01'),
(2, 4, '成员', '2024-03-15');

-- 插入预算
INSERT INTO t_budget (project_id, budget_item, budget_amount, used_amount, description) VALUES
(1, '设备费', 200000.00, 80000.00, '服务器及计算设备'),
(1, '材料费', 100000.00, 30000.00, '实验材料'),
(1, '差旅费', 50000.00, 20000.00, '学术交流差旅'),
(1, '劳务费', 150000.00, 20000.00, '研究生劳务费');

-- 插入经费支出申请
INSERT INTO t_expense (project_id, expense_item, expense_amount, expense_date, description, status, applicant_id) VALUES
(1, '服务器采购', 80000.00, '2024-02-15', '高性能计算服务器', 1, 2),
(1, '实验材料', 30000.00, '2024-03-20', '数据采集设备', 0, 2);

-- 插入成果
INSERT INTO t_achievement (project_id, achievement_name, achievement_type, author, publish_date, journal_or_patent, impact_factor, partition_level, status, applicant_id) VALUES
(1, '基于深度学习的图像识别算法', '论文', '张三, 李四', '2024-06-15', '计算机学报', 3.5, 'SCI一区', 1, 2);

-- 插入审批记录
INSERT INTO t_approval (approval_no, applicant_id, approval_type, business_id, title, content, status, approver_id, approve_opinion, approve_time) VALUES
('AP2024001', 2, 'project', 1, '项目立项申请', '人工智能算法研究项目立项申请', 1, 1, '同意立项', '2024-01-05 10:00:00'),
('AP2024002', 2, 'expense', 1, '服务器采购申请', '采购高性能计算服务器', 1, 1, '同意采购', '2024-02-18 14:30:00');

-- 插入通知
INSERT INTO t_notification (user_id, title, content, type, is_read, related_id) VALUES
(2, '项目审批通过', '您申请的项目"人工智能算法研究"已通过审批', 'approval', 1, 1),
(2, '经费申请审批通过', '您提交的"服务器采购"申请已通过审批', 'approval', 1, 2);

-- ���й��̼�¼��
DROP TABLE IF EXISTS t_research_process;
CREATE TABLE t_research_process (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT,
    title VARCHAR(200),
    content TEXT,
    record_date DATE,
    attachments TEXT,
    status INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
