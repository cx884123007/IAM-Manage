-- ============================================
-- IAM Account Management System - Init Script
-- ============================================

CREATE DATABASE IF NOT EXISTS iam_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iam_db;

-- -------------------------------------------
-- 1. Department table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Department ID',
    `parent_id`   BIGINT       DEFAULT 0  COMMENT 'Parent department ID (0 = root)',
    `name`        VARCHAR(64)  NOT NULL    COMMENT 'Department name',
    `sort`        INT          DEFAULT 0  COMMENT 'Sort order',
    `status`      TINYINT      DEFAULT 1  COMMENT 'Status: 1=enabled, 0=disabled',
    `deleted`     TINYINT      DEFAULT 0  COMMENT 'Logical delete: 0=normal, 1=deleted',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Department';

-- -------------------------------------------
-- 2. User table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'User ID',
    `username`    VARCHAR(64)  NOT NULL    COMMENT 'Username',
    `password`    VARCHAR(128) NOT NULL    COMMENT 'Password (BCrypt encrypted)',
    `nickname`    VARCHAR(64)  DEFAULT '' COMMENT 'Nickname',
    `email`       VARCHAR(128) DEFAULT '' COMMENT 'Email',
    `phone`       VARCHAR(20)  DEFAULT '' COMMENT 'Phone number',
    `avatar`      VARCHAR(256) DEFAULT '' COMMENT 'Avatar URL',
    `gender`      TINYINT      DEFAULT 0  COMMENT 'Gender: 0=unknown, 1=male, 2=female',
    `dept_id`     BIGINT       DEFAULT NULL COMMENT 'Department ID',
    `status`      TINYINT      DEFAULT 1  COMMENT 'Status: 1=enabled, 0=disabled',
    `deleted`     TINYINT      DEFAULT 0  COMMENT 'Logical delete: 0=normal, 1=deleted',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='System User';

-- -------------------------------------------
-- 3. Role table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Role ID',
    `name`        VARCHAR(64)  NOT NULL    COMMENT 'Role name',
    `code`        VARCHAR(64)  NOT NULL    COMMENT 'Role code (unique)',
    `description` VARCHAR(256) DEFAULT '' COMMENT 'Description',
    `status`      TINYINT      DEFAULT 1  COMMENT 'Status: 1=enabled, 0=disabled',
    `sort`        INT          DEFAULT 0  COMMENT 'Sort order',
    `deleted`     TINYINT      DEFAULT 0  COMMENT 'Logical delete',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='System Role';

-- -------------------------------------------
-- 4. User-Role mapping table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT 'User ID',
    `role_id` BIGINT NOT NULL COMMENT 'Role ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User-Role Mapping';

-- -------------------------------------------
-- 5. Permission table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Permission ID',
    `parent_id`   BIGINT       DEFAULT 0  COMMENT 'Parent permission ID (0 = top level)',
    `name`        VARCHAR(64)  NOT NULL    COMMENT 'Permission name',
    `type`        VARCHAR(16)  NOT NULL    COMMENT 'Type: menu=menu, button=button',
    `path`        VARCHAR(128) DEFAULT '' COMMENT 'Route path (menu type)',
    `component`   VARCHAR(128) DEFAULT '' COMMENT 'Vue component path (menu type)',
    `icon`        VARCHAR(64)  DEFAULT '' COMMENT 'Icon name',
    `permission_code` VARCHAR(128) DEFAULT '' COMMENT 'Permission code (e.g. system:user:list)',
    `sort`        INT          DEFAULT 0  COMMENT 'Sort order',
    `visible`     TINYINT      DEFAULT 1  COMMENT 'Visible: 1=show, 0=hide',
    `status`      TINYINT      DEFAULT 1  COMMENT 'Status: 1=enabled, 0=disabled',
    `deleted`     TINYINT      DEFAULT 0  COMMENT 'Logical delete',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='System Permission';

-- -------------------------------------------
-- 6. Role-Permission mapping table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
    `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id`       BIGINT NOT NULL COMMENT 'Role ID',
    `permission_id` BIGINT NOT NULL COMMENT 'Permission ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Role-Permission Mapping';

