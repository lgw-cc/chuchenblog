<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div>
        <h1 class="welcome-title">欢迎回来，{{ username }}</h1>
        <p class="welcome-subtitle">这是你的博客数据概览</p>
      </div>
      <div class="welcome-date">
        <span>{{ currentDate }}</span>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card stat-card--blue">
        <div class="stat-card__icon">
          <el-icon :size="20"><Document /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">文章总数</span>
          <span class="stat-card__value">{{ stats.totalPosts || 0 }}</span>
        </div>
      </div>

      <div class="stat-card stat-card--emerald">
        <div class="stat-card__icon">
          <el-icon :size="20"><View /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">总访问量</span>
          <span class="stat-card__value">{{ formatNumber(stats.totalViews || 0) }}</span>
        </div>
      </div>

      <div class="stat-card stat-card--violet">
        <div class="stat-card__icon">
          <el-icon :size="20"><User /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">用户数</span>
          <span class="stat-card__value">{{ stats.totalUsers || 0 }}</span>
        </div>
      </div>

      <div class="stat-card stat-card--amber">
        <div class="stat-card__icon">
          <el-icon :size="20"><ChatLineSquare /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">留言数</span>
          <span class="stat-card__value">{{ stats.totalComments || 0 }}</span>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content-grid">
      <!-- 最近文章 -->
      <div class="content-card">
        <div class="content-card__header">
          <h2 class="content-card__title">最近文章</h2>
          <router-link to="/admin/posts" class="content-card__link">查看全部</router-link>
        </div>
        <div class="content-card__body">
          <div v-if="stats.recentPosts && stats.recentPosts.length > 0" class="post-list">
            <div
              v-for="post in stats.recentPosts"
              :key="post.id"
              class="post-item"
            >
              <div class="post-item__cover">
                <el-icon :size="16"><Document /></el-icon>
              </div>
              <div class="post-item__info">
                <h3 class="post-item__title">{{ post.title }}</h3>
                <span class="post-item__date">{{ formatDate(post.createTime) }}</span>
              </div>
              <div class="post-item__views">
                <el-icon :size="14"><View /></el-icon>
                <span>{{ post.viewCount || 0 }}</span>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <el-icon :size="40" class="empty-state__icon"><Document /></el-icon>
            <p class="empty-state__text">暂无文章</p>
            <router-link to="/admin/posts" class="empty-state__action">去写一篇</router-link>
          </div>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="content-card">
        <div class="content-card__header">
          <h2 class="content-card__title">快捷操作</h2>
        </div>
        <div class="content-card__body">
          <div class="quick-actions">
            <router-link to="/admin/posts" class="quick-action">
              <div class="quick-action__icon quick-action__icon--blue">
                <el-icon :size="20"><Document /></el-icon>
              </div>
              <span class="quick-action__label">写文章</span>
            </router-link>
            <router-link to="/admin/photos" class="quick-action">
              <div class="quick-action__icon quick-action__icon--emerald">
                <el-icon :size="20"><Picture /></el-icon>
              </div>
              <span class="quick-action__label">管理照片</span>
            </router-link>
            <router-link to="/admin/comments" class="quick-action">
              <div class="quick-action__icon quick-action__icon--violet">
                <el-icon :size="20"><Message /></el-icon>
              </div>
              <span class="quick-action__label">回复留言</span>
            </router-link>
            <router-link to="/admin/settings" class="quick-action">
              <div class="quick-action__icon quick-action__icon--amber">
                <el-icon :size="20"><Setting /></el-icon>
              </div>
              <span class="quick-action__label">系统设置</span>
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Document, View, User, ChatLineSquare, Picture, Setting } from '@element-plus/icons-vue'
import request from '@/utils/request'

const username = ref('')
const currentDate = ref('')
const stats = ref({
  totalPosts: 0,
  totalViews: 0,
  totalUsers: 0,
  totalComments: 0,
  recentPosts: []
})

