<template>
  <div class="music-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">音乐管理</h1>
        <p class="page-subtitle">共 {{ total }} 首音乐</p>
      </div>
      <div class="page-actions">
        <button class="btn btn--primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>
          添加音乐
        </button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card stat-card--purple">
        <div class="stat-card__icon">
          <el-icon :size="20"><Headset /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">全部音乐</span>
          <span class="stat-card__value">{{ total }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--emerald">
        <div class="stat-card__icon">
          <el-icon :size="20"><CircleCheck /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">已启用</span>
          <span class="stat-card__value">{{ enabledCount }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--gray">
        <div class="stat-card__icon">
          <el-icon :size="20"><CircleClose /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">已禁用</span>
          <span class="stat-card__value">{{ disabledCount }}</span>
        </div>
      </div>
    </div>

    <!-- 数据卡片 -->
    <div class="data-card">
      <!-- 桌面端表格 -->
      <div class="desktop-only">
        <table class="data-table" v-if="musicList.length > 0">
          <thead>
            <tr>
              <th class="data-table__th">歌曲标题</th>
              <th class="data-table__th">歌手</th>
              <th class="data-table__th">专辑</th>
              <th class="data-table__th">时长</th>
              <th class="data-table__th">排序</th>
              <th class="data-table__th">状态</th>
              <th class="data-table__th data-table__th--right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="music in musicList" :key="music.id" class="data-table__row">
              <td class="data-table__td">
                <div class="music-info">
                  <img v-if="music.coverUrl" :src="music.coverUrl" class="music-cover" alt="封面" />
                  <div v-else class="music-cover music-cover--placeholder">
                    <el-icon><Headset /></el-icon>
                  </div>
                  <span class="data-table__title">{{ music.title }}</span>
                </div>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ music.artist }}</span>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ music.album || '-' }}</span>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ formatDuration(music.duration) }}</span>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ music.sortOrder || 0 }}</span>
              </td>
              <td class="data-table__td">
                <span :class="['tag', music.status === 1 ? 'tag--green' : 'tag--gray']">
                  {{ music.status === 1 ? '启用' : '禁用' }}
                </span>
              </td>
              <td class="data-table__td data-table__td--right">
                <div class="row-actions">
                  <button class="row-action row-action--primary" @click="showEditDialog(music)" title="编辑">
                    <el-icon :size="14"><Edit /></el-icon>
                  </button>
                  <button class="row-action row-action--danger" @click="handleDelete(music)" title="删除">
                    <el-icon :size="14"><Delete /></el-icon>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>

        <!-- 空状态 -->
        <div v-if="musicList.length === 0" class="empty-state">
          <el-icon :size="40" class="empty-state__icon"><Headset /></el-icon>
          <p class="empty-state__text">暂无音乐</p>
          <button class="btn btn--primary btn--sm" @click="showAddDialog">添加音乐</button>
        </div>
      </div>

      <!-- 移动端卡片 -->
      <div class="mobile-list mobile-only">
        <div v-for="music in musicList" :key="music.id" class="mobile-card">
          <div class="mobile-card__header">
            <div class="music-info">
              <img v-if="music.coverUrl" :src="music.coverUrl" class="music-cover" alt="封面" />
              <div v-else class="music-cover music-cover--placeholder">
                <el-icon><Headset /></el-icon>
              </div>
              <div>
                <h3 class="mobile-card__title">{{ music.title }}</h3>
                <p class="text-secondary">{{ music.artist }}</p>
              </div>
            </div>
          </div>
          <div class="mobile-card__meta">
            <span class="text-muted">{{ music.album || '-' }}</span>
            <span class="text-muted">{{ formatDuration(music.duration) }}</span>
            <span :class="['tag tag--sm', music.status === 1 ? 'tag--green' : 'tag--gray']">
              {{ music.status === 1 ? '启用' : '禁用' }}
            </span>
          </div>
          <div class="mobile-card__actions">
            <button class="btn btn--sm btn--primary" @click="showEditDialog(music)">编辑</button>
            <button class="btn btn--sm btn--danger" @click="handleDelete(music)">删除</button>
          </div>
        </div>

        <div v-if="musicList.length === 0" class="empty-state">
          <el-icon :size="40" class="empty-state__icon"><Headset /></el-icon>
          <p class="empty-state__text">暂无音乐</p>
          <button class="btn btn--primary btn--sm" @click="showAddDialog">添加音乐</button>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchMusicList"
        @current-change="fetchMusicList"
      />
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑音乐' : '添加音乐'"
      width="550px"
      class="custom-dialog"
    >
      <el-form :model="formData" label-width="100px" class="custom-form">
        <el-form-item label="歌曲标题" required>
          <el-input v-model="formData.title" placeholder="请输入歌曲标题" />
        </el-form-item>
        <el-form-item label="歌手" required>
          <el-input v-model="formData.artist" placeholder="请输入歌手名称" />
        </el-form-item>
        <el-form-item label="专辑">
          <el-input v-model="formData.album" placeholder="请输入专辑名称" />
        </el-form-item>

        <el-form-item label="音乐来源" required>
          <el-radio-group v-model="urlType" @change="handleUrlTypeChange">
            <el-radio value="upload">上传文件</el-radio>
            <el-radio value="link">输入链接</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="urlType === 'upload'" label="上传音乐" required>
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-exceed="handleExceed"
            accept=".mp3,.wav,.flac,.aac,.ogg,.m4a"
            drag
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              拖拽文件到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 mp3、wav、flac、aac、ogg、m4a 格式
              </div>
            </template>
          </el-upload>
          <div v-if="uploading" class="upload-progress">
            <el-progress :percentage="uploadProgress" :status="uploadStatus" />
          </div>
        </el-form-item>

        <el-form-item v-if="urlType === 'link'" label="音乐链接" required>
          <el-input v-model="formData.url" placeholder="请输入音乐文件URL" />
        </el-form-item>

        <el-form-item label="封面链接">
          <el-input v-model="formData.coverUrl" placeholder="请输入封面图片URL" />
        </el-form-item>
        <el-form-item label="时长(秒)">
          <el-input-number v-model="formData.duration" :min="0" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="btn btn--secondary" @click="dialogVisible = false">取消</button>
        <button class="btn btn--primary" @click="handleSubmit" :disabled="submitting">
          {{ submitting ? '提交中...' : '确定' }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Plus, Headset, Edit, Delete, CircleCheck, CircleClose, UploadFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMusicPage, addMusic, updateMusic, deleteMusic, uploadMusic } from '@/api/music'