-- -------------------------------------------
-- 7. Operation log table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Log ID',
    `user_id`     BIGINT       DEFAULT NULL COMMENT 'User ID',
    `username`    VARCHAR(64)  DEFAULT '' COMMENT 'Username',
    `module`      VARCHAR(64)  DEFAULT '' COMMENT 'Module name',
    `action`      VARCHAR(64)  DEFAULT '' COMMENT 'Action type',
    `method`      VARCHAR(128) DEFAULT '' COMMENT 'Request method',
    `request_uri` VARCHAR(256) DEFAULT '' COMMENT 'Request URI',
    `request_params` TEXT      COMMENT 'Request parameters',
    `response_result` MEDIUMTEXT COMMENT 'Response result',
    `ip`          VARCHAR(64)  DEFAULT '' COMMENT 'Request IP',
    `duration`    BIGINT       DEFAULT 0  COMMENT 'Duration (ms)',
    `status`      TINYINT      DEFAULT 1  COMMENT 'Status: 1=success, 0=fail',
    `error_msg`   TEXT         COMMENT 'Error message',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Operation Log';

-- -------------------------------------------
-- 8. Login log table
-- -------------------------------------------
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Log ID',
    `user_id`     BIGINT       DEFAULT NULL COMMENT 'User ID',
    `username`    VARCHAR(64)  DEFAULT '' COMMENT 'Username',
    `ip`          VARCHAR(64)  DEFAULT '' COMMENT 'Login IP',
    `location`    VARCHAR(128) DEFAULT '' COMMENT 'Login location',
    `browser`     VARCHAR(64)  DEFAULT '' COMMENT 'Browser',
    `os`          VARCHAR(64)  DEFAULT '' COMMENT 'Operating system',
    `status`      TINYINT      DEFAULT 1  COMMENT 'Status: 1=success, 0=fail',
    `message`     VARCHAR(256) DEFAULT '' COMMENT 'Message',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Login time',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Login Log';

