-- 添加 About 页面配置项
INSERT INTO site_config (config_key, config_value, create_time, update_time)
VALUES
  ('about_content', '# 关于我\n\n你好，我是初尘，一个热爱技术与生活的开发者。\n\n## 关于这个博客\n\n这个博客记录了我的技术学习笔记和生活感悟。\n\n- 前端：Vue 3, React, TypeScript\n- 后端：Spring Boot, Java\n- 兴趣：摄影, 音乐, 旅行\n\n## 联系我\n\n- GitHub: [github.com](https://github.com)\n- Email: example@test.com\n\n感谢你的访问！', NOW(), NOW()),
  ('about_avatar', '', NOW(), NOW())
ON DUPLICATE KEY UPDATE update_time = NOW();
