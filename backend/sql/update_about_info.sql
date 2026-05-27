-- 为 about_info 表添加 skills 和 experience 字段
ALTER TABLE `about_info`
ADD COLUMN `skills` text COMMENT '技能标签JSON数组' AFTER `social_links_json`,
ADD COLUMN `experience` text COMMENT '个人经历JSON数组' AFTER `skills`;
