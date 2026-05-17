<template>
  <div class="comments-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">{{ isArticleCommentsMode ? '文章评论管理' : '留言板管理' }}</h1>
        <p class="page-subtitle">共 {{ total }} 条留言</p>
      </div>
    </div>

    <!-- 留言板背景设置（仅在留言板模式显示） -->
    <div v-if="!isArticleCommentsMode" class="settings-card">
      <div class="settings-card__header">
        <div class="settings-card__icon settings-card__icon--emerald">
          <el-icon :size="18"><Picture /></el-icon>
        </div>
        <div>
          <h2 class="settings-card__title">留言板背景</h2>
          <p class="settings-card__desc">设置留言板的背景图片或视频</p>
        </div>
      </div>
      <div class="settings-card__body">
        <div class="form-group">
          <label class="form-label">当前背景</label>
          <div v-if="messagesBackgroundUrl" class="bg-preview">
            <video
              v-if="isVideo(messagesBackgroundUrl)"
              :src="messagesBackgroundUrl"
              class="bg-preview__media"
              autoplay
              muted
              loop
              playsinline
            />
            <img
              v-else
              :src="messagesBackgroundUrl"
              alt="留言板背景"
              class="bg-preview__media"
            />
            <div class="bg-preview__overlay">
              <span class="bg-preview__badge">当前使用中</span>
            </div>
          </div>
          <div v-else class="bg-empty">
            <el-icon :size="32" class="bg-empty__icon"><Picture /></el-icon>
            <p class="bg-empty__text">暂未设置背景，将使用默认渐变</p>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">上传新背景</label>
          <el-upload
            class="upload-area"
            action="/api/admin/upload"
            :headers="{ Authorization: `Bearer ${authStore.token}` }"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :limit="1"
            :auto-upload="true"
            accept="image/*,video/mp4"
          >
            <div class="upload-area__trigger">
              <el-icon :size="24" class="upload-area__icon"><Plus /></el-icon>
              <span class="upload-area__text">点击上传</span>
              <span class="upload-area__hint">支持 JPG/PNG/MP4，不超过 50MB</span>
            </div>
          </el-upload>
        </div>

        <div class="form-group">
          <label class="form-label">背景 URL</label>
          <input
            v-model="messagesBackgroundUrl"
            type="text"
            class="form-input"
            placeholder="或直接输入背景资源的 URL"
          />
        </div>

        <div class="form-actions">
          <button class="btn btn--primary" @click="saveMessagesBackground" :disabled="bgLoading">
            {{ bgLoading ? '保存中...' : '保存背景' }}
          </button>
          <button class="btn btn--danger" @click="clearMessagesBackground">清除背景</button>
        </div>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="data-card">
      <!-- 搜索栏 -->
      <div class="data-card__toolbar">
        <div class="search-input">
          <el-icon class="search-input__icon"><Search /></el-icon>
          <input
            v-model="searchQuery"
            type="text"
            class="search-input__field"
            placeholder="搜索留言内容或访客昵称..."
            @keyup.enter="fetchComments"
          />
        </div>
      </div>

      <!-- 桌面端表格 -->
      <div v-if="comments.length > 0" class="desktop-only">
        <table class="data-table">
          <thead>
            <tr>
              <th class="data-table__th">留言者</th>
              <th class="data-table__th">邮箱</th>
              <th class="data-table__th">留言内容</th>
              <th class="data-table__th">类型</th>
              <th class="data-table__th">时间</th>
              <th class="data-table__th data-table__th--right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="comment in comments" :key="comment.id" class="data-table__row">
              <td class="data-table__td">
                <div class="comment-user">
                  <div class="comment-user__avatar">
                    {{ getAvatarInitial(comment.nickname) }}
                  </div>
                  <span class="comment-user__name">{{ comment.nickname }}</span>
                </div>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ comment.email || '-' }}</span>
              </td>
              <td class="data-table__td">
                <span class="data-table__content" :title="comment.content">{{ comment.content }}</span>
              </td>
              <td class="data-table__td">
                <span :class="['tag', comment.isAnonymous ? 'tag--orange' : 'tag--green']">
                  {{ comment.isAnonymous ? '匿名' : '实名' }}
                </span>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ formatDate(comment.createTime) }}</span>
              </td>
              <td class="data-table__td data-table__td--right">
                <button class="row-action row-action--danger" @click="handleDeleteComment(comment)" title="删除">
                  <el-icon :size="15"><Delete /></el-icon>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 移动端卡片 -->
      <div v-if="comments.length > 0" class="mobile-list mobile-only">
        <div
          v-for="comment in comments"
          :key="comment.id"
          class="mobile-card"
        >
          <div class="mobile-card__header">
            <div class="comment-user">
              <div class="comment-user__avatar comment-user__avatar--sm">
                {{ getAvatarInitial(comment.nickname) }}
              </div>
              <div class="comment-user__info">
                <span class="comment-user__name">{{ comment.nickname }}</span>
                <span class="comment-user__email">{{ comment.email || '-' }}</span>
              </div>
            </div>
            <span :class="['tag tag--sm', comment.isAnonymous ? 'tag--orange' : 'tag--green']">
              {{ comment.isAnonymous ? '匿名' : '实名' }}
            </span>
          </div>
          <p class="mobile-card__content">{{ comment.content }}</p>
          <div class="mobile-card__footer">
            <span class="text-muted">{{ formatDate(comment.createTime) }}</span>
            <button class="btn btn--danger btn--sm" @click="handleDeleteComment(comment)">删除</button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="comments.length === 0" class="empty-state">
        <el-icon :size="40" class="empty-state__icon"><Message /></el-icon>
        <p class="empty-state__text">暂无留言</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar" v-if="total > 0">
      <span class="pagination-info">共 {{ total }} 条</span>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="sizes, prev, pager, next"
        :total="total"
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete, Picture, Plus, Message } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useAuthStore } from '@/stores/auth'
import { useRoute } from 'vue-router'