-- -------------------------------------------
-- 9. Business Account table
-- -------------------------------------------
DROP TABLE IF EXISTS `biz_account`;
CREATE TABLE `biz_account` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `name`        VARCHAR(64)  NOT NULL    COMMENT '姓名',
    `account_no`  VARCHAR(64)  NOT NULL    COMMENT '账号编号',
    `phone`       VARCHAR(20)  DEFAULT ''  COMMENT '手机号',
    `email`       VARCHAR(128) DEFAULT ''  COMMENT '邮箱',
    `dept_id`     BIGINT       DEFAULT NULL COMMENT '所属部门ID',
    `status`      TINYINT      DEFAULT 1  COMMENT '状态:1=启用,0=禁用',
    `description` VARCHAR(256) DEFAULT ''  COMMENT '备注',
    `deleted`     TINYINT      DEFAULT 0  COMMENT '逻辑删除',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_account_no` (`account_no`),
    KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Business Account';

-- ============================================
-- Seed Data
-- ============================================

-- Default departments
INSERT INTO `sys_dept` (`id`, `parent_id`, `name`, `sort`, `status`) VALUES
(1, 0, '总公司', 0, 1),
(2, 1, '技术部', 1, 1),
(3, 1, '人事部', 2, 1),
(4, 1, '财务部', 3, 1),
(5, 2, '前端组', 1, 1),
(6, 2, '后端组', 2, 1);

-- Default roles
INSERT INTO `sys_role` (`id`, `name`, `code`, `description`, `sort`, `status`) VALUES
(1, '超级管理员', 'admin', '拥有所有权限', 0, 1),
(2, '普通用户', 'user', '基础权限', 1, 1);

-- Default admin user (password: admin123)
-- BCrypt encoded: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `dept_id`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'admin@example.com', 2, 1);

-- Admin user gets admin role
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- Default permissions (menu tree)
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `icon`, `permission_code`, `sort`, `visible`, `status`) VALUES
-- Top level menus
(1,  0,  '系统管理',  'menu', '/system',  'Layout',       'Setting',    '',              0, 1, 1),
(2,  0,  '日志管理',  'menu', '/log',     'Layout',       'Document',   '',              2, 1, 1),
(3,  0,  '业务管理',  'menu', '/biz',     'Layout',       'Briefcase',  '',              1, 1, 1),

-- System -> User Management
(11, 1,  '用户管理',  'menu', '/users',   'user/index',   'User',       'system:user:list',   0, 1, 1),
(12, 11, '用户查询',  'button', '',       '',             '',           'system:user:query',  0, 1, 1),
(13, 11, '用户新增',  'button', '',       '',             '',           'system:user:add',    1, 1, 1),
(14, 11, '用户编辑',  'button', '',       '',             '',           'system:user:edit',   2, 1, 1),
(15, 11, '用户删除',  'button', '',       '',             '',           'system:user:delete', 3, 1, 1),

-- System -> Role Management
(21, 1,  '角色管理',  'menu', '/roles',   'role/index',   'UserFilled','system:role:list',   1, 1, 1),
(22, 21, '角色查询',  'button', '',       '',             '',           'system:role:query',  0, 1, 1),
(23, 21, '角色新增',  'button', '',       '',             '',           'system:role:add',    1, 1, 1),
(24, 21, '角色编辑',  'button', '',       '',             '',           'system:role:edit',   2, 1, 1),
(25, 21, '角色删除',  'button', '',       '',             '',           'system:role:delete', 3, 1, 1),

-- System -> Permission Management
(31, 1,  '菜单管理',  'menu', '/permissions', 'permission/index', 'Menu', 'system:perm:list', 2, 1, 1),
(32, 31, '菜单查询',  'button', '',       '',             '',           'system:perm:query',  0, 1, 1),
(33, 31, '菜单新增',  'button', '',       '',             '',           'system:perm:add',    1, 1, 1),
(34, 31, '菜单编辑',  'button', '',       '',             '',           'system:perm:edit',   2, 1, 1),
(35, 31, '菜单删除',  'button', '',       '',             '',           'system:perm:delete', 3, 1, 1),

-- Biz -> Account Management (业务账号)
(71, 3,  '账号管理',  'menu', '/biz/accounts', 'account/index', 'Avatar',    'biz:account:list',  0, 1, 1),
(72, 71, '账号查询',  'button', '',            '',              '',          'biz:account:query', 0, 1, 1),
(73, 71, '账号新增',  'button', '',            '',              '',          'biz:account:add',   1, 1, 1),
(74, 71, '账号编辑',  'button', '',            '',              '',          'biz:account:edit',  2, 1, 1),
(75, 71, '账号删除',  'button', '',            '',              '',          'biz:account:delete',3,1, 1),

-- Biz -> Department Management (部门管理归入业务管理)
(41, 3,  '部门管理',  'menu', '/depts',   'dept/index',   'OfficeBuilding', 'system:dept:list', 1, 1, 1),
(42, 41, '部门查询',  'button', '',       '',             '',           'system:dept:query',  0, 1, 1),
(43, 41, '部门新增',  'button', '',       '',             '',           'system:dept:add',    1, 1, 1),
(44, 41, '部门编辑',  'button', '',       '',             '',           'system:dept:edit',   2, 1, 1),
(45, 41, '部门删除',  'button', '',       '',             '',           'system:dept:delete', 3, 1, 1),

-- Log -> Operation Log
(51, 2,  '操作日志',  'menu', '/logs/operation', 'log/operation', 'Tickets', 'system:log:operation', 0, 1, 1),
-- Log -> Login Log
(61, 2,  '登录日志',  'menu', '/logs/login',    'log/login',     'Notebook', 'system:log:login',  1, 1, 1);

-- Assign all permissions to admin role
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` WHERE status = 1;

-- Default business accounts
INSERT INTO `biz_account` (`name`, `account_no`, `phone`, `email`, `dept_id`, `status`, `description`) VALUES
('张三', 'BIZ001', '13800001111', 'zhangsan@example.com', 2, 1, '技术部-前端组员工'),
('李四', 'BIZ002', '13800002222', 'lisi@example.com', 5, 1, '技术部-后端组员工'),
('王五', 'BIZ003', '13800003333', 'wangwu@example.com', 3, 0, '人事部员工(已禁用)');
