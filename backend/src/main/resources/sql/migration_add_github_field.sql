-- 添加 github 字段到 user 表
ALTER TABLE user ADD COLUMN github VARCHAR(255) DEFAULT NULL COMMENT 'GitHub主页地址' AFTER email;