const musicList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editingId = ref(null)
const uploadRef = ref(null)

const urlType = ref('upload')
const selectedFile = ref(null)
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadStatus = ref('')

const formData = ref({
  title: '',
  artist: '',
  album: '',
  url: '',
  coverUrl: '',
  duration: 0,
  sortOrder: 0,
  status: 1
})

// 计算统计
const enabledCount = computed(() => musicList.value.filter(m => m.status === 1).length)
const disabledCount = computed(() => musicList.value.filter(m => m.status === 0).length)

function formatDuration(seconds) {
  if (!seconds) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

async function fetchMusicList() {
  loading.value = true
  try {
    const res = await getMusicPage({ pageNum: pageNum.value, pageSize: pageSize.value })
    if (res.data) {
      musicList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取音乐列表失败:', error)
    ElMessage.error('获取音乐列表失败')
  } finally {
    loading.value = false
  }
}

function showAddDialog() {
  isEdit.value = false
  editingId.value = null
  urlType.value = 'upload'
  selectedFile.value = null
  uploading.value = false
  uploadProgress.value = 0
  uploadStatus.value = ''
  formData.value = {
    title: '',
    artist: '',
    album: '',
    url: '',
    coverUrl: '',
    duration: 0,
    sortOrder: 0,
    status: 1
  }
  dialogVisible.value = true
}

function showEditDialog(row) {
  isEdit.value = true
  editingId.value = row.id
  urlType.value = row.url.includes('uploads/') ? 'upload' : 'link'
  selectedFile.value = null
  uploading.value = false
  formData.value = {
    title: row.title,
    artist: row.artist,
    album: row.album,
    url: row.url,
    coverUrl: row.coverUrl,
    duration: row.duration || 0,
    sortOrder: row.sortOrder || 0,
    status: row.status
  }
  dialogVisible.value = true
}

function handleUrlTypeChange() {
  selectedFile.value = null
  if (urlType.value === 'link') {
    formData.value.url = ''
  }
}

function handleFileChange(file) {
  selectedFile.value = file.raw
}

function handleExceed() {
  ElMessage.warning('只能上传一个文件，请先移除已选文件')
}

async function uploadFile() {
  if (!selectedFile.value) {
    ElMessage.warning('请选择要上传的音乐文件')
    return false
  }

  uploading.value = true
  uploadProgress.value = 0
  uploadStatus.value = ''

  try {
    const progressInterval = setInterval(() => {
      if (uploadProgress.value < 90) {
        uploadProgress.value += 10
      }
    }, 200)

    const res = await uploadMusic(selectedFile.value)
    clearInterval(progressInterval)
    uploadProgress.value = 100
    uploadStatus.value = 'success'

    if (res.data && res.data.url) {
      formData.value.url = res.data.url
      if (!formData.value.title && res.data.name) {
        const name = res.data.name.replace(/\.[^/.]+$/, '')
        formData.value.title = name
      }
      return true
    }
    return false
  } catch (error) {
    uploadStatus.value = 'exception'
    ElMessage.error('文件上传失败')
    return false
  } finally {
    uploading.value = false
  }
}

async function handleSubmit() {
  if (!formData.value.title || !formData.value.artist) {
    ElMessage.warning('请填写歌曲标题和歌手')
    return
  }

  if (urlType.value === 'upload') {
    if (!isEdit.value && !selectedFile.value) {
      ElMessage.warning('请选择要上传的音乐文件')
      return
    }
    if (selectedFile.value) {
      const uploadSuccess = await uploadFile()
      if (!uploadSuccess) return
    }
  } else {
    if (!formData.value.url) {
      ElMessage.warning('请输入音乐链接')
      return
    }
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateMusic(editingId.value, formData.value)
      ElMessage.success('更新成功')
    } else {
      await addMusic(formData.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchMusicList()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要删除歌曲 "${row.title}" 吗？`, '确认删除', {
      type: 'warning'
    })
    await deleteMusic(row.id)
    ElMessage.success('删除成功')
    fetchMusicList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchMusicList()
})
</script>

<style scoped>
.music-page {
  padding: 24px;
  max-width: 1200px;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  margin: 0;
  letter-spacing: -0.025em;
}

.page-subtitle {
  font-size: 13px;
  color: #9ca3af;
  margin: 4px 0 0;
}

.page-actions {
  display: flex;
  gap: 8px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 20px;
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

.stat-card--purple .stat-card__icon {
  background: #faf5ff;
  color: #9333ea;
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

/* 音乐信息 */
.music-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.music-cover {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  object-fit: cover;
}

.music-cover--placeholder {
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
}

/* 文本 */
.text-secondary {
  color: #6b7280;
}

.text-muted {
  color: #9ca3af;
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
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.15s ease;
  white-space: nowrap;
}

.btn--sm {
  padding: 5px 12px;
  font-size: 12px;
}

.btn--primary {
  background: #111827;
  color: #ffffff;
}

.btn--primary:hover {
  background: #1f2937;
}

.btn--primary:disabled {
  background: #9ca3af;
  cursor: not-allowed;
}

.btn--secondary {
  background: #f3f4f6;
  color: #374151;
  border: 1px solid #e5e7eb;
}

.btn--secondary:hover {
  background: #e5e7eb;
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
  justify-content: center;
  padding: 60px 20px;
}

.empty-state__icon {
  color: #d1d5db;
  margin-bottom: 12px;
}

.empty-state__text {
  font-size: 14px;
  color: #9ca3af;
  margin: 0 0 16px;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 移动端 */
.mobile-only {
  display: none;
}

@media (max-width: 768px) {
  .desktop-only {
    display: none;
  }

  .mobile-only {
    display: block;
  }

  .mobile-card {
    padding: 16px;
    border-bottom: 1px solid #f3f4f6;
  }

  .mobile-card:last-child {
    border-bottom: none;
  }

  .mobile-card__header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8px;
  }

  .mobile-card__title {
    font-size: 14px;
    font-weight: 600;
    color: #111827;
    margin: 0;
  }

  .mobile-card__meta {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    margin-bottom: 12px;
    font-size: 12px;
  }

  .mobile-card__actions {
    display: flex;
    gap: 8px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .page-header {
    flex-direction: column;
    gap: 12px;
  }
}

/* 对话框样式 */
.custom-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f0f0;
  padding: 16px 20px;
  margin: 0;
}

.custom-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.custom-dialog :deep(.el-dialog__footer) {
  border-top: 1px solid #f0f0f0;
  padding: 16px 20px;
}

.custom-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.custom-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
}

:deep(.el-upload-dragger) {
  padding: 20px;
}

:deep(.el-upload__text) {
  font-size: 14px;
}

:deep(.el-upload__tip) {
  font-size: 12px;
  color: #909399;
}

.upload-progress {
  margin-top: 10px;
  width: 100%;
}
</style>