onMounted(() => {
  username.value = localStorage.getItem('nickname') || localStorage.getItem('username') || '管理员'
  currentDate.value = new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
  fetchDashboardStats()
})

async function fetchDashboardStats() {
  try {
    const response = await request.get('/admin/dashboard')
    if (response.data) {
      stats.value = response.data
    }
  } catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
}

function formatNumber(num) {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}-${day}`
}
</script>

<style scoped>
.dashboard {
  width: 100%;
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 32px;
}

.welcome-title {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.025em;
}

.welcome-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin-top: 4px;
}

.welcome-date {
  font-size: 13px;
  color: #9ca3af;
  background: #f3f4f6;
  padding: 6px 14px;
  border-radius: 20px;
  white-space: nowrap;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.2s ease;
}

.stat-card:hover {
  border-color: #e5e7eb;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.stat-card__icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card--blue .stat-card__icon {
  background: #eff6ff;
  color: #3b82f6;
}

.stat-card--emerald .stat-card__icon {
  background: #ecfdf5;
  color: #10b981;
}

.stat-card--violet .stat-card__icon {
  background: #f5f3ff;
  color: #8b5cf6;
}

.stat-card--amber .stat-card__icon {
  background: #fffbeb;
  color: #f59e0b;
}

.stat-card__content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-card__label {
  font-size: 13px;
  color: #6b7280;
}

.stat-card__value {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.025em;
  line-height: 1.2;
}

/* 内容区域 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.content-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
}

.content-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px 0;
}

.content-card__title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}

.content-card__link {
  font-size: 13px;
  color: #3b82f6;
  text-decoration: none;
  transition: color 0.15s;
}

.content-card__link:hover {
  color: #2563eb;
}

.content-card__body {
  padding: 16px 24px 24px;
}

/* 文章列表 */
.post-list {
  display: flex;
  flex-direction: column;
}

.post-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f3f4f6;
  transition: background 0.15s;
}

.post-item:last-child {
  border-bottom: none;
}

.post-item__cover {
  width: 36px;
  height: 36px;
  background: #f3f4f6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  flex-shrink: 0;
}

.post-item__info {
  flex: 1;
  min-width: 0;
}

.post-item__title {
  font-size: 14px;
  font-weight: 500;
  color: #111827;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.post-item__date {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 2px;
  display: block;
}

.post-item__views {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #9ca3af;
  flex-shrink: 0;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px 0;
}

.empty-state__icon {
  color: #d1d5db;
  margin-bottom: 12px;
}

.empty-state__text {
  font-size: 14px;
  color: #9ca3af;
  margin-bottom: 12px;
}

.empty-state__action {
  font-size: 13px;
  color: #3b82f6;
  text-decoration: none;
  padding: 6px 16px;
  border: 1px solid #3b82f6;
  border-radius: 6px;
  transition: all 0.15s;
}

.empty-state__action:hover {
  background: #3b82f6;
  color: #ffffff;
}

/* 快捷操作 */
.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.quick-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px 12px;
  border-radius: 10px;
  text-decoration: none;
  transition: all 0.2s ease;
  background: #fafafa;
}

.quick-action:hover {
  background: #f3f4f6;
}

.quick-action__icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-action__icon--blue {
  background: #eff6ff;
  color: #3b82f6;
}

.quick-action__icon--emerald {
  background: #ecfdf5;
  color: #10b981;
}

.quick-action__icon--violet {
  background: #f5f3ff;
  color: #8b5cf6;
}

.quick-action__icon--amber {
  background: #fffbeb;
  color: #f59e0b;
}

.quick-action__label {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

/* 移动端适配 */
@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .welcome-section {
    flex-direction: column;
    gap: 12px;
  }

  .welcome-title {
    font-size: 20px;
  }

  .content-grid {
    grid-template-columns: 1fr;
  }

  .stat-card {
    padding: 16px;
  }

  .stat-card__value {
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    grid-template-columns: 1fr 1fr;
    gap: 8px;
  }

  .quick-action {
    padding: 16px 8px;
  }
}
</style>
