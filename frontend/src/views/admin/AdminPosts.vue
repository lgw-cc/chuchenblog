<template>
  <div class="posts-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">文章管理</h1>
        <p class="page-subtitle">共 {{ postStore.total }} 篇文章</p>
      </div>
      <div class="page-actions">
        <button class="btn btn--secondary" @click="showCategoryDialog = true">
          <el-icon><Collection /></el-icon>
          管理分类
        </button>
        <button class="btn btn--primary" @click="handleCreatePost">
          <el-icon><Plus /></el-icon>
          新建文章
        </button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-bar__left">
        <div class="search-input">
          <el-icon class="search-input__icon"><Search /></el-icon>
          <input
            v-model="searchQuery"
            type="text"
            class="search-input__field"
            placeholder="搜索文章标题..."
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="filter-chips">
          <button
            :class="['filter-chip', statusFilter === '' && 'filter-chip--active']"
            @click="statusFilter = ''; handleSearch()"
          >
            全部
          </button>
          <button
            :class="['filter-chip', statusFilter === '1' && 'filter-chip--active']"
            @click="statusFilter = '1'; handleSearch()"
          >
            已发布
          </button>
          <button
            :class="['filter-chip', statusFilter === '0' && 'filter-chip--active']"
            @click="statusFilter = '0'; handleSearch()"
          >
            草稿
          </button>
        </div>
      </div>
    </div>

    <!-- 桌面端表格 -->
    <div class="data-card desktop-only">
      <table class="data-table">
        <thead>
          <tr>
            <th class="data-table__th">标题</th>
            <th class="data-table__th">分类</th>
            <th class="data-table__th">作者</th>
            <th class="data-table__th">状态</th>
            <th class="data-table__th data-table__th--right">阅读量</th>
            <th class="data-table__th">创建时间</th>
            <th class="data-table__th data-table__th--right">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="post in postStore.posts" :key="post.id" class="data-table__row">
            <td class="data-table__td">
              <span class="data-table__title">{{ post.title }}</span>
            </td>
            <td class="data-table__td">
              <span v-if="getCategoryName(post.categoryId)" class="tag tag--default">
                {{ getCategoryName(post.categoryId) }}
              </span>
              <span v-else class="text-muted">未分类</span>
            </td>
            <td class="data-table__td">
              <span class="text-secondary">{{ post.authorName || '未知' }}</span>
            </td>
            <td class="data-table__td">
              <span :class="['tag', post.status === 1 ? 'tag--success' : 'tag--default']">
                {{ post.status === 1 ? '已发布' : '草稿' }}
              </span>
            </td>
            <td class="data-table__td data-table__td--right">
              <span class="text-secondary">{{ post.viewCount || 0 }}</span>
            </td>
            <td class="data-table__td">
              <span class="text-secondary">{{ formatDate(post.createTime) }}</span>
            </td>
            <td class="data-table__td data-table__td--right">
              <div class="row-actions">
                <button class="row-action row-action--primary" @click="handleEditPost(post)" title="编辑">
                  <el-icon :size="15"><Edit /></el-icon>
                </button>
                <button class="row-action row-action--default" @click="handleManageComments(post)" title="评论">
                  <el-icon :size="15"><Message /></el-icon>
                </button>
                <button class="row-action row-action--danger" @click="handleDeletePost(post)" title="删除">
                  <el-icon :size="15"><Delete /></el-icon>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 空状态 -->
      <div v-if="postStore.posts && postStore.posts.length === 0" class="empty-state">
        <el-icon :size="40" class="empty-state__icon"><Document /></el-icon>
        <p class="empty-state__text">暂无文章</p>
        <button class="btn btn--primary btn--sm" @click="handleCreatePost">写第一篇</button>
      </div>
    </div>

    <!-- 移动端卡片 -->
    <div class="mobile-list mobile-only">
      <div
        v-for="post in postStore.posts"
        :key="post.id"
        class="mobile-card"
      >
        <div class="mobile-card__header">
          <h3 class="mobile-card__title">{{ post.title }}</h3>
          <span :class="['tag tag--sm', post.status === 1 ? 'tag--success' : 'tag--default']">
            {{ post.status === 1 ? '已发布' : '草稿' }}
          </span>
        </div>
        <div class="mobile-card__meta">
          <span v-if="getCategoryName(post.categoryId)" class="tag tag--sm tag--default">
            {{ getCategoryName(post.categoryId) }}
          </span>
          <span class="text-muted">{{ formatDate(post.createTime) }}</span>
          <span class="text-muted ml-auto">阅读 {{ post.viewCount || 0 }}</span>
        </div>
        <div class="mobile-card__actions">
          <button class="btn btn--sm btn--primary" @click="handleEditPost(post)">编辑</button>
          <button class="btn btn--sm btn--secondary" @click="handleManageComments(post)">评论</button>
          <button class="btn btn--sm btn--danger" @click="handleDeletePost(post)">删除</button>
        </div>
      </div>

      <div v-if="postStore.posts && postStore.posts.length === 0" class="empty-state">
        <el-icon :size="40" class="empty-state__icon"><Document /></el-icon>
        <p class="empty-state__text">暂无文章</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar" v-if="postStore.total > 0">
      <span class="pagination-info">共 {{ postStore.total }} 条</span>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="sizes, prev, pager, next"
        :total="postStore.total"
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 分类管理弹窗 -->
    <el-dialog v-model="showCategoryDialog" title="管理分类" width="560px" class="category-dialog">
      <div class="category-dialog__header">
        <button class="btn btn--primary btn--sm" @click="showCategoryForm = true">
          <el-icon><Plus /></el-icon>
          新增分类
        </button>
      </div>

      <div v-if="showCategoryForm" class="category-form">
        <el-form :model="categoryForm" label-position="top">
          <el-form-item label="分类名称">
            <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
          </el-form-item>
          <el-form-item label="分类描述">
            <el-input v-model="categoryForm.description" type="textarea" placeholder="请输入分类描述" :rows="2" />
          </el-form-item>
          <div class="category-form__actions">
            <button class="btn btn--primary btn--sm" @click="handleSaveCategory" :disabled="categoryLoading">
              {{ categoryLoading ? '保存中...' : '保存' }}
            </button>
            <button class="btn btn--secondary btn--sm" @click="cancelCategoryForm">取消</button>
          </div>
        </el-form>
      </div>

      <el-table :data="categories" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="articleCount" label="文章数" width="80" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEditCategory(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeleteCategory(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus, Search, Edit, Delete, Collection, Message, Document } from '@element-plus/icons-vue'
import { usePostStore } from '@/stores/post'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const postStore = usePostStore()
const router = useRouter()

const categories = ref([])
const showCategoryDialog = ref(false)
const showCategoryForm = ref(false)
const categoryLoading = ref(false)
const categoryForm = ref({
  id: null,
  name: '',
  description: ''
})

async function fetchCategories() {
  try {
    const res = await request.get('/categories')
    categories.value = res.data || []
  } catch (err) {
    console.error('获取分类失败:', err)
  }
}

function getCategoryName(categoryId) {
  if (!categoryId) return null
  const cat = categories.value.find(c => c.id === categoryId)
  return cat ? cat.name : null
}

async function fetchPosts() {
  try {
    const status = statusFilter.value !== '' ? parseInt(statusFilter.value) : null
    await postStore.fetchPosts(currentPage.value, pageSize.value, status)
  } catch (error) {
    ElMessage.error('获取文章列表失败')
    console.error('获取文章列表失败:', error)
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchPosts()
}

function handleSizeChange(size) {
  pageSize.value = size
  fetchPosts()
}

function handleCurrentChange(current) {
  currentPage.value = current
  fetchPosts()
}

function handleCreatePost() {
  router.push('/editor')
}

function handleEditPost(post) {
  router.push(`/editor?id=${post.id}`)
}

function handleManageComments(post) {
  router.push(`/admin/comments/article/${post.id}`)
}

async function handleDeletePost(post) {
  try {
    await ElMessageBox.confirm(
      `确定要删除文章「${post.title}」吗？`,
      '删除文章',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await postStore.deletePost(post.id)
    ElMessage.success('文章删除成功')
    fetchPosts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('文章删除失败')
      console.error('文章删除失败:', error)
    }
  }
}

function cancelCategoryForm() {
  showCategoryForm.value = false
  categoryForm.value = { id: null, name: '', description: '' }
}

async function handleSaveCategory() {
  if (!categoryForm.value.name) {
    ElMessage.warning('请输入分类名称')
    return
  }

  categoryLoading.value = true
  try {
    if (categoryForm.value.id) {
      await request.put(`/admin/categories/${categoryForm.value.id}`, categoryForm.value)
      ElMessage.success('分类更新成功')
    } else {
      await request.post('/admin/categories', categoryForm.value)
      ElMessage.success('分类创建成功')
    }
    cancelCategoryForm()
    fetchCategories()
  } catch (err) {
    ElMessage.error('操作失败')
    console.error(err)
  } finally {
    categoryLoading.value = false
  }
}

function handleEditCategory(row) {
  categoryForm.value = {
    id: row.id,
    name: row.name,
    description: row.description || ''
  }
  showCategoryForm.value = true
}

async function handleDeleteCategory(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除分类「${row.name}」吗？`,
      '删除分类',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await request.delete(`/admin/categories/${row.id}`)
    ElMessage.success('分类删除成功')
    fetchCategories()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

onMounted(() => {
  fetchPosts()
  fetchCategories()
})
</script>

<style scoped>
/* 页面头部 */
.posts-page {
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

.page-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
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

/* 筛选栏 */
.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-bar__left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.search-input {
  position: relative;
  width: 260px;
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

.filter-chips {
  display: flex;
  gap: 4px;
}

.filter-chip {
  padding: 6px 14px;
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
  max-width: 360px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 标签 */
.tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.tag--success {
  background: #ecfdf5;
  color: #059669;
}

.tag--default {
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
  width: 30px;
  height: 30px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  display: flex;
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

.row-action--default {
  background: #f3f4f6;
  color: #6b7280;
}

.row-action--default:hover {
  background: #e5e7eb;
  color: #374151;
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
  padding: 48px 24px;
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

/* 分类弹窗 */
.category-dialog__header {
  margin-bottom: 16px;
}

.category-form {
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  margin-bottom: 16px;
}

.category-form__actions {
  display: flex;
  gap: 8px;
  margin-top: 4px;
}

/* 文本工具类 */
.text-secondary {
  color: #6b7280;
}

.text-muted {
  color: #9ca3af;
}

.ml-auto {
  margin-left: auto;
}

/* 移动端卡片 */
.mobile-list {
  flex-direction: column;
  gap: 8px;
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
  flex: 1;
  min-width: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.mobile-card__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  margin-bottom: 10px;
  flex-wrap: wrap;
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

  .page-actions {
    width: 100%;
  }

  .page-actions .btn {
    flex: 1;
    justify-content: center;
  }

  .search-input {
    width: 100%;
  }

  .filter-bar__left {
    width: 100%;
    flex-direction: column;
    align-items: stretch;
  }

  .filter-chips {
    width: 100%;
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .page-actions {
    flex-direction: column;
  }

  .page-actions .btn {
    width: 100%;
  }

  .mobile-card__actions .btn {
    flex: 1;
    justify-content: center;
  }
}
</style>
