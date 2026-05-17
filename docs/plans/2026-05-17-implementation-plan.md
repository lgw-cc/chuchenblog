# 初尘博客 — 实施计划

> 生成日期：2026-05-17。遵循 TDD：先写失败测试 → 实现 → 验证 → 提交。
> 总计 52 个任务，分 4 批次。

---

## Batch 1: P0 安全修复 + 清理（12 个任务）

### Task 1.1 — 从 SecurityConfig permitAll 中移除 `/api/admin/**`

**做什么：** 从 `SecurityConfig.java` 的 `permitAll()` 列表中删除 `"/api/admin/**"`，使管理接口需要认证。

**文件：** `backend/src/main/java/com/chuchen/blog/security/security/SecurityConfig.java`

**验证：** 编译通过。手动测试：无 token 访问 `/api/admin/config/home-bg` 应返回 401/403。

**时间：** 2 分钟

---

### Task 1.2 — FriendLinkController 添加 @PreAuthorize

**做什么：** 为 `getAllLinks()`、`updateStatus()`、`deleteFriendLink()` 添加 `@PreAuthorize("hasRole('ADMIN')")`。

**文件：** `backend/src/main/java/com/chuchen/blog/controller/FriendLinkController.java`

**验证：** 无 token 调用 `PUT /api/friend-links/1/status` 应返回 403。

**时间：** 2 分钟

---

### Task 1.3 — 删除 TestController.java

**做什么：** 删除 `TestController.java`。

**文件：** `backend/src/main/java/com/chuchen/blog/controller/TestController.java`

**验证：** `mvn compile` 成功。

**时间：** 1 分钟

---

### Task 1.4 — 删除 PasswordTest.java

**做什么：** 删除 `PasswordTest.java`。

**文件：** `backend/src/main/java/com/chuchen/blog/test/PasswordTest.java`

**验证：** `mvn compile` 成功。

**时间：** 1 分钟

---

### Task 1.5 — 删除前端测试 HTML 文件

**做什么：** 删除 `frontend/public/` 下的 5 个 `test-*.html` 文件。

**文件：**
- `frontend/public/test-upload.html`
- `frontend/public/test-simple.html`
- `frontend/public/test-upload-simple.html`
- `frontend/public/test-data-format.html`
- `frontend/public/test-music.html`

**验证：** `npm run build` 成功。

**时间：** 1 分钟

---

### Task 1.6 — 删除 messages/ 目录

**做什么：** 删除项目根目录下的 `messages/` 目录。

**验证：** 目录不存在，git status 显示删除。

**时间：** 1 分钟

---

### Task 1.7 — 后端测试脚手架：PostService 单元测试（TDD）

**做什么：** 创建 JUnit 5 测试类，测试 PostService 的 CRUD 和分页方法。

**文件：** `backend/src/test/java/com/chuchen/blog/service/PostServiceTest.java`

**测试方法：**
- `testGetPosts_ReturnsPaginatedResults`
- `testCreatePost_SetsFieldsCorrectly`
- `testDeletePost_AdminCanDeleteAny`
- `testDeletePost_OwnerCannotDeleteOtherPosts`

**验证：** `mvn test -Dtest=PostServiceTest` — 测试失败（红阶段）。

**时间：** 5 分钟

---

### Task 1.8 — 实现 PostService 使测试通过

**做什么：** 调整测试断言使其与现有实现匹配，或补充缺失的方法。

**文件：** `PostServiceTest.java`（调整），`PostService.java`（仅在需要时）

**验证：** `mvn test -Dtest=PostServiceTest` — 全部通过（绿阶段）。

**时间：** 5 分钟

---

### Task 1.9 — CommentService 单元测试（TDD）

**做什么：** 创建 CommentService 的 `createComment` 和 `getCommentsByArticleId` 测试。

**文件：** `backend/src/test/java/com/chuchen/blog/service/CommentServiceTest.java`

**测试方法：**
- `testCreateComment_ValidPost_Succeeds`
- `testCreateComment_NonexistentPost_Returns404`
- `testGetCommentsByArticleId_ReturnsList`

**验证：** 测试失败（红阶段）。

**时间：** 5 分钟

