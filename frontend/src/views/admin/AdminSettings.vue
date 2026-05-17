<template>
  <div class="settings-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">系统设置</h1>
        <p class="page-subtitle">管理网站的基本配置和外观</p>
      </div>
    </div>

    <!-- 首页标语 -->
    <div class="settings-card">
      <div class="settings-card__header">
        <div class="settings-card__icon settings-card__icon--blue">
          <el-icon :size="18"><Edit /></el-icon>
        </div>
        <div>
          <h2 class="settings-card__title">首页标语</h2>
          <p class="settings-card__desc">设置首页展示的标语文字</p>
        </div>
      </div>
      <div class="settings-card__body">
        <div class="form-group">
          <label class="form-label">标语内容</label>
          <textarea
            v-model="homeSlogan"
            class="form-textarea"
            placeholder="请输入首页显示的标语..."
            rows="4"
          ></textarea>
        </div>
        <div class="form-actions">
          <button class="btn btn--primary" @click="saveHomeSlogan" :disabled="sloganLoading">
            {{ sloganLoading ? '保存中...' : '保存标语' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 首页背景 -->
    <div class="settings-card">
      <div class="settings-card__header">
        <div class="settings-card__icon settings-card__icon--emerald">
          <el-icon :size="18"><Picture /></el-icon>
        </div>
        <div>
          <h2 class="settings-card__title">首页背景</h2>
          <p class="settings-card__desc">设置首页的背景图片或视频</p>
        </div>
      </div>
      <div class="settings-card__body">
        <!-- 当前背景预览 -->
        <div class="form-group">
          <label class="form-label">当前背景</label>
          <div v-if="homeBackgroundUrl" class="bg-preview">
            <video
              v-if="isVideo(homeBackgroundUrl)"
              :src="homeBackgroundUrl"
              class="bg-preview__media"
              autoplay
              muted
              loop
              playsinline
            />
            <img
              v-else
              :src="homeBackgroundUrl"
              alt="首页背景"
              class="bg-preview__media"
            />
            <div class="bg-preview__overlay">
              <span class="bg-preview__badge">当前使用中</span>
            </div>
          </div>
          <div v-else class="bg-empty">
            <el-icon :size="32" class="bg-empty__icon"><Picture /></el-icon>
            <p class="bg-empty__text">暂未设置背景</p>
          </div>
        </div>

        <!-- 上传区域 -->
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

        <!-- 手动输入 URL -->
        <div class="form-group">
          <label class="form-label">背景 URL</label>
          <input
            v-model="homeBackgroundUrl"
            type="text"
            class="form-input"
            placeholder="或直接输入背景资源的 URL"
          />
        </div>

        <div class="form-actions">
          <button class="btn btn--primary" @click="saveHomeBackground" :disabled="bgLoading">
            {{ bgLoading ? '保存中...' : '保存背景' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 基本设置 -->
    <div class="settings-card">
      <div class="settings-card__header">
        <div class="settings-card__icon settings-card__icon--violet">
          <el-icon :size="18"><Setting /></el-icon>
        </div>
        <div>
          <h2 class="settings-card__title">基本设置</h2>
          <p class="settings-card__desc">配置网站的标题、描述等基本信息</p>
        </div>
      </div>
      <div class="settings-card__body">
        <div class="form-group">
          <label class="form-label">网站标题</label>
          <input
            v-model="settings.siteTitle"
            type="text"
            class="form-input"
            placeholder="请输入网站标题"
          />
        </div>
        <div class="form-group">
          <label class="form-label">网站描述</label>
          <textarea
            v-model="settings.siteDescription"
            class="form-textarea"
            placeholder="请输入网站描述"
            rows="3"
          ></textarea>
        </div>
        <div class="form-row">
          <div class="form-group form-group--half">
            <label class="form-label">网站关键词</label>
            <input
              v-model="settings.siteKeywords"
              type="text"
              class="form-input"
              placeholder="多个关键词用逗号分隔"
            />
          </div>
          <div class="form-group form-group--half">
            <label class="form-label">联系邮箱</label>
            <input
              v-model="settings.contactEmail"
              type="email"
              class="form-input"
              placeholder="admin@example.com"
            />
          </div>
        </div>
        <div class="form-actions">
          <button class="btn btn--primary" @click="saveSettings">
            保存设置
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSiteConfig, updateSiteConfig } from '@/api/config'
import { useAuthStore } from '@/stores/auth'
import { Edit, Picture, Setting, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const authStore = useAuthStore()
const homeSlogan = ref('')
const homeBackgroundUrl = ref('')
const sloganLoading = ref(false)
const bgLoading = ref(false)

const settings = ref({
  siteTitle: '个人博客',
  siteDescription: '记录生活和技术',
  siteKeywords: '博客,技术,生活',
  contactEmail: 'admin@example.com'
})

const isVideo = (url) => {
  return url && url.toLowerCase().endsWith('.mp4')
}

const loadHomeSlogan = async () => {
  try {
    const response = await getSiteConfig('home_slogan')
    if (response.data) {
      homeSlogan.value = response.data.configValue
    }
  } catch (error) {
    console.error('加载首页标语失败:', error)
  }
}

const loadHomeBackground = async () => {
  try {
    const response = await request.get('/admin/config/home-bg')
    if (response && response.code === 200 && response.data) {
      homeBackgroundUrl.value = response.data
    }
  } catch (error) {
    console.error('加载首页背景失败:', error)
    ElMessage.error('加载首页背景失败')
  }
}

const saveHomeSlogan = async () => {
  sloganLoading.value = true
  try {
    await updateSiteConfig('home_slogan', homeSlogan.value)
    ElMessage.success('配置已更新')
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存首页标语失败:', error)
  } finally {
    sloganLoading.value = false
  }
}

const saveHomeBackground = async () => {
  bgLoading.value = true
  try {
    await request.post('/admin/config/home-bg', homeBackgroundUrl.value, {
      headers: { 'Content-Type': 'text/plain' }
    })
    ElMessage.success('配置已更新')
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存首页背景失败:', error)
  } finally {
    bgLoading.value = false
  }
}

const handleUploadSuccess = (response) => {
  if (response && response.code === 200 && response.data) {
    homeBackgroundUrl.value = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败: ' + (response.message || '未知错误'))
  }
}

const handleUploadError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('上传失败')
}

const beforeUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/webp', 'video/mp4']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只能上传 JPG、PNG、WebP 图片或 MP4 视频')
    return false
  }
  if (file.size / 1024 / 1024 >= 50) {
    ElMessage.error('文件大小不能超过 50MB')
    return false
  }
  return true
}

