-- =====================================================
-- OAuth2.0 SSO — 授权码存储表
-- 执行: mysql -u root -p iam_db < migration_oauth.sql
-- =====================================================

USE iam_db;

DROP TABLE IF EXISTS `sys_auth_code`;
CREATE TABLE `sys_auth_code` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `code`         VARCHAR(128) NOT NULL                 COMMENT '授权码(UUID)',
    `client_id`    VARCHAR(128) NOT NULL                 COMMENT 'OAuth client_id',
    `redirect_uri` VARCHAR(512) NOT NULL                 COMMENT '回调地址',
    `scope`        VARCHAR(256) DEFAULT ''               COMMENT '逗号/空格分隔的scope',
    `state`        VARCHAR(256) DEFAULT ''               COMMENT '原样透传的state',
    `account_no`   VARCHAR(64)  NOT NULL                 COMMENT '认证通过的biz_account编号',
    `used`         TINYINT      DEFAULT 0                COMMENT '0=未用,1=已使用',
    `expire_time`  DATETIME     NOT NULL                 COMMENT '过期时间(创建+5min)',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_lookup` (`client_id`, `used`, `expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth2.0授权码';