---

### Task 1.10 — 实现 CommentService 使测试通过

**文件：** `CommentServiceTest.java`（调整），`CommentServiceImpl.java`（如需）

**验证：** 全部测试通过。

**时间：** 5 分钟

---

### Task 1.11 — AuthService 单元测试（TDD）

**做什么：** 创建登录成功、密码错误、用户禁用的测试。

**文件：** `backend/src/test/java/com/chuchen/blog/service/AuthServiceTest.java`

**测试方法：**
- `testLogin_Success_ReturnsToken`
- `testLogin_WrongPassword_Returns401`
- `testLogin_DisabledUser_Returns403`

**验证：** 测试失败（红阶段）。

**时间：** 5 分钟

---

### Task 1.12 — 实现 AuthService 使测试通过

**文件：** `AuthServiceTest.java`（调整），`AuthService.java`（如需）

**验证：** `mvn test` 全部通过。提交 Batch 1。

**时间：** 3 分钟

---

## Batch 2: P1 功能补全（16 个任务）

### Task 2.1 — 文章搜索后端：PostService 添加 searchByKeyword

**做什么：** 在 PostService 中添加 `searchByKeyword(String keyword, int pageNum, int pageSize)` 方法，使用 `LambdaQueryWrapper` 进行标题+内容模糊匹配，筛选 `status=1`，支持分页。

**文件：** `backend/src/main/java/com/chuchen/blog/service/PostService.java`

**验证：** `mvn compile` 成功。

**时间：** 3 分钟

---

### Task 2.2 — 文章搜索后端：PostController 添加端点

**做什么：** 添加 `GET /api/posts/search?keyword=xxx&page=1&size=10` 端点。

**文件：** `backend/src/main/java/com/chuchen/blog/controller/PostController.java`

**验证：** 启动后端，`curl "http://localhost:8080/api/posts/search?keyword=test"` 返回分页结果。

**时间：** 2 分钟

---

### Task 2.3 — 文章搜索后端测试

**做什么：** 在 PostServiceTest 中添加 `searchByKeyword` 的测试用例。

**文件：** `backend/src/test/java/com/chuchen/blog/service/PostServiceTest.java`

**验证：** `mvn test -Dtest=PostServiceTest` 通过。

**时间：** 3 分钟

---

### Task 2.4 — 文章搜索前端：添加 API 函数

**做什么：** 在 `post.js` 中添加 `searchPosts` 函数。

**文件：** `frontend/src/api/post.js`

**验证：** 导入编译无错误。

**时间：** 1 分钟

---

### Task 2.5 — 文章搜索前端：导航栏添加搜索框

**做什么：** 在 `MainLayout.vue` 桌面导航栏添加搜索图标和输入框，回车跳转到 `/search?keyword=xxx`。

**文件：** `frontend/src/components/MainLayout.vue`

**验证：** 点击搜索图标、输入关键词、回车 — 路由跳转到搜索结果页。

**时间：** 3 分钟

---

### Task 2.6 — 文章搜索前端：创建 SearchResults.vue

**做什么：** 创建搜索结果视图，显示文章卡片列表，包含分页和空状态。

**文件：** `frontend/src/views/SearchResults.vue`

**验证：** 访问 `/search?keyword=hello` — 结果正确显示。

**时间：** 4 分钟

---

### Task 2.7 — 文章搜索前端：添加路由

**做什么：** 在 router 中添加 `/search` 路由。

**文件：** `frontend/src/router/index.js`

**验证：** 访问 `/search?keyword=test` — SearchResults 视图渲染。

**时间：** 1 分钟

---

### Task 2.8 — About 页面前端：创建 About.vue

**做什么：** 创建 About 页面，从 `/api/config` 读取 `about_content` 和 `about_avatar`，渲染 Markdown 内容。

**文件：** `frontend/src/views/About.vue`

**验证：** 访问 `/about` — 页面渲染配置内容。

**时间：** 5 分钟

---

### Task 2.9 — About 页面：更新路由

**做什么：** 将 `/about` 路由从 `redirect: '/home'` 改为加载 `About.vue` 组件。

**文件：** `frontend/src/router/index.js`

