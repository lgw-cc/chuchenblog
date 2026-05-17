<template>
  <div class="tags-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">标签管理</h1>
        <p class="page-subtitle">共 {{ tags.length }} 个标签</p>
      </div>
      <button class="btn btn--primary" @click="handleCreateTag">
        <el-icon><Plus /></el-icon>
        新建标签
      </button>
    </div>

    <!-- 数据列表 -->
    <div class="data-card">
      <!-- 桌面端表格 -->
      <div v-if="tags.length > 0" class="desktop-only">
        <table class="data-table">
          <thead>
            <tr>
              <th class="data-table__th">标签名称</th>
              <th class="data-table__th">颜色</th>
              <th class="data-table__th">文章数量</th>
              <th class="data-table__th data-table__th--right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="tag in tags" :key="tag.id" class="data-table__row">
              <td class="data-table__td">
                <span class="tag-preview" :style="{ backgroundColor: tag.color }">
                  {{ tag.name }}
                </span>
              </td>
              <td class="data-table__td">
                <div class="color-cell">
                  <span class="color-dot" :style="{ backgroundColor: tag.color }"></span>
                  <span class="text-secondary">{{ tag.color }}</span>
                </div>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ tag.articleCount || 0 }} 篇</span>
              </td>
              <td class="data-table__td data-table__td--right">
                <div class="row-actions">
                  <button class="row-action row-action--primary" @click="handleEditTag(tag)" title="编辑">
                    <el-icon :size="15"><Edit /></el-icon>
                  </button>
                  <button class="row-action row-action--danger" @click="handleDeleteTag(tag)" title="删除">
                    <el-icon :size="15"><Delete /></el-icon>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 移动端卡片 -->
      <div v-if="tags.length > 0" class="mobile-list mobile-only">
        <div
          v-for="tag in tags"
          :key="tag.id"
          class="mobile-card"
        >
          <div class="mobile-card__header">
            <div class="mobile-card__tag">
              <span class="mobile-card__dot" :style="{ backgroundColor: tag.color }"></span>
              <span class="mobile-card__name">{{ tag.name }}</span>
            </div>
            <span class="mobile-card__count">{{ tag.articleCount || 0 }} 篇</span>
          </div>
          <div class="mobile-card__color">
            <span class="text-muted">{{ tag.color }}</span>
          </div>
          <div class="mobile-card__actions">
            <button class="btn btn--primary btn--sm" @click="handleEditTag(tag)">编辑</button>
            <button class="btn btn--danger btn--sm" @click="handleDeleteTag(tag)">删除</button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="tags.length === 0" class="empty-state">
        <el-icon :size="40" class="empty-state__icon"><Collection /></el-icon>
        <p class="empty-state__text">暂无标签</p>
        <button class="btn btn--primary btn--sm" @click="handleCreateTag">创建第一个标签</button>
      </div>
    </div>

    <!-- 新建/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="420px">
      <div class="modal-body">
        <div class="form-group">
          <label class="form-label">标签名称</label>
          <input
            v-model="tagForm.name"
            type="text"
            class="form-input"
            placeholder="请输入标签名称"
          />
        </div>
        <div class="form-group">
          <label class="form-label">标签颜色</label>
          <div class="color-picker-row">
            <el-color-picker v-model="tagForm.color" />
            <span class="color-picker-value">{{ tagForm.color }}</span>
          </div>
          <div class="color-presets">
            <button
              v-for="preset in colorPresets"
              :key="preset"
              class="color-preset"
              :class="{ 'color-preset--active': tagForm.color === preset }"
              :style="{ backgroundColor: preset }"
              @click="tagForm.color = preset"
            ></button>
          </div>
        </div>
      </div>
      <template #footer>
        <button class="btn btn--secondary" @click="dialogVisible = false">取消</button>
        <button class="btn btn--primary" @click="handleSubmit" :disabled="loading">
          {{ loading ? '保存中...' : '确定' }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus, Edit, Delete, Collection } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const tags = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新建标签')
