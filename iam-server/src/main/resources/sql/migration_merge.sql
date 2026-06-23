-- =====================================================
-- 账号体系合并 — ALTER + 种子迁移
-- 执行: mysql -u root -p iam_db < migration_merge.sql
-- =====================================================

USE iam_db;

-- 1. biz_account 增加密码和后台登录标志
ALTER TABLE `biz_account`
    ADD COLUMN `password` VARCHAR(128) DEFAULT '' COMMENT 'BCrypt加密密码' AFTER `account_no`,
    ADD COLUMN `backend_login` TINYINT DEFAULT 0 COMMENT '是否允许后台登录:1=允许,0=禁止' AFTER `status`;

-- 2. sys_user 增加 account_no 关联
ALTER TABLE `sys_user`
    ADD COLUMN `account_no` VARCHAR(64) DEFAULT '' COMMENT '关联biz_account编号' AFTER `username`,
    ADD UNIQUE KEY `uk_account_no` (`account_no`);

-- 3. 为现有 admin (id=1) 创建 biz_account 并关联
INSERT INTO `biz_account` (`name`, `account_no`, `password`, `email`, `dept_id`, `status`, `backend_login`, `description`)
SELECT nickname, 'admin', password, COALESCE(email,''), dept_id, status, 1, '默认超级管理员(迁移)'
FROM `sys_user` WHERE `id` = 1;

UPDATE `sys_user` SET `account_no` = 'admin' WHERE `id` = 1;