const authStore = useAuthStore()
const route = useRoute()

const currentArticleId = ref(null)
const comments = ref([])
const searchQuery = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const messagesBackgroundUrl = ref('')
const bgLoading = ref(false)

const isArticleCommentsMode = computed(() => {
  return !!currentArticleId.value
})

const isVideo = (url) => {
  return url && url.toLowerCase().endsWith('.mp4')
}

const loadMessagesBackground = async () => {
  try {
    const response = await request.get('/admin/config/messages-bg')
    if (response && response.code === 200 && response.data) {
      messagesBackgroundUrl.value = response.data
    }
  } catch (error) {
    console.error('加载留言板背景失败:', error)
  }
}

const saveMessagesBackground = async () => {
  bgLoading.value = true
  try {
    await request.post('/admin/config/messages-bg', messagesBackgroundUrl.value || '', {
      headers: { 'Content-Type': 'text/plain' }
    })
    ElMessage.success('背景设置已保存')
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存留言板背景失败:', error)
  } finally {
    bgLoading.value = false
  }
}

const clearMessagesBackground = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清除留言板背景吗？清除后将使用默认渐变背景。',
      '清除背景',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    messagesBackgroundUrl.value = ''
    await request.post('/admin/config/messages-bg', '', {
      headers: { 'Content-Type': 'text/plain' }
    })
    ElMessage.success('背景已清除')
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('清除失败')
    }
  }
}

