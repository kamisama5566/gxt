CREATE TABLE IF NOT EXISTS post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    images TEXT COMMENT 'JSON array format',
    spot_id BIGINT COMMENT 'Related spot id',
    spot_name VARCHAR(255),
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    favorite_count INT DEFAULT 0,
    status INT DEFAULT 0 COMMENT '0 normal, 1 hidden',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS post_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_post_like_post_user (post_id, user_id)
);

CREATE TABLE IF NOT EXISTS post_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_post_favorite_post_user (post_id, user_id)
);

CREATE TABLE IF NOT EXISTS post_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    status INT DEFAULT 0 COMMENT '0 pending, 1 approved, 2 rejected',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT 'Reporter id',
    target_type VARCHAR(20) NOT NULL COMMENT 'post or comment',
    target_id BIGINT NOT NULL,
    reason TEXT NOT NULL,
    status INT DEFAULT 0 COMMENT '0 pending, 1 handled, 2 rejected',
    handle_result TEXT COMMENT 'Handle result',
    handle_user_id BIGINT COMMENT 'Handler id',
    handle_time DATETIME COMMENT 'Handle time',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS search_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    keyword VARCHAR(200) NOT NULL COMMENT 'Search keyword',
    user_id BIGINT COMMENT 'User id, nullable for guests',
    create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_keyword_time (keyword, create_time),
    INDEX idx_create_time (create_time)
);
