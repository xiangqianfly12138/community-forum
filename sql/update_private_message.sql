-- =============================================
-- 更新私信消息表，添加删除和撤回字段
-- =============================================

USE `community_forum`;

-- 如果表不存在，先创建表
CREATE TABLE IF NOT EXISTS `private_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `from_user_id` BIGINT NOT NULL COMMENT '发送者ID',
    `to_user_id` BIGINT NOT NULL COMMENT '接收者ID',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-未删除 1-已删除',
    `is_recalled` TINYINT DEFAULT 0 COMMENT '是否撤回：0-未撤回 1-已撤回',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_from_user` (`from_user_id`),
    KEY `idx_to_user` (`to_user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='私信消息表';

-- 如果表已存在，添加新字段（使用存储过程来检查列是否存在）
DELIMITER $$

DROP PROCEDURE IF EXISTS `add_column_if_not_exists`$$

CREATE PROCEDURE `add_column_if_not_exists`(
    IN table_name VARCHAR(255),
    IN column_name VARCHAR(255),
    IN column_definition TEXT
)
BEGIN
    DECLARE column_exists INT DEFAULT 0;
    
    SELECT COUNT(*) INTO column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name
      AND COLUMN_NAME = column_name;
    
    IF column_exists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', table_name, '` ADD COLUMN `', column_name, '` ', column_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$

DELIMITER ;

-- 添加 is_deleted 字段
CALL add_column_if_not_exists('private_message', 'is_deleted', 'TINYINT DEFAULT 0 COMMENT ''是否删除：0-未删除 1-已删除'' AFTER `is_read`');

-- 添加 is_recalled 字段
CALL add_column_if_not_exists('private_message', 'is_recalled', 'TINYINT DEFAULT 0 COMMENT ''是否撤回：0-未撤回 1-已撤回'' AFTER `is_deleted`');

-- 删除临时存储过程
DROP PROCEDURE IF EXISTS `add_column_if_not_exists`;

