-- YOLO目标检测系统数据库初始化脚本
-- 创建时间: 2024
-- 说明: 用于初始化项目所需的数据库和用户

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS yolo_detection 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. 使用数据库
USE yolo_detection;

-- 3. 创建数据库用户（可选，如果使用root用户可跳过）
-- CREATE USER IF NOT EXISTS 'yolo_user'@'localhost' IDENTIFIED BY 'yolo_password';
-- GRANT ALL PRIVILEGES ON yolo_detection.* TO 'yolo_user'@'localhost';
-- FLUSH PRIVILEGES;

-- 4. 创建表结构

-- 训练数据表
CREATE TABLE IF NOT EXISTS training_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    original_file_name VARCHAR(255) COMMENT '原始文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    file_size BIGINT COMMENT '文件大小（字节）',
    file_type VARCHAR(50) COMMENT '文件类型',
    description TEXT COMMENT '描述信息',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    uploader VARCHAR(100) COMMENT '上传者',
    status INT DEFAULT 0 COMMENT '状态（0:正常, 1:已删除）',
    INDEX idx_status (status),
    INDEX idx_upload_time (upload_time),
    INDEX idx_uploader (uploader)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='训练数据表';

-- YOLO模型表
CREATE TABLE IF NOT EXISTS yolo_model (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    model_name VARCHAR(255) NOT NULL COMMENT '模型名称',
    version VARCHAR(50) COMMENT '模型版本',
    model_type VARCHAR(50) COMMENT '模型类型（yolov5, yolov8等）',
    file_path VARCHAR(500) NOT NULL COMMENT '模型文件路径',
    file_size BIGINT COMMENT '文件大小',
    description TEXT COMMENT '描述信息',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    uploader VARCHAR(100) COMMENT '上传者',
    status INT DEFAULT 0 COMMENT '状态（0:可用, 1:已删除）',
    docker_image VARCHAR(255) DEFAULT 'ultralytics/ultralytics:latest' COMMENT '对应的Docker镜像名称',
    INDEX idx_status (status),
    INDEX idx_model_type (model_type),
    INDEX idx_uploader (uploader)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='YOLO模型表';

-- YAML配置表
CREATE TABLE IF NOT EXISTS yaml_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_name VARCHAR(255) NOT NULL COMMENT '配置名称',
    file_path VARCHAR(500) COMMENT '文件路径',
    content TEXT COMMENT '配置内容',
    description TEXT COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    status INT DEFAULT 0 COMMENT '状态（0:正常, 1:已删除）',
    INDEX idx_status (status),
    INDEX idx_config_name (config_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='YAML配置表';

-- 检测任务表
CREATE TABLE IF NOT EXISTS detection_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_name VARCHAR(255) NOT NULL COMMENT '任务名称',
    description TEXT COMMENT '任务描述',
    model_id BIGINT COMMENT '关联的模型ID',
    yaml_config_path VARCHAR(500) COMMENT 'YAML配置文件路径',
    yaml_config_content TEXT COMMENT 'YAML配置内容',
    container_id VARCHAR(100) COMMENT 'Docker容器ID',
    container_name VARCHAR(255) COMMENT 'Docker容器名称',
    docker_image VARCHAR(255) COMMENT '使用的Docker镜像',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '任务状态（PENDING, RUNNING, COMPLETED, FAILED, CANCELLED）',
    result_path VARCHAR(500) COMMENT '结果文件路径',
    result_url VARCHAR(500) COMMENT '结果访问URL',
    error_message TEXT COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    start_time DATETIME COMMENT '开始执行时间',
    end_time DATETIME COMMENT '结束时间',
    creator VARCHAR(100) COMMENT '创建者',
    FOREIGN KEY (model_id) REFERENCES yolo_model(id) ON DELETE SET NULL,
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    INDEX idx_creator (creator),
    INDEX idx_model_id (model_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检测任务表';

-- 任务数据关联表
CREATE TABLE IF NOT EXISTS task_data (
    task_id BIGINT NOT NULL COMMENT '任务ID',
    data_id BIGINT NOT NULL COMMENT '数据ID',
    PRIMARY KEY (task_id, data_id),
    FOREIGN KEY (task_id) REFERENCES detection_task(id) ON DELETE CASCADE,
    FOREIGN KEY (data_id) REFERENCES training_data(id) ON DELETE CASCADE,
    INDEX idx_task_id (task_id),
    INDEX idx_data_id (data_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务数据关联表';

-- 5. 插入初始数据（可选）

-- 插入示例YAML配置
INSERT INTO yaml_config (config_name, content, description, status) VALUES
('default_config', 
'# YOLO默认配置
path: /data
train: images/train
val: images/val
test: images/test

# 类别数量
nc: 80

# 类别名称
names:
  0: person
  1: bicycle
  2: car
  # ... 更多类别
', 
'默认YOLO配置', 
0)
ON DUPLICATE KEY UPDATE config_name=config_name;

-- 显示创建结果
SELECT 'Database yolo_detection initialized successfully!' AS message;
SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = 'yolo_detection';