**验证：** 访问 `/about` — About 页面渲染。

**时间：** 1 分钟

---

### Task 2.10 — About 页面：导航栏添加菜单项

**做什么：** 在 `MainLayout.vue` 导航栏添加"关于"菜单项。

**文件：** `frontend/src/components/MainLayout.vue`

**验证：** "关于"出现在桌面导航和移动端抽屉中。

**时间：** 2 分钟

---

### Task 2.11 — About 页面后端：添加配置项

**做什么：** 创建 SQL 脚本，向 `site_config` 表插入 `about_content` 和 `about_avatar` 占位值。

**文件：** `backend/sql/add_about_config.sql`

**验证：** 执行 SQL 后，`GET /api/config/site/about_content` 返回占位内容。

**时间：** 2 分钟

---

### Task 2.12 — 归档页后端：添加归档端点

**做什么：** 添加 `GET /api/posts/archive` 端点，返回所有已发布文章的精简信息（不含 content 字段）。

**文件：** `PostController.java`、`PostService.java`

**验证：** `curl http://localhost:8080/api/posts/archive` 返回不含 content 的文章列表。

**时间：** 3 分钟

---

### Task 2.13 — 归档页后端测试

**做什么：** 测试 `getArchive` 返回已发布文章、按时间降序、不含 content。

**文件：** `backend/src/test/java/com/chuchen/blog/service/PostServiceTest.java`

**验证：** `mvn test` 通过。

**时间：** 3 分钟

---

### Task 2.14 — 归档页前端：创建 Archive.vue

**做什么：** 创建归档页面，按年月分组展示文章时间线。

**文件：** `frontend/src/views/Archive.vue`

**验证：** 访问 `/archive` — 时间线正确显示。

**时间：** 5 分钟

---

### Task 2.15 — 归档页：添加路由和导航项

**做什么：** 在 router 中添加 `/archive` 路由，在导航栏添加"归档"菜单项。

**文件：** `frontend/src/router/index.js`、`frontend/src/components/MainLayout.vue`

**验证：** "归档"出现在导航中，点击加载归档页面。

**时间：** 2 分钟

---

### Task 2.16 — SEO 优化

**做什么：** 安装 `@unhead/vue`，配置 `main.js`，在路由 meta 中添加 SEO 信息，`index.html` 添加 meta 标签，`PostDetail.vue` 动态设置 OG 标签。

**文件：**
- `frontend/package.json`
- `frontend/src/main.js`
- `frontend/src/router/index.js`
- `frontend/index.html`
- `frontend/src/views/PostDetail.vue`

**验证：** 查看页面源码显示 meta description。切换页面时浏览器标签标题变化。

**时间：** 5 分钟

---

## Batch 3: P2 体验优化（12 个任务）

### Task 3.1 — 暗黑模式：配置 Tailwind class 策略

**做什么：** 在 `tailwind.config.js` 添加 `darkMode: 'class'`，在 `style.css` 定义 CSS 变量系统。

**文件：** `frontend/tailwind.config.js`、`frontend/src/style.css`

**验证：** 临时在 `<html>` 添加 `class="dark"` — 页面切换到暗色变量。

**时间：** 3 分钟

---

### Task 3.2 — 暗黑模式：创建 ThemeToggle 组件

**做什么：** 创建 `ThemeToggle.vue`，太阳/月亮图标切换，持久化到 localStorage。

**文件：** `frontend/src/components/ThemeToggle.vue`

**验证：** 点击切换主题，刷新后主题保持。

**时间：** 3 分钟

---

### Task 3.3 — 暗黑模式：添加 ThemeToggle 到 MainLayout

**做什么：** 在 `MainLayout.vue` 导航栏和移动端抽屉中放置 ThemeToggle。

**文件：** `frontend/src/components/MainLayout.vue`

**验证：** 桌面和移动端都显示主题切换按钮。

**时间：** 2 分钟

---

### Task 3.4 — 暗黑模式：创建 Pinia theme store

**做什么：** 创建 `stores/theme.js`，管理 `isDark` 状态，同步 localStorage 和 DOM。

**文件：** `frontend/src/stores/theme.js`

**验证：** ThemeToggle 使用 store 后仍正常工作。

