-- 论坛功能数据库表

-- 动态表
CREATE TABLE IF NOT EXISTS post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    images TEXT COMMENT 'JSON数组格式',
    spot_id BIGINT COMMENT '关联的景点ID',
    spot_name VARCHAR(255),
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    favorite_count INT DEFAULT 0,
    status INT DEFAULT 0 COMMENT '0: 正常, 1: 已隐藏',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 动态点赞表
CREATE TABLE IF NOT EXISTS post_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_post_user (post_id, user_id)
);

-- 动态收藏表
CREATE TABLE IF NOT EXISTS post_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_post_user (post_id, user_id)
);

-- 动态评论表
CREATE TABLE IF NOT EXISTS post_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    status INT DEFAULT 0 COMMENT '0: 待审核, 1: 已通过, 2: 已拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 举报表
CREATE TABLE IF NOT EXISTS report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '举报者ID',
    target_type VARCHAR(20) NOT NULL COMMENT 'post 或 comment',
    target_id BIGINT NOT NULL,
    reason TEXT NOT NULL,
    status INT DEFAULT 0 COMMENT '0: 待处理, 1: 已处理, 2: 已驳回',
    handle_result TEXT COMMENT '处理结果',
    handle_user_id BIGINT COMMENT '处理人ID',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 搜索日志表（驱动实时热搜）
CREATE TABLE IF NOT EXISTS search_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    keyword VARCHAR(200) NOT NULL COMMENT '搜索关键词',
    user_id BIGINT COMMENT '搜索用户ID，游客为NULL',
    create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_keyword_time (keyword, create_time),
    INDEX idx_create_time (create_time)
);
