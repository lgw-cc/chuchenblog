# 初尘博客 — 全面优化设计文档

> 日期：2026-05-17
> 范围：功能补全、体验优化、技术治理、新特性

---

## 一、紧急：安全漏洞修复

### 1.1 `/api/admin/**` 认证缺失

**问题**：`SecurityConfig.java` 中 `/api/admin/**` 被加入 `permitAll`，导致所有管理接口无需认证即可访问。

**修复方案**：
- 从 `permitAll` 列表中移除 `/api/admin/**`
- 仅对 `FriendLinkController` 的公开 GET 接口保留 `permitAll`
- 确保 `JwtAuthenticationFilter` 对 `/api/admin/**` 路径生效

### 1.2 FriendLinkController 缺少权限注解

**问题**：`FriendLinkController` 的 PUT/DELETE 操作没有 `@PreAuthorize` 注解。

**修复**：添加 `@PreAuthorize("hasRole('ADMIN')")` 到管理类操作。

---

## 二、技术治理 (C)

### 2.1 清理废弃代码

| 文件/目录 | 操作 |
|---|---|
| `messages/` (项目根目录) | 删除整个目录 — 已与 frontend/src 完全脱节的废弃副本 |
| `backend/.../controller/TestController.java` | 删除 — 仅含 Hello World 测试端点 |
| `backend/.../test/PasswordTest.java` | 删除 — 含硬编码密码哈希的独立 main() |
| `frontend/public/test-*.html` (5个文件) | 删除 — 测试用 HTML 文件 |

### 2.2 测试覆盖

**后端（JUnit 5 + Spring Boot Test）**：
- `PostService` 单元测试 — CRUD + 分页
- `CommentService` 单元测试 — 创建/查询/删除
- `AuthService` 单元测试 — 登录/注册/JWT 验证
- `UserController` 集成测试 — 用户管理接口

**前端（Vitest）**：
- 安装 vitest + @vue/test-utils
- `auth` store 单元测试 — 登录/登出/状态持久化
- `post` store 单元测试 — fetchPosts/pagination
- 核心组件快照测试 — Sidebar, CommentForm

### 2.3 CI/CD (GitHub Actions)

```yaml
# .github/workflows/ci.yml
触发: push/PR to main
步骤:
  1. 后端: maven test + package
  2. 前端: npm install + npm run build + npm run test
  3. 可选: Docker build 验证
```

---

## 三、功能补全 (A)

### 3.1 About 关于页面

**前端**：
- 新建 `frontend/src/views/About.vue`
- 路由添加 `/about` 路径
- 设计元素：博主头像、个人介绍、技能标签、时间线（学习/工作经历）、联系方式
- 数据来源：通过 `/api/config` 读取 `about_content` 配置项（Markdown 格式）

**后端**：
- `SiteConfig` 中新增 `about_content` 和 `about_avatar` 配置项
- 复用现有 ConfigController，无需新建端点

### 3.2 文章搜索

**后端**：
- `PostController` 新增 `GET /api/posts/search?keyword=xxx`
- `PostService` 新增 `searchByKeyword` 方法
- 使用 MyBatis-Plus `LambdaQueryWrapper` 进行 title + content 模糊匹配
- 支持分页：`?keyword=xxx&page=1&size=10`

**前端**：
- 导航栏添加搜索图标，点击展开搜索框（输入回车触发）
- 新建 `SearchResults.vue` 视图，展示搜索结果列表
- 复用文章卡片组件

### 3.3 文章归档页

**前端**：
- 新建 `frontend/src/views/Archive.vue`
- 路由添加 `/archive`
- 按年月分组展示文章列表（时间线样式）
- 每条显示：标题、发布日期、分类/标签

**后端**：
- `PostController` 新增 `GET /api/posts/archive`
- 按 `createTime` 降序查询所有已发布文章
- 返回精简字段（id, title, createTime, categoryName）

### 3.4 用户管理完善

**后端**：
- `UserController` 添加启用/禁用端点：`PUT /api/users/{id}/status`
- 确保用户列表分页、搜索功能完整

**前端**：
- `AdminUsers.vue` 中实现启用/禁用按钮
- 用户列表分页表格 + 搜索筛选

---

## 四、体验优化 (B)

### 4.1 暗黑模式

**方案**：使用 Tailwind CSS `class` 策略 + CSS 变量

**实现步骤**：
1. `tailwind.config.js` 添加 `darkMode: 'class'`
2. 定义 CSS 变量系统（亮色/暗色主题）：
   ```css
   :root {
     --bg-primary: #ffffff;
     --bg-secondary: #f5f5f5;
     --text-primary: #1a1a1a;
     --text-secondary: #666666;
     --accent: #10b981;
   }
   .dark {
     --bg-primary: #1a1a1a;
     --bg-secondary: #2d2d2d;
     --text-primary: #f0f0f0;
     --text-secondary: #a0a0a0;
     --accent: #34d399;
   }
   ```
