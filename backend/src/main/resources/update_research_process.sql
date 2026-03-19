USE research_db;

-- 科研过程记录表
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
