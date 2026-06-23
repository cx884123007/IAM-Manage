-- =====================================================
-- Scope映射功能 DDL + 种子数据 + 权限
-- 执行: mysql -u root -p < migration_scope.sql
-- =====================================================

USE iam_db;

-- 1. 建表
DROP TABLE IF EXISTS `sys_scope_mapping`;
CREATE TABLE `sys_scope_mapping` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `scope_code`    VARCHAR(64)  NOT NULL    COMMENT 'Scope编码',
    `display_name`  VARCHAR(64)  NOT NULL    COMMENT '显示名称',
    `field_mapping` JSON         NOT NULL    COMMENT '字段映射JSON数组',
    `description`   VARCHAR(256) DEFAULT ''  COMMENT '描述说明',
    `status`        TINYINT      DEFAULT 1   COMMENT '状态: 1=启用, 0=禁用',
    `deleted`       TINYINT      DEFAULT 0   COMMENT '逻辑删除',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_scope_code` (`scope_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Scope字段映射配置';

-- 2. 种子数据
INSERT INTO `sys_scope_mapping` (`scope_code`, `display_name`, `field_mapping`, `description`, `status`) VALUES
('openid',  'OpenID',    '["id","accountNo"]',               '账号唯一标识，默认最小范围', 1),
('profile', '个人资料',  '["name","description"]',            '账号基本资料', 1),
('email',   '邮箱',      '["email"]',                         '账号邮箱', 1),
('phone',   '手机号',    '["phone"]',                         '账号手机号', 1),
('dept',    '部门信息',  '["deptId","deptName"]',             '所属部门', 1);

-- 3. 权限菜单（需先有"系统集成"父菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `type`, `path`, `component`, `icon`, `permission_code`, `sort`, `visible`, `status`)
SELECT id, 'Scope映射', 'menu', '/integration/scope', 'integration/scope/index', 'Connection', 'integration:scope:list', 3, 1, 1
FROM `sys_permission` WHERE `name` = '系统集成' AND `type` = 'menu' AND `deleted` = 0;

-- 按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `type`, `permission_code`, `sort`, `status`)
SELECT id, 'Scope查询', 'button', 'integration:scope:query', 0, 1
FROM `sys_permission` WHERE `permission_code` = 'integration:scope:list' AND `deleted` = 0;

INSERT INTO `sys_permission` (`parent_id`, `name`, `type`, `permission_code`, `sort`, `status`)
SELECT id, 'Scope新增', 'button', 'integration:scope:add', 1, 1
FROM `sys_permission` WHERE `permission_code` = 'integration:scope:list' AND `deleted` = 0;

INSERT INTO `sys_permission` (`parent_id`, `name`, `type`, `permission_code`, `sort`, `status`)
SELECT id, 'Scope编辑', 'button', 'integration:scope:edit', 2, 1
FROM `sys_permission` WHERE `permission_code` = 'integration:scope:list' AND `deleted` = 0;

INSERT INTO `sys_permission` (`parent_id`, `name`, `type`, `permission_code`, `sort`, `status`)
SELECT id, 'Scope删除', 'button', 'integration:scope:delete', 3, 1
FROM `sys_permission` WHERE `permission_code` = 'integration:scope:list' AND `deleted` = 0;

-- 4. 授权给 admin 角色(role_id=1)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` WHERE `permission_code` LIKE 'integration:scope:%' AND `deleted` = 0;
