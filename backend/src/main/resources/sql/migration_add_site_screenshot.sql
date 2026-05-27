-- 添加site_screenshot字段到friend_link表
ALTER TABLE `friend_link`
ADD COLUMN `site_screenshot` VARCHAR(500) COMMENT '站点截图链接' AFTER `avatar_url`;
