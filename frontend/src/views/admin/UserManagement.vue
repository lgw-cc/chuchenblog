<template>
  <div class="users-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">用户管理</h1>
        <p class="page-subtitle">管理系统用户账号</p>
      </div>
      <button class="btn btn--primary" @click="handleAddUser">
        <el-icon><Plus /></el-icon>
        新增用户
      </button>
    </div>

    <!-- 搜索栏 -->
    <div class="filter-bar">
      <div class="search-input">
        <el-icon class="search-input__icon"><Search /></el-icon>
        <input
          v-model="searchKeyword"
          type="text"
          class="search-input__field"
          placeholder="搜索用户名..."
          @keyup.enter="handleSearch"
        />
      </div>
    </div>

    <!-- 数据列表 -->
    <div class="data-card">
      <!-- 桌面端表格 -->
      <div v-if="users.length > 0" class="desktop-only">
        <table class="data-table">
          <thead>
            <tr>
              <th class="data-table__th">用户名</th>
              <th class="data-table__th">邮箱</th>
              <th class="data-table__th">角色</th>
              <th class="data-table__th">状态</th>
              <th class="data-table__th">创建时间</th>
              <th class="data-table__th data-table__th--right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id" class="data-table__row">
              <td class="data-table__td">
                <div class="user-cell">
                  <div class="user-cell__avatar">
                    {{ user.username.charAt(0).toUpperCase() }}
                  </div>
                  <span class="user-cell__name">{{ user.username }}</span>
                </div>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ user.email || '-' }}</span>
              </td>
              <td class="data-table__td">
                <span :class="['tag', getRoleClass(user.role)]">
                  {{ getRoleText(user.role) }}
                </span>
              </td>
              <td class="data-table__td">
                <label class="toggle" :class="{ 'toggle--disabled': user.username === 'admin' }">
                  <input
                    type="checkbox"
                    :checked="user.status === 1"
                    :disabled="user.username === 'admin'"
                    @change="handleStatusChange(user)"
                  />
                  <span class="toggle__track"></span>
                </label>
              </td>
              <td class="data-table__td">
                <span class="text-secondary">{{ formatDate(user.createTime) }}</span>
              </td>
              <td class="data-table__td data-table__td--right">
                <div class="row-actions">
                  <button class="row-action row-action--primary" @click="handleEditUser(user)" title="编辑">
                    <el-icon :size="15"><Edit /></el-icon>
                  </button>
                  <button class="row-action row-action--warning" @click="handleResetPassword(user)" title="重置密码">
                    <el-icon :size="15"><Key /></el-icon>
                  </button>
                  <button
                    class="row-action row-action--danger"
                    @click="handleDeleteUser(user)"
                    title="删除"
                    :disabled="user.username === 'admin'"
                  >
                    <el-icon :size="15"><Delete /></el-icon>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 移动端卡片 -->
      <div v-if="users.length > 0" class="mobile-list mobile-only">
        <div
          v-for="user in users"
          :key="user.id"
          class="mobile-card"
        >
          <div class="mobile-card__header">
            <div class="user-cell">
              <div class="user-cell__avatar">
                {{ user.username.charAt(0).toUpperCase() }}
              </div>
              <div class="user-cell__info">
                <span class="user-cell__name">{{ user.username }}</span>
                <span class="user-cell__email">{{ user.email || '-' }}</span>
              </div>
            </div>
            <span :class="['tag tag--sm', getRoleClass(user.role)]">
              {{ getRoleText(user.role) }}
            </span>
          </div>
          <div class="mobile-card__meta">
            <span class="text-muted">{{ formatDate(user.createTime) }}</span>
            <label class="toggle toggle--sm" :class="{ 'toggle--disabled': user.username === 'admin' }">
              <input
                type="checkbox"
                :checked="user.status === 1"
                :disabled="user.username === 'admin'"
                @change="handleStatusChange(user)"
              />
              <span class="toggle__track"></span>
            </label>
          </div>
          <div class="mobile-card__actions">
            <button class="btn btn--primary btn--sm" @click="handleEditUser(user)">编辑</button>
            <button class="btn btn--warning btn--sm" @click="handleResetPassword(user)">重置密码</button>
            <button
              class="btn btn--danger btn--sm"
              @click="handleDeleteUser(user)"
              :disabled="user.username === 'admin'"
            >删除</button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="users.length === 0" class="empty-state">
        <el-icon :size="40" class="empty-state__icon"><User /></el-icon>
        <p class="empty-state__text">暂无用户</p>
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

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="460px">
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <div class="form-group">
          <label class="form-label">用户名</label>
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </div>
        <div class="form-group" v-if="!form.id">
          <label class="form-label">密码</label>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </div>
        <div class="form-group">
          <label class="form-label">邮箱</label>
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </div>
        <div class="form-row">
          <div class="form-group form-group--half">
            <label class="form-label">角色</label>
            <el-select v-model="form.role" placeholder="请选择角色" class="w-full">
              <el-option label="管理员" value="admin" />
              <el-option label="编辑" value="editor" />
              <el-option label="普通用户" value="user" />
            </el-select>
          </div>
          <div class="form-group form-group--half">
            <label class="form-label">状态</label>
            <el-select v-model="form.status" placeholder="请选择状态" class="w-full">
              <el-option label="正常" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </div>
        </div>
      </el-form>
      <template #footer>
        <button class="btn btn--secondary" @click="dialogVisible = false">取消</button>
        <button class="btn btn--primary" @click="handleSubmit">
          {{ form.id ? '保存修改' : '创建用户' }}
        </button>
      </template>
    </el-dialog>

    <!-- 重置密码确认弹窗 -->
    <el-dialog v-model="resetPasswordDialogVisible" title="重置密码" width="400px">
      <div class="modal-body">
        <p class="reset-info">
          确定要将用户
          <span class="reset-info__name">{{ resetPasswordUser?.username }}</span>
          的密码重置为
          <span class="reset-info__password">123456</span>
          吗？
        </p>
      </div>
      <template #footer>
        <button class="btn btn--secondary" @click="resetPasswordDialogVisible = false">取消</button>
        <button class="btn btn--primary" @click="confirmResetPassword">确定重置</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Plus, Search, Edit, Key, Delete, User } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'