const handleUploadSuccess = (response) => {
  if (response && response.code === 200 && response.data) {
    messagesBackgroundUrl.value = response.data
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('文件上传失败')
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isVideo = file.type === 'video/mp4'
  if (!isImage && !isVideo) {
    ElMessage.error('只能上传图片或MP4视频文件!')
    return false
  }
  if (file.size / 1024 / 1024 >= 50) {
    ElMessage.error('文件大小不能超过50MB!')
    return false
  }
  return true
}

async function fetchComments() {
  try {
    let res
    if (isArticleCommentsMode.value) {
      res = await request.get(`/comments/article/${currentArticleId.value}`)
    } else {
      res = await request.get('/comments/all')
    }

    if (res.data) {
      let data = Array.isArray(res.data) ? res.data : (res.data.records || [])

      if (!isArticleCommentsMode.value) {
        data = data.filter(c => !c.articleId && !c.photoId)
      }

      if (searchQuery.value) {
        const query = searchQuery.value.toLowerCase()
        data = data.filter(c =>
          (c.nickname && c.nickname.toLowerCase().includes(query)) ||
          (c.content && c.content.toLowerCase().includes(query))
        )
      }

      comments.value = data
      total.value = data.length
    }
  } catch (err) {
    ElMessage.error(isArticleCommentsMode.value ? '获取文章评论失败' : '获取留言列表失败')
    console.error('获取评论列表失败:', err)
  }
}

async function handleDeleteComment(comment) {
  try {
    await ElMessageBox.confirm(
      `确定要删除这条留言吗？\n\n留言者：${comment.nickname}\n内容：${comment.content.substring(0, 50)}${comment.content.length > 50 ? '...' : ''}`,
      '删除留言',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
    await request.delete(`/comments/${comment.id}`)
    ElMessage.success('留言删除成功')
    fetchComments()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('留言删除失败')
    }
  }
}

function handleSizeChange(size) {
  pageSize.value = size
  fetchComments()
}

function handleCurrentChange(current) {
  currentPage.value = current
  fetchComments()
}

function getAvatarInitial(nickname) {
  if (!nickname) return '?'
  return nickname.charAt(0).toUpperCase()
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}`
}

onMounted(() => {
  const articleId = route.params.articleId
  if (articleId) {
    currentArticleId.value = parseInt(articleId, 10)
  }

  fetchComments()

  if (!isArticleCommentsMode.value) {
    loadMessagesBackground()
  }
})
</script>

<style scoped>
/* 页面结构 */
.comments-page {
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

/* 设置卡片 */
.settings-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
}

.settings-card__header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 24px;
  border-bottom: 1px solid #f3f4f6;
}

.settings-card__icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.settings-card__icon--emerald {
  background: #ecfdf5;
  color: #10b981;
}

.settings-card__title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}

.settings-card__desc {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 1px;
}

.settings-card__body {
  padding: 24px;
}

/* 表单 */
.form-group {
  margin-bottom: 20px;
}

.form-group:last-of-type {
  margin-bottom: 0;
}

.form-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 6px;
}

.form-input {
  width: 100%;
  padding: 9px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 13px;
  color: #111827;
  background: #ffffff;
  outline: none;
  transition: border-color 0.15s, box-shadow 0.15s;
}

.form-input::placeholder {
  color: #9ca3af;
}

.form-input:focus {
  border-color: #111827;
  box-shadow: 0 0 0 3px rgba(17, 24, 39, 0.06);
}

.form-actions {
  display: flex;
  gap: 8px;
  padding-top: 8px;
}

/* 按钮 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.15s ease;
  white-space: nowrap;
}

.btn--primary {
  background: #111827;
  color: #ffffff;
}

.btn--primary:hover {
  background: #374151;
}

.btn--danger {
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.btn--danger:hover {
  background: #fee2e2;
}

.btn--sm {
  padding: 4px 10px;
  font-size: 12px;
  border-radius: 6px;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 背景预览 */
.bg-preview {
  position: relative;
  width: 100%;
  max-width: 400px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
}

.bg-preview__media {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
}

.bg-preview__overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 8px 12px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.5));
}

.bg-preview__badge {
  font-size: 11px;
  font-weight: 500;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(4px);
  padding: 3px 10px;
  border-radius: 12px;
}

.bg-empty {
  width: 100%;
  max-width: 400px;
  height: 160px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f9fafb;
  border: 1px dashed #e5e7eb;
  border-radius: 8px;
}

.bg-empty__icon {
  color: #d1d5db;
  margin-bottom: 8px;
}

.bg-empty__text {
  font-size: 13px;
  color: #9ca3af;
}

/* 上传区域 */
.upload-area :deep(.el-upload) {
  width: 100%;
}

.upload-area :deep(.el-upload-dragger) {
  width: 100%;
}

.upload-area__trigger {
  width: 100%;
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  border: 1px dashed #d1d5db;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s;
  background: #fafafa;
}

.upload-area__trigger:hover {
  border-color: #9ca3af;
  background: #f3f4f6;
}

.upload-area__icon {
  color: #9ca3af;
}

.upload-area__text {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.upload-area__hint {
  font-size: 12px;
  color: #9ca3af;
}

/* 数据卡片 */
.data-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
}

.data-card__toolbar {
  padding: 16px 20px;
  border-bottom: 1px solid #f3f4f6;
}

/* 搜索框 */
.search-input {
  position: relative;
  width: 300px;
}

.search-input__icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #9ca3af;
  font-size: 15px;
}

.search-input__field {
  width: 100%;
  padding: 8px 12px 8px 36px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 13px;
  color: #111827;
  background: #ffffff;
  outline: none;
  transition: border-color 0.15s;
}

.search-input__field::placeholder {
  color: #9ca3af;
}

.search-input__field:focus {
  border-color: #111827;
  box-shadow: 0 0 0 3px rgba(17, 24, 39, 0.06);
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

.data-table__content {
  display: block;
  max-width: 320px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 用户信息 */
.comment-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-user__avatar {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: linear-gradient(135deg, #3b82f6, #8b5cf6);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.comment-user__avatar--sm {
  width: 28px;
  height: 28px;
  font-size: 11px;
}

.comment-user__name {
  font-size: 13px;
  font-weight: 500;
  color: #111827;
}

.comment-user__email {
  font-size: 12px;
  color: #9ca3af;
  display: block;
}

.comment-user__info {
  display: flex;
  flex-direction: column;
  gap: 1px;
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

.tag--orange {
  background: #fff7ed;
  color: #ea580c;
}

.tag--green {
  background: #ecfdf5;
  color: #059669;
}

.tag--sm {
  padding: 2px 8px;
  font-size: 11px;
}

/* 行操作按钮 */
.row-action {
  width: 30px;
  height: 30px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s ease;
}

.row-action--danger {
  background: #fef2f2;
  color: #dc2626;
}

.row-action--danger:hover {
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

/* 分页栏 */
.pagination-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
}

.pagination-info {
  font-size: 13px;
  color: #9ca3af;
}

/* 文本工具类 */
.text-secondary {
  color: #6b7280;
}

.text-muted {
  color: #9ca3af;
  font-size: 12px;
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
  margin-bottom: 10px;
}

.mobile-card__content {
  font-size: 13px;
  color: #374151;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.mobile-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f3f4f6;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .search-input {
    width: 100%;
  }

  .settings-card__header {
    padding: 16px 18px;
  }

  .settings-card__body {
    padding: 18px;
  }

  .bg-preview,
  .bg-empty {
    max-width: 100%;
  }
}
</style>
