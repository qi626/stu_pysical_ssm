-- ============================================================
-- 体测成绩录入模块
-- Migration: test_score + operation_log
-- ============================================================

-- 1. 体测成绩表
CREATE TABLE IF NOT EXISTS test_score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stu_no VARCHAR(50) NOT NULL COMMENT '学号',
    item_code VARCHAR(50) NOT NULL COMMENT '测试项目编码',
    test_value DOUBLE COMMENT '测试值',
    score DOUBLE COMMENT '得分（根据评分标准自动计算）',
    grade_label VARCHAR(20) DEFAULT '' COMMENT '等级：优秀/良好/及格/不及格',
    test_term VARCHAR(50) NOT NULL COMMENT '测试学期/批次',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常 0作废',
    operator VARCHAR(100) COMMENT '录入人',
    remark VARCHAR(500) DEFAULT '' COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_stu_item_term (stu_no, item_code, test_term),
    KEY idx_stu_no (stu_no),
    KEY idx_item_code (item_code),
    KEY idx_test_term (test_term)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体测成绩';

-- 2. 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator VARCHAR(100) COMMENT '操作人',
    action_type VARCHAR(50) NOT NULL COMMENT '操作类型：INSERT/UPDATE/DELETE/IMPORT/EXPORT',
    target_type VARCHAR(50) NOT NULL COMMENT '操作对象类型：TEST_SCORE/STUDENT/TEST_ITEM',
    target_id VARCHAR(200) COMMENT '操作对象标识',
    detail VARCHAR(1000) DEFAULT '' COMMENT '操作详情',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_target (target_type, target_id),
    KEY idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';