3. 新建 `ThemeToggle.vue` 组件（太阳/月亮图标切换）
4. `MainLayout.vue` 导航栏添加切换按钮
5. 用 Pinia store 持久化主题偏好到 localStorage
6. 逐个组件替换硬编码颜色为 CSS 变量
7. Element Plus 暗黑主题：引入 `element-plus/theme-chalk/dark/css-vars.css`

**注意**：当前博客整体是暗色调（背景图片 + 毛玻璃），暗黑模式主要影响内容区域和组件的前景色。

### 4.2 SEO 优化

**方案**：安装 `unhead`（Vue 官方推荐的 head 管理库）

**实现步骤**：
1. 安装 `@unhead/vue`
2. `main.js` 中注册 `createHead()`
3. 路由 meta 中添加 SEO 信息：
   ```js
   { path: '/home', meta: { title: '首页 - 初尘博客', description: '...' } }
   ```
4. `router.afterEach` 中动态设置 `document.title`
5. `PostDetail.vue` 中动态设置文章标题、描述、OG 标签
6. `index.html` 添加基础 meta：
   ```html
   <meta name="description" content="初尘博客 - 一个技术与生活的博客">
   <meta property="og:title" content="初尘博客">
   <meta property="og:type" content="website">
   ```

### 4.3 移动端响应式优化

**检查项**：
- 后台管理面板侧边栏在小屏下自动收起
- 文章卡片在移动端的布局（目前可能需要调整）
- 图片画廊在手机上的交互（左右滑动）
- 搜索框在移动端的展示方式

---

## 五、新特性 (D)

### 5.1 文章版本管理（草稿自动保存）

**后端**：
- `Post` 表新增 `last_save_time` 字段
- 新建 `PostDraft` 表：`id, post_id, content, save_time`
- `PostController` 新增 `POST /api/posts/{id}/draft` 和 `GET /api/posts/{id}/drafts`

**前端**：
- `Editor.vue` 中添加自动保存（30秒间隔 / 失焦时保存）
- 编辑器顶部显示"已保存"状态
- 历史版本列表（可选择恢复某个版本）

### 5.2 Markdown 编辑器增强

**Vditor 功能补全**：
- 启用实时预览（分屏模式）
- 代码高亮主题选择（配合暗黑模式）
- 数学公式支持（KaTeX）
- 目录自动生成（TOC）
- 图片上传增强：支持拖拽多图、粘贴上传（已有部分实现，需完善）

### 5.3 评论邮件通知

**后端**：
- 评论创建时，检查 `notifyAuthor` 字段
- 如果为 true，通过 QQ SMTP 发送邮件给博主
- 邮件模板：评论者昵称、内容摘要、文章链接、评论管理链接
- 利用已配置的 `spring-boot-starter-mail`

**前端**：
- 评论表单中"通知博主"选项默认勾选
- 仅在非管理员/非博主评论时显示

---

## 六、实施优先级

| 优先级 | 项目 | 复杂度 | 预计工时 |
|---|---|---|---|
| P0 | 安全漏洞修复 (1.1, 1.2) | 低 | 30min |
| P0 | 清理废弃代码 (2.1) | 低 | 20min |
| P1 | 文章搜索 (3.2) | 中 | 2h |
| P1 | About 页面 (3.1) | 中 | 2h |
| P1 | 文章归档页 (3.3) | 低 | 1.5h |
| P1 | SEO 优化 (4.2) | 低 | 1h |
| P2 | 暗黑模式 (4.1) | 高 | 3h |
| P2 | 用户管理完善 (3.4) | 中 | 1.5h |
| P2 | 移动端优化 (4.3) | 中 | 2h |
| P3 | 测试覆盖 (2.2) | 高 | 4h |
| P3 | CI/CD (2.3) | 中 | 1.5h |
| P3 | 文章版本管理 (5.1) | 高 | 3h |
| P3 | Markdown 增强 (5.2) | 中 | 2h |
| P3 | 评论邮件通知 (5.3) | 中 | 1.5h |

**总计约 26 小时**，建议分批执行：

- **第一批**：P0 安全修复 + 清理废弃代码（立即）
- **第二批**：搜索 + About + 归档 + SEO（本周）
- **第三批**：暗黑模式 + 用户管理 + 移动端（下周）
- **第四批**：测试 + CI/CD + 高级特性（后续）

---

## 七、技术风险

1. **暗黑模式工作量大** — 当前组件大量硬编码颜色，需要逐个替换。建议分阶段：先做 CSS 变量定义 + 切换按钮，再逐组件迁移。
2. **搜索性能** — MySQL `LIKE %keyword%` 在大数据量下性能差。初期可接受，后续考虑 Elasticsearch 或全文索引。
3. **版本管理数据库变更** — 需要新增表和字段，注意 migration 安全。
