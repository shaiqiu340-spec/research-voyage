USE research_db;

ALTER TABLE t_achievement 
ADD COLUMN IF NOT EXISTS attachment VARCHAR(255) COMMENT '附件路径',
ADD COLUMN IF NOT EXISTS is_public BOOLEAN DEFAULT FALSE COMMENT '是否公开';

-- 更新现有数据
UPDATE t_achievement SET is_public = FALSE WHERE is_public IS NULL;