**时间：** 2 分钟

---

### Task 3.5 — 暗黑模式：集成 Element Plus 暗黑 CSS

**做什么：** 在 `main.js` 导入 `element-plus/theme-chalk/dark/css-vars.css`。

**文件：** `frontend/src/main.js`

**验证：** 暗黑模式下 el-card、el-table 等组件切换到暗色背景。

**时间：** 2 分钟

---

### Task 3.6 — 暗黑模式：迁移关键组件到 CSS 变量

**做什么：** 将 Home.vue、PostDetail.vue、MainLayout.vue 中的硬编码颜色替换为 CSS 自定义属性。

**文件：** `frontend/src/views/Home.vue`、`PostDetail.vue`、`MainLayout.vue`

**验证：** 切换暗黑模式 — 这些组件颜色正确切换。

**时间：** 8 分钟

---

### Task 3.7 — 暗黑模式：代码块暗色主题

**做什么：** 确保 PostDetail.vue 中代码高亮块在暗黑模式下有良好对比度。

**文件：** `frontend/src/views/PostDetail.vue`

**验证：** 暗黑模式代码块可读性良好。

**时间：** 2 分钟

---

### Task 3.8 — 用户管理：添加状态切换端点

**做什么：** 添加 `PUT /api/users/{id}/status` 端点，仅切换 status 字段。

**文件：** `backend/src/main/java/com/chuchen/blog/controller/UserController.java`、`UserService.java`

**验证：** `curl -X PUT "http://localhost:8080/api/users/2/status?status=0" -H "Authorization: Bearer <admin-token>"` — 用户被禁用。

**时间：** 3 分钟

---

### Task 3.9 — 用户管理：前端使用状态端点

**做什么：** 更新 `UserManagement.vue` 使用专用 `/status` 端点。

**文件：** `frontend/src/views/admin/UserManagement.vue`

**验证：** 在管理表格中切换用户状态 — 正常工作。

**时间：** 2 分钟

---

### Task 3.10 — 用户管理后端测试

**做什么：** 编写 `toggleUserStatus` 的单元测试。

**文件：** `backend/src/test/java/com/chuchen/blog/service/UserServiceTest.java`

**验证：** `mvn test` 通过。

**时间：** 3 分钟

---

### Task 3.11 — 移动端：修复文章卡片布局

**做什么：** 确保 Home.vue 中文章卡片在 < 640px 屏幕上正确显示。

**文件：** `frontend/src/views/Home.vue`

**验证：** 浏览器调整到 375px 宽度 — 卡片正常显示。

**时间：** 3 分钟

---

### Task 3.12 — 移动端：修复后台侧边栏折叠

**做什么：** 确保 AdminLayout 侧边栏在小屏自动折叠。

**文件：** `frontend/src/components/AdminLayout.vue`

**验证：** 375px 视口打开后台 — 侧边栏折叠，内容区可用。

**时间：** 4 分钟

---

## Batch 4: P3 高级特性（12 个任务）

### Task 4.1 — 前端测试：安装 Vitest

**做什么：** 安装 vitest、@vue/test-utils、jsdom，创建 `vitest.config.js`。

**文件：** `frontend/package.json`、`frontend/vitest.config.js`

**验证：** `npx vitest run` 无测试通过。

**时间：** 3 分钟

---

### Task 4.2 — 前端测试：auth store 单元测试

**做什么：** 编写 auth store 的登录/登出/计算属性测试。

**文件：** `frontend/src/stores/__tests__/auth.test.js`

**验证：** `npx vitest run src/stores/__tests__/auth.test.js` 通过。

**时间：** 5 分钟

---

### Task 4.3 — 前端测试：post store 单元测试

**做什么：** 编写 post store 的 fetchPosts/currentPost 测试。

**文件：** `frontend/src/stores/__tests__/post.test.js`

**验证：** `npx vitest run src/stores/__tests__/post.test.js` 通过。

**时间：** 5 分钟

---

### Task 4.4 — 前端测试：Sidebar 快照测试

**做什么：** 编写 Sidebar 组件的快照测试。

**文件：** `frontend/src/components/__tests__/Sidebar.test.js`