const users = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')

const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const form = reactive({
  id: null,
  username: '',
  password: '',
  email: '',
  role: 'user',
  status: 1
})
const rules = reactive({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
})
const formRef = ref(null)

const resetPasswordDialogVisible = ref(false)
const resetPasswordUser = ref(null)

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

const getRoleClass = (role) => {
  switch (role) {
    case 'admin': return 'tag--red'
    case 'editor': return 'tag--amber'
    case 'user': return 'tag--green'
    default: return 'tag--gray'
  }
}

const getRoleText = (role) => {
  switch (role) {
    case 'admin': return '管理员'
    case 'editor': return '编辑'
    case 'user': return '普通用户'
    default: return role
  }
}

const getUsers = async () => {
  try {
    const response = await request.get('/users', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    users.value = response.data.records
    total.value = response.data.total
  } catch (error) {
    ElMessage.error('获取用户列表失败')
    console.error('获取用户列表失败:', error)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  getUsers()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  getUsers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  getUsers()
}

const handleStatusChange = async (row) => {
  const originalStatus = row.status
  row.status = row.status === 1 ? 0 : 1

  const loading = ElLoading.service({
    text: '更新状态中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  try {
    await request.put(`/users/${row.id}/status`, null, {
      params: { status: row.status }
    })
    loading.close()
    ElMessage.success('状态更新成功')
  } catch (error) {
    loading.close()
    ElMessage.error('状态更新失败')
    row.status = originalStatus
  }
}

const handleAddUser = () => {
  dialogTitle.value = '新增用户'
  Object.assign(form, {
    id: null, username: '', password: '', email: '', role: 'user', status: 1
  })
  dialogVisible.value = true
}

const handleEditUser = (row) => {
  dialogTitle.value = '编辑用户'
  Object.assign(form, {
    id: row.id, username: row.username, email: row.email, role: row.role, status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    if (form.id) {
      await request.put(`/users/${form.id}`, form)
      ElMessage.success('用户编辑成功')
    } else {
      await request.post('/users', form)
      ElMessage.success('用户新增成功')
    }
    dialogVisible.value = false
    getUsers()
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error(error.message)
    } else {
      ElMessage.error('操作失败')
    }
  }
}

const handleResetPassword = (row) => {
  resetPasswordUser.value = row
  resetPasswordDialogVisible.value = true
}

const confirmResetPassword = async () => {
  if (!resetPasswordUser.value) return
  try {
    await request.post(`/users/${resetPasswordUser.value.id}/reset-password`)
    ElMessage.success('密码重置成功')
    resetPasswordDialogVisible.value = false
  } catch (error) {
    ElMessage.error('密码重置失败')
  }
}

const handleDeleteUser = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户「${row.username}」吗？`,
      '删除用户',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
    await request.delete(`/users/${row.id}`)
    ElMessage.success('用户删除成功')
    getUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('用户删除失败')
    }
  }
}

onMounted(() => {
  getUsers()
})
</script>

<style scoped>
/* 页面结构 */
.users-page {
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

/* 筛选栏 */
.filter-bar {
  display: flex;
  gap: 12px;
}

.search-input {
  position: relative;
  width: 280px;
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

.btn--warning {
  background: #fffbeb;
  color: #d97706;
  border: 1px solid #fde68a;
}

.btn--warning:hover {
  background: #fef3c7;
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

/* 用户信息 */
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-cell__avatar {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: #f3f4f6;
  color: #374151;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.user-cell__name {
  font-size: 13px;
  font-weight: 500;
  color: #111827;
}

.user-cell__email {
  font-size: 12px;
  color: #9ca3af;
  display: block;
}

.user-cell__info {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

/* 开关 */
.toggle {
  position: relative;
  display: inline-flex;
  cursor: pointer;
}

.toggle input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
}

.toggle__track {
  width: 36px;
  height: 20px;
  background: #e5e7eb;
  border-radius: 10px;
  transition: background 0.2s;
  position: relative;
}

.toggle__track::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 2px;
  width: 16px;
  height: 16px;
  background: #ffffff;
  border-radius: 50%;
  transition: transform 0.2s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.toggle input:checked + .toggle__track {
  background: #10b981;
}

.toggle input:checked + .toggle__track::after {
  transform: translateX(16px);
}

.toggle--disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.toggle--sm .toggle__track {
  width: 32px;
  height: 18px;
}

.toggle--sm .toggle__track::after {
  width: 14px;
  height: 14px;
}

.toggle--sm input:checked + .toggle__track::after {
  transform: translateX(14px);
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

.tag--red {
  background: #fef2f2;
  color: #dc2626;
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

.row-action--warning {
  background: #fffbeb;
  color: #d97706;
}

.row-action--warning:hover {
  background: #fef3c7;
}

.row-action--danger {
  background: #fef2f2;
  color: #dc2626;
}

.row-action--danger:hover {
  background: #fee2e2;
}

.row-action:disabled {
  opacity: 0.4;
  cursor: not-allowed;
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

.w-full {
  width: 100%;
}

/* 弹窗 */
.modal-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  margin-bottom: 16px;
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

.form-row {
  display: flex;
  gap: 16px;
}

.form-group--half {
  flex: 1;
}

.reset-info {
  font-size: 14px;
  color: #374151;
  line-height: 1.6;
}

.reset-info__name {
  font-weight: 600;
  color: #111827;
}

.reset-info__password {
  font-weight: 600;
  color: #dc2626;
  font-family: monospace;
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

.mobile-card__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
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

  .search-input {
    width: 100%;
  }

  .mobile-card__actions {
    flex-wrap: wrap;
  }
}
</style>
