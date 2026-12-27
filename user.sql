-- ==========================================
-- FRAME 游戏网站用户登录系统
-- ==========================================

-- 用户表
CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                        `username` VARCHAR(50) NOT NULL COMMENT '用户名',
                        `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt加密后的密码',
                        `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
                        `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
