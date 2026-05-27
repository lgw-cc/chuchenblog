-- 添加 gitee 字段到 user 表
ALTER TABLE user ADD COLUMN gitee VARCHAR(255) DEFAULT NULL COMMENT 'Gitee主页地址' AFTER email;
