-- ============================================================
-- 体测项目管理模块（测试项维护）
-- Migration: test_item + test_item_standard
-- ============================================================

-- 1. 体测项目表
CREATE TABLE IF NOT EXISTS test_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编码',
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    category VARCHAR(50) DEFAULT '' COMMENT '分类：身体形态/身体机能/身体素质',
    unit VARCHAR(20) DEFAULT '' COMMENT '单位：cm/kg/ml/s/次',
    gender VARCHAR(10) DEFAULT '通用' COMMENT '适用性别：男/女/通用',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    description VARCHAR(500) DEFAULT '' COMMENT '描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体测项目';

-- 2. 评分标准表
CREATE TABLE IF NOT EXISTS test_item_standard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(50) NOT NULL COMMENT '关联项目编码',
    gender VARCHAR(10) NOT NULL COMMENT '性别：男/女',
    min_value DOUBLE COMMENT '下限（含）',
    max_value DOUBLE COMMENT '上限（不含）',
    score DOUBLE NOT NULL COMMENT '分值',
    grade_label VARCHAR(20) DEFAULT '' COMMENT '等级：优秀/良好/及格/不及格',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体测项目评分标准';

-- 3. 初始测试项数据
INSERT INTO test_item (item_code, item_name, category, unit, gender, sort_order, status) VALUES
('bmi', '身高体重/BMI', '身体形态', '', '通用', 1, 1),
('vital_capacity', '肺活量', '身体机能', 'ml', '通用', 2, 1),
('50m', '50米跑', '身体素质', 's', '通用', 3, 1),
('standing_jump', '立定跳远', '身体素质', 'cm', '通用', 4, 1),
('endurance_run', '耐力跑', '身体素质', 's', '通用', 5, 1),
('sit_up', '仰卧起坐', '身体素质', '次', '女', 6, 1),
('pull_up', '引体向上', '身体素质', '次', '男', 7, 1),
('forward_bend', '坐位体前屈', '身体素质', 'cm', '通用', 8, 1);