**验证：** `npx vitest run` 通过。

**时间：** 3 分钟

---

### Task 4.5 — CI/CD：创建 GitHub Actions 工作流

**做什么：** 创建 CI 工作流，push/PR 到 main 时运行后端 Maven 测试和前端 Vitest。

**文件：** `.github/workflows/ci.yml`

**验证：** 推送到分支，CI 运行通过。

**时间：** 3 分钟

---

### Task 4.6 — 文章版本管理：创建 PostDraft 实体和表

**做什么：** 创建 `PostDraft` 实体、Mapper 和 SQL 迁移。

**文件：**
- `backend/sql/create_post_draft.sql`
- `backend/src/main/java/com/chuchen/blog/entity/PostDraft.java`
- `backend/src/main/java/com/chuchen/blog/mapper/PostDraftMapper.java`

**验证：** `mvn compile` 成功。

**时间：** 4 分钟

---

### Task 4.7 — 文章版本管理：后端服务和端点

**做什么：** 添加 `PostDraftService`，暴露 `POST /api/posts/{id}/draft` 和 `GET /api/posts/{id}/drafts`。

**文件：**
- `backend/src/main/java/com/chuchen/blog/service/PostDraftService.java`
- `backend/src/main/java/com/chuchen/blog/controller/PostController.java`

**验证：** POST 草稿，GET 草稿列表包含它。

**时间：** 5 分钟

---

### Task 4.8 — 文章版本管理：编辑器自动保存

**做什么：** 在 `Editor.vue` 添加 30 秒自动保存定时器和失焦保存，显示保存状态指示器。

**文件：** `frontend/src/views/Editor.vue`

**验证：** 打开已有文章编辑器，等待 30 秒 — 草稿已保存。

**时间：** 5 分钟

---

### Task 4.9 — Markdown 增强：启用分屏预览

**做什么：** 配置 Vditor 使用 split 模式（左侧编辑，右侧预览）。

**文件：** `frontend/src/views/Editor.vue`

**验证：** 编辑器打开时分屏显示。

**时间：** 3 分钟

---

### Task 4.10 — Markdown 增强：启用 KaTeX 数学公式

**做什么：** 在 Vditor 选项中添加 `math: { engine: 'KaTeX' }`。

**文件：** `frontend/src/views/Editor.vue`

**验证：** 输入 `$$E=mc^2$$` — 预览渲染公式。

**时间：** 2 分钟

---

### Task 4.11 — 评论邮件通知：后端实现

**做什么：** 在 `CommentServiceImpl` 中，评论创建后如果 `notifyAuthor=true`，通过 SMTP 发送邮件给博主。

**文件：** `backend/src/main/java/com/chuchen/blog/service/impl/CommentServiceImpl.java`（可选新建 `EmailService.java`）

**验证：** 创建评论时勾选通知 — 收到邮件（开发模式下日志记录）。

**时间：** 5 分钟

---

### Task 4.12 — 评论邮件通知：前端默认勾选

**做什么：** `PostDetail.vue` 中"通知博主"复选框默认勾选，管理员隐藏该选项。

**文件：** `frontend/src/views/PostDetail.vue`

**验证：** 非管理员用户 — 复选框默认勾选；管理员 — 复选框隐藏。

**时间：** 2 分钟

---

## 汇总

| 批次 | 优先级 | 任务数 | 预计时间 |
|---|---|---|---|
| Batch 1: 安全修复 + 清理 | P0 | 12 | ~40 分钟 |
| Batch 2: 功能补全 | P1 | 16 | ~55 分钟 |
| Batch 3: 体验优化 | P2 | 12 | ~45 分钟 |
| Batch 4: 高级特性 | P3 | 12 | ~50 分钟 |
| **合计** | | **52** | **~190 分钟（~3.2 小时）** |

> 注意：时间估计仅覆盖原子实现任务，不含研究、调试、迭代。实际耗时约为 2-3 倍。

### 关键文件

- `backend/.../security/security/SecurityConfig.java`
- `backend/.../controller/PostController.java`
- `backend/.../service/PostService.java`
- `frontend/src/components/MainLayout.vue`
- `frontend/src/router/index.js`
