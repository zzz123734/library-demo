-- 图书借阅 Demo 数据库脚本
-- 知识点：基本 SQL、索引设计、InnoDB 事务（借阅时库存+记录需原子性）

CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARACTER SET utf8mb4;
USE library_db;

-- 图书表
CREATE TABLE IF NOT EXISTS book (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(128) NOT NULL COMMENT '书名',
    author      VARCHAR(64)  NOT NULL COMMENT '作者',
    stock       INT          NOT NULL DEFAULT 0 COMMENT '可借库存',
    borrow_count INT         NOT NULL DEFAULT 0 COMMENT '累计借阅次数（用于 Redis ZSet 排行对照）',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- 索引：按书名查询时常用
    INDEX idx_book_title (title)
) ENGINE=InnoDB COMMENT='图书';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL COMMENT '用户ID',
    book_id     BIGINT       NOT NULL COMMENT '图书ID',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1=借阅中 2=已归还',
    borrow_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    return_time DATETIME     NULL,
  -- 联合索引：查询某用户的借阅历史
    INDEX idx_user_book (user_id, book_id),
    INDEX idx_book_id (book_id)
) ENGINE=InnoDB COMMENT='借阅记录';

-- 初始化数据（IGNORE 避免 Docker 重复初始化时报错）
INSERT IGNORE INTO book (id, title, author, stock, borrow_count) VALUES
(1, 'Spring Boot 实战', '张三', 10, 0),
(2, 'Redis 设计与实现', '李四', 5, 0),
(3, 'RocketMQ 技术内幕', '王五', 3, 0);
