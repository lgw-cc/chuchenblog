<template>
  <div class="links-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">友链管理</h1>
        <p class="page-subtitle">管理友情链接申请和已通过的友链</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card stat-card--blue">
        <div class="stat-card__icon">
          <el-icon :size="20"><Link /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">全部友链</span>
          <span class="stat-card__value">{{ totalCount }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--amber">
        <div class="stat-card__icon">
          <el-icon :size="20"><Clock /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">待审核</span>
          <span class="stat-card__value">{{ pendingCount }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--emerald">
        <div class="stat-card__icon">
          <el-icon :size="20"><Check /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">已通过</span>
          <span class="stat-card__value">{{ approvedCount }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--gray">
        <div class="stat-card__icon">
          <el-icon :size="20"><Lock /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">已停用</span>
          <span class="stat-card__value">{{ disabledCount }}</span>
        </div>
      </div>
    </div>

    <!-- 筛选标签 -->
    <div class="filter-chips">
      <button
        :class="['filter-chip', activeTab === 'all' && 'filter-chip--active']"
        @click="activeTab = 'all'"
      >
        全部
        <span class="filter-chip__count">{{ totalCount }}</span>
      </button>
      <button
        :class="['filter-chip', activeTab === 'pending' && 'filter-chip--active filter-chip--amber']"
        @click="activeTab = 'pending'"
      >
        待审核
        <span class="filter-chip__count">{{ pendingCount }}</span>
      </button>
      <button
        :class="['filter-chip', activeTab === 'approved' && 'filter-chip--active filter-chip--emerald']"
        @click="activeTab = 'approved'"
      >
        已通过
        <span class="filter-chip__count">{{ approvedCount }}</span>
      </button>
      <button
        :class="['filter-chip', activeTab === 'disabled' && 'filter-chip--active filter-chip--gray']"
        @click="activeTab = 'disabled'"
      >
        已停用
        <span class="filter-chip__count">{{ disabledCount }}</span>
      </button>
    </div>

    <!-- 数据列表 -->
    <div class="data-card">
      <!-- 桌面端表格 -->
      <div v-if="filteredLinks.length > 0" class="desktop-only">
        <table class="data-table">
          <thead>
            <tr>
              <th class="data-table__th">站点名称</th>
              <th class="data-table__th">站点描述</th>
              <th class="data-table__th">站点链接</th>
              <th class="data-table__th">状态</th>
              <th class="data-table__th">申请时间</th>
              <th class="data-table__th data-table__th--right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="link in filteredLinks" :key="link.id" class="data-table__row">
              <td class="data-table__td">
                <span class="data-table__title">{{ link.siteName }}</span>
              </td>
              <td class="data-table__td">
                <span class="data-table__content">{{ link.siteDescript }}</span>
              </td>
              <td class="data-table__td">
                <a :href="link.siteUrl" target="_blank" class="url-link">{{ link.siteUrl }}</a>
              </td>
              <td class="data-table__td">
                <span :class="['tag', getStatusClass(link.status)]">
                  {{ getStatusText(link.status) }}
                </span>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ formatDate(link.createTime) }}</span>
              </td>
              <td class="data-table__td data-table__td--right">
                <div class="row-actions">
                  <button
                    v-if="link.status === 0"
                    class="row-action row-action--success"
                    @click="handleApprove(link)"
                    title="通过"
                  >
                    <el-icon :size="14"><Check /></el-icon>
                  </button>
                  <button
                    v-if="link.status === 1"
                    class="row-action row-action--warning"
                    @click="handleDisable(link)"
                    title="停用"
                  >
                    <el-icon :size="14"><Lock /></el-icon>
                  </button>
                  <button
                    v-if="link.status === 2"
                    class="row-action row-action--primary"
                    @click="handleEnable(link)"
                    title="启用"
                  >
                    <el-icon :size="14"><Unlock /></el-icon>
                  </button>
                  <button
                    class="row-action row-action--danger"
                    @click="handleReject(link)"
                    title="删除"
                  >
                    <el-icon :size="14"><Delete /></el-icon>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 移动端卡片 -->
      <div v-if="filteredLinks.length > 0" class="mobile-list mobile-only">
        <div
          v-for="link in filteredLinks"
          :key="link.id"
          class="mobile-card"
        >
          <div class="mobile-card__header">
            <h3 class="mobile-card__title">{{ link.siteName }}</h3>
            <span :class="['tag tag--sm', getStatusClass(link.status)]">
              {{ getStatusText(link.status) }}
            </span>
          </div>
          <p class="mobile-card__desc">{{ link.siteDescript }}</p>
          <a :href="link.siteUrl" target="_blank" class="mobile-card__url">{{ link.siteUrl }}</a>
          <span class="mobile-card__date">{{ formatDate(link.createTime) }}</span>
          <div class="mobile-card__actions">
            <button
              v-if="link.status === 0"
              class="btn btn--success btn--sm"
              @click="handleApprove(link)"
            >通过</button>
            <button
              v-if="link.status === 1"
              class="btn btn--warning btn--sm"
              @click="handleDisable(link)"
            >停用</button>
            <button
              v-if="link.status === 2"
              class="btn btn--primary btn--sm"
              @click="handleEnable(link)"
            >启用</button>
            <button
              class="btn btn--danger btn--sm"
              @click="handleReject(link)"
            >删除</button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="filteredLinks.length === 0" class="empty-state">
        <el-icon :size="40" class="empty-state__icon"><Link /></el-icon>
        <p class="empty-state__text">{{ getEmptyDescription() }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Link, Clock, Check, Delete, Lock, Unlock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const activeTab = ref('all')
const links = ref([])

const totalCount = computed(() => links.value.length)
const pendingCount = computed(() => links.value.filter(l => l.status === 0).length)
const approvedCount = computed(() => links.value.filter(l => l.status === 1).length)
const disabledCount = computed(() => links.value.filter(l => l.status === 2).length)

const filteredLinks = computed(() => {
  if (activeTab.value === 'pending') {
    return links.value.filter(l => l.status === 0)
  } else if (activeTab.value === 'approved') {
    return links.value.filter(l => l.status === 1)
  } else if (activeTab.value === 'disabled') {
    return links.value.filter(l => l.status === 2)
  }
  return links.value
})

const getStatusClass = (status) => {
  switch (status) {
    case 0: return 'tag--amber'
    case 1: return 'tag--green'
    case 2: return 'tag--gray'
    default: return 'tag--gray'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '待审核'
    case 1: return '已通过'
    case 2: return '已停用'
    default: return '未知'
  }
}

const getEmptyDescription = () => {
  switch (activeTab.value) {
    case 'pending': return '暂无待审核申请'
    case 'approved': return '暂无已通过友链'
    case 'disabled': return '暂无已停用友链'
    default: return '暂无友链'
  }
}

const handleApprove = async (link) => {
  try {
    await ElMessageBox.confirm('确定要通过这条友链申请吗？', '确认通过', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    const response = await request.put(`/friend-links/${link.id}/status`, { status: 1 })
    if (response.code === 200) {
      ElMessage.success('审核通过成功')
      loadLinks()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDisable = async (link) => {
  try {
    await ElMessageBox.confirm('确定要停用这条友链吗？停用后前端将不再显示。', '确认停用', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await request.put(`/friend-links/${link.id}/status`, { status: 2 })
    if (response.code === 200) {
      ElMessage.success('停用成功')
      loadLinks()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleEnable = async (link) => {
  try {
    await ElMessageBox.confirm('确定要启用这条友链吗？启用后前端将重新显示。', '确认启用', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    const response = await request.put(`/friend-links/${link.id}/status`, { status: 1 })
    if (response.code === 200) {
      ElMessage.success('启用成功')
      loadLinks()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleReject = async (link) => {
  try {
    await ElMessageBox.confirm('确定要删除这条友链吗？', '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await request.delete(`/friend-links/${link.id}`)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadLinks()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const loadLinks = async () => {
  try {
    const response = await request.get('/friend-links/admin')
    if (response.data) {
      links.value = response.data.map(link => ({
        ...link,
        status: parseInt(link.status) || 0
      }))
    }
  } catch (error) {
    console.error('加载友链失败:', error)
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  try {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return '-'
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    const h = String(date.getHours()).padStart(2, '0')
    const min = String(date.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${d} ${h}:${min}`
  } catch (e) {
    return '-'
  }
}

onMounted(() => {
  loadLinks()
})
</script>

<style scoped>
/* 页面结构 */
.links-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-header {
  margin-bottom: 4px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.025em;
}

.page-subtitle {
  font-size: 13px;
  color: #9ca3af;
  margin-top: 2px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.stat-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  padding: 18px;
  display: flex;
  align-items: center;
  gap: 14px;
  transition: all 0.2s ease;
}

.stat-card:hover {
  border-color: #e5e7eb;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.stat-card__icon {
  width: 40px;
  height: 40px;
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

.stat-card--amber .stat-card__icon {
  background: #fffbeb;
  color: #f59e0b;
}

.stat-card--emerald .stat-card__icon {
  background: #ecfdf5;
  color: #10b981;
}

.stat-card--gray .stat-card__icon {
  background: #f3f4f6;
  color: #6b7280;
}

.stat-card__content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-card__label {
  font-size: 12px;
  color: #9ca3af;
}

.stat-card__value {
  font-size: 22px;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.025em;
  line-height: 1.2;
}

/* 筛选标签 */
.filter-chips {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.filter-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  border: 1px solid #e5e7eb;
  background: #ffffff;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.15s ease;
}

.filter-chip:hover {
  border-color: #d1d5db;
  color: #374151;
}

.filter-chip--active {
  background: #111827;
  color: #ffffff;
  border-color: #111827;
}

.filter-chip--active.filter-chip--amber {
  background: #f59e0b;
  border-color: #f59e0b;
  color: #ffffff;
}

.filter-chip--active.filter-chip--emerald {
  background: #10b981;
  border-color: #10b981;
  color: #ffffff;
}

.filter-chip--active.filter-chip--gray {
  background: #6b7280;
  border-color: #6b7280;
  color: #ffffff;
}

.filter-chip__count {
  font-size: 11px;
  background: rgba(255, 255, 255, 0.2);
  padding: 1px 6px;
  border-radius: 10px;
}

.filter-chip:not(.filter-chip--active) .filter-chip__count {
  background: #f3f4f6;
  color: #9ca3af;
}

/* 数据卡片 */
.data-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
}

/* 数据表格 */
.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table__th {
  padding: 12px 20px;
  font-size: 12px;
  font-weight: 600;
  color: #6b7280;
  text-align: left;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
}

.data-table__th--right {
  text-align: right;
}

.data-table__row {
  transition: background 0.1s;
}

.data-table__row:hover {
  background: #fafafa;
}

.data-table__td {
  padding: 14px 20px;
  font-size: 13px;
  color: #374151;
  border-bottom: 1px solid #f3f4f6;
}

.data-table__td--right {
  text-align: right;
}

.data-table__row:last-child .data-table__td {
  border-bottom: none;
}

.data-table__title {
  font-weight: 500;
  color: #111827;
  display: block;
}

.data-table__content {
  display: block;
  max-width: 240px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #6b7280;
}

/* 链接 */
.url-link {
  color: #3b82f6;
  text-decoration: none;
  font-size: 13px;
  display: block;
  max-width: 260px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.15s;
}

.url-link:hover {
  color: #2563eb;
  text-decoration: underline;
}

/* 标签 */
.tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.tag--amber {
  background: #fffbeb;
  color: #d97706;
}

.tag--green {
  background: #ecfdf5;
  color: #059669;
}

.tag--gray {
  background: #f3f4f6;
  color: #6b7280;
}

.tag--sm {
  padding: 2px 8px;
  font-size: 11px;
}

/* 行操作按钮 */
.row-actions {
  display: flex;
  gap: 4px;
  justify-content: flex-end;
}

.row-action {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s ease;
}

.row-action--success {
  background: #ecfdf5;
  color: #059669;
}

.row-action--success:hover {
  background: #d1fae5;
}

.row-action--warning {
  background: #fffbeb;
  color: #d97706;
}

.row-action--warning:hover {
  background: #fef3c7;
}

.row-action--primary {
  background: #eff6ff;
  color: #3b82f6;
}

.row-action--primary:hover {
  background: #dbeafe;
}

.row-action--danger {
  background: #fef2f2;
  color: #dc2626;
}

.row-action--danger:hover {
  background: #fee2e2;
}

/* 按钮 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.15s ease;
  white-space: nowrap;
}

.btn--success {
  background: #ecfdf5;
  color: #059669;
  border: 1px solid #a7f3d0;
}

.btn--success:hover {
  background: #d1fae5;
}

.btn--warning {
  background: #fffbeb;
  color: #d97706;
  border: 1px solid #fde68a;
}

.btn--warning:hover {
  background: #fef3c7;
}

.btn--primary {
  background: #eff6ff;
  color: #3b82f6;
  border: 1px solid #bfdbfe;
}

.btn--primary:hover {
  background: #dbeafe;
}

.btn--danger {
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.btn--danger:hover {
  background: #fee2e2;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 64px 24px;
}

.empty-state__icon {
  color: #d1d5db;
  margin-bottom: 12px;
}

.empty-state__text {
  font-size: 14px;
  color: #9ca3af;
}

/* 文本工具类 */
.text-secondary {
  color: #6b7280;
}

/* 响应式显示/隐藏 */
.desktop-only {
  display: block;
}

.mobile-only {
  display: none !important;
}

@media (max-width: 1023px) {
  .desktop-only {
    display: none !important;
  }

  .mobile-only {
    display: flex !important;
  }
}

/* 移动端卡片 */
.mobile-list {
  flex-direction: column;
  gap: 8px;
}

.mobile-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  padding: 14px;
}

.mobile-card__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.mobile-card__title {
  font-size: 14px;
  font-weight: 500;
  color: #111827;
}

.mobile-card__desc {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 6px;
}

.mobile-card__url {
  font-size: 12px;
  color: #3b82f6;
  text-decoration: none;
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 6px;
}

.mobile-card__date {
  font-size: 12px;
  color: #9ca3af;
  display: block;
  margin-bottom: 10px;
}

.mobile-card__actions {
  display: flex;
  gap: 6px;
  padding-top: 10px;
  border-top: 1px solid #f3f4f6;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }

  .stat-card {
    padding: 14px;
  }

  .stat-card__icon {
    width: 36px;
    height: 36px;
  }

  .stat-card__value {
    font-size: 18px;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr 1fr;
    gap: 8px;
  }

  .filter-chips {
    gap: 4px;
  }

  .filter-chip {
    padding: 6px 10px;
    font-size: 12px;
  }

  .mobile-card__actions {
    flex-wrap: wrap;
  }
}
</style>