const loadBasicSettings = async () => {
  try {
    const keys = ['site_title', 'site_description', 'site_keywords', 'contact_email']
    const results = await Promise.all(keys.map(key => getSiteConfig(key)))

    results.forEach((response, index) => {
      if (response.data && response.data.configValue) {
        const key = keys[index]
        if (key === 'site_title') settings.value.siteTitle = response.data.configValue
        else if (key === 'site_description') settings.value.siteDescription = response.data.configValue
        else if (key === 'site_keywords') settings.value.siteKeywords = response.data.configValue
        else if (key === 'contact_email') settings.value.contactEmail = response.data.configValue
      }
    })
  } catch (error) {
    console.error('加载基本设置失败:', error)
  }
}

const saveSettings = async () => {
  try {
    await Promise.all([
      updateSiteConfig('site_title', settings.value.siteTitle),
      updateSiteConfig('site_description', settings.value.siteDescription),
      updateSiteConfig('site_keywords', settings.value.siteKeywords),
      updateSiteConfig('contact_email', settings.value.contactEmail)
    ])
    ElMessage.success('设置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存设置失败:', error)
  }
}

onMounted(() => {
  loadHomeSlogan()
  loadHomeBackground()
  loadBasicSettings()
})
</script>

<style scoped>
/* 页面结构 */
.settings-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 800px;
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

.settings-card__icon--blue {
  background: #eff6ff;
  color: #3b82f6;
}

.settings-card__icon--emerald {
  background: #ecfdf5;
  color: #10b981;
}

.settings-card__icon--violet {
  background: #f5f3ff;
  color: #8b5cf6;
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

.form-input,
.form-textarea {
  width: 100%;
  padding: 9px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 13px;
  color: #111827;
  background: #ffffff;
  outline: none;
  transition: border-color 0.15s, box-shadow 0.15s;
  font-family: inherit;
}

.form-input::placeholder,
.form-textarea::placeholder {
  color: #9ca3af;
}

.form-input:focus,
.form-textarea:focus {
  border-color: #111827;
  box-shadow: 0 0 0 3px rgba(17, 24, 39, 0.06);
}

.form-textarea {
  resize: vertical;
  min-height: 80px;
}

.form-row {
  display: flex;
  gap: 16px;
}

.form-group--half {
  flex: 1;
}

.form-actions {
  padding-top: 8px;
}

/* 按钮 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 18px;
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

/* 移动端适配 */
@media (max-width: 768px) {
  .settings-page {
    gap: 12px;
  }

  .settings-card__header {
    padding: 16px 18px;
  }

  .settings-card__body {
    padding: 18px;
  }

  .form-row {
    flex-direction: column;
    gap: 0;
  }

  .bg-preview,
  .bg-empty {
    max-width: 100%;
  }

  .page-title {
    font-size: 20px;
  }
}
</style>
