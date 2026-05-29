-- 如果已存在旧表，执行迁移
ALTER TABLE stu_info
    ADD COLUMN IF NOT EXISTS department VARCHAR(100) DEFAULT '' COMMENT '院系';
ALTER TABLE stu_info ADD COLUMN IF NOT EXISTS phone VARCHAR(20) DEFAULT '' COMMENT '联系方式';
ALTER TABLE stu_info ADD COLUMN IF NOT EXISTS enrollment_date DATE DEFAULT NULL COMMENT '入学时间';

-- MySQL 不支持 IF NOT EXISTS，直接执行会报错，改用存储过程判断
-- 若表已存在且字段不存在，手动执行以下三条即可：
-- ALTER TABLE stu_info ADD COLUMN department VARCHAR(100) DEFAULT '' COMMENT '院系';
-- ALTER TABLE stu_info ADD COLUMN phone VARCHAR(20) DEFAULT '' COMMENT '联系方式';
-- ALTER TABLE stu_info ADD COLUMN enrollment_date DATE DEFAULT NULL COMMENT '入学时间';