const loading = ref(false)
const isEdit = ref(false)

const colorPresets = [
  '#3b82f6', '#10b981', '#8b5cf6', '#f59e0b',
  '#ef4444', '#ec4899', '#06b6d4', '#84cc16',
  '#6366f1', '#14b8a6', '#f97316', '#64748b'
]

const tagForm = ref({
  id: null,
  name: '',
  color: '#409EFF'
})

async function fetchTags() {
  try {
    const res = await request.get('/admin/tags')
    tags.value = res.data || []
  } catch (error) {
    console.error('获取标签列表失败:', error)
    ElMessage.error('获取标签列表失败')
  }
}

function handleCreateTag() {
  dialogTitle.value = '新建标签'
  isEdit.value = false
  tagForm.value = { id: null, name: '', color: '#3b82f6' }
  dialogVisible.value = true
}

function handleEditTag(tag) {
  dialogTitle.value = '编辑标签'
  isEdit.value = true
  tagForm.value = { id: tag.id, name: tag.name, color: tag.color || '#3b82f6' }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!tagForm.value.name || !tagForm.value.name.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }

  loading.value = true
  try {
    if (isEdit.value) {
      await request.put(`/admin/tags/${tagForm.value.id}`, tagForm.value)
      ElMessage.success('标签更新成功')
    } else {
      await request.post('/admin/tags', tagForm.value)
      ElMessage.success('标签创建成功')
    }
    dialogVisible.value = false
    fetchTags()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error(error.message || '操作失败')
  } finally {
    loading.value = false
  }
}

async function handleDeleteTag(tag) {
  try {
    await ElMessageBox.confirm(
      `确定要删除标签「${tag.name}」吗？`,
      '删除标签',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
    await request.delete(`/admin/tags/${tag.id}`)
    ElMessage.success('标签删除成功')
    fetchTags()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除标签失败')
    }
  }
}

onMounted(() => {
  fetchTags()
})
</script>

<style scoped>
/* 页面结构 */
.tags-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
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

.btn--secondary {
  background: #ffffff;
  color: #374151;
  border: 1px solid #e5e7eb;
}

.btn--secondary:hover {
  background: #f9fafb;
  border-color: #d1d5db;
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
  padding: 5px 12px;
  font-size: 12px;
  border-radius: 6px;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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

/* 标签预览 */
.tag-preview {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  color: #ffffff;
}

/* 颜色单元格 */
.color-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.color-dot {
  width: 14px;
  height: 14px;
  border-radius: 4px;
  flex-shrink: 0;
}

/* 行操作按钮 */
.row-actions {
  display: flex;
  gap: 4px;
  justify-content: flex-end;
}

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
  margin-bottom: 16px;
}

/* 文本工具类 */
.text-secondary {
  color: #6b7280;
}

.text-muted {
  color: #9ca3af;
  font-size: 12px;
}

/* 弹窗 */
.modal-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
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

.color-picker-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.color-picker-value {
  font-size: 13px;
  color: #6b7280;
  font-family: monospace;
}

.color-presets {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
}

.color-preset {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  border: 2px solid transparent;
  cursor: pointer;
  transition: all 0.15s;
}

.color-preset:hover {
  transform: scale(1.15);
}

.color-preset--active {
  border-color: #111827;
  box-shadow: 0 0 0 2px #ffffff, 0 0 0 4px #111827;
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
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.mobile-card__tag {
  display: flex;
  align-items: center;
  gap: 8px;
}

.mobile-card__dot {
  width: 12px;
  height: 12px;
  border-radius: 4px;
  flex-shrink: 0;
}

.mobile-card__name {
  font-size: 14px;
  font-weight: 500;
  color: #111827;
}

.mobile-card__count {
  font-size: 12px;
  color: #9ca3af;
  background: #f3f4f6;
  padding: 2px 8px;
  border-radius: 10px;
}

.mobile-card__color {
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
  .page-header {
    flex-direction: column;
  }
}
</style>
