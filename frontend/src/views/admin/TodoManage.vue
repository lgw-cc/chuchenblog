<template>
  <div class="todo-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">待办管理</h1>
        <p class="page-subtitle">管理你的待办事项</p>
      </div>
      <div class="page-actions">
        <button class="btn btn--primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>
          添加待办
        </button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card stat-card--blue">
        <div class="stat-card__icon">
          <el-icon :size="20"><Calendar /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">本月待办</span>
          <span class="stat-card__value">{{ todos.length }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--emerald">
        <div class="stat-card__icon">
          <el-icon :size="20"><CircleCheck /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">已完成</span>
          <span class="stat-card__value">{{ completedCount }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--amber">
        <div class="stat-card__icon">
          <el-icon :size="20"><Clock /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">待完成</span>
          <span class="stat-card__value">{{ pendingCount }}</span>
        </div>
      </div>
      <div class="stat-card stat-card--red">
        <div class="stat-card__icon">
          <el-icon :size="20"><Warning /></el-icon>
        </div>
        <div class="stat-card__content">
          <span class="stat-card__label">高优先级</span>
          <span class="stat-card__value">{{ highPriorityCount }}</span>
        </div>
      </div>
    </div>

    <!-- 日历和面板容器 -->
    <div class="todo-container">
      <!-- 日历部分 -->
      <div class="calendar-section">
        <div class="calendar-card">
          <!-- 日历头部 -->
          <div class="calendar-header">
            <button class="calendar-nav" @click="prevMonth">
              <el-icon><ArrowLeft /></el-icon>
            </button>
            <div class="calendar-title">
              <span class="year">{{ currentYear }}年</span>
              <span class="month">{{ currentMonth + 1 }}月</span>
            </div>
            <button class="calendar-nav" @click="nextMonth">
              <el-icon><ArrowRight /></el-icon>
            </button>
            <button class="btn btn--secondary btn--sm" @click="goToToday">今天</button>
          </div>

          <!-- 星期标题 -->
          <div class="weekdays">
            <div v-for="day in weekdays" :key="day" class="weekday-cell">{{ day }}</div>
          </div>

          <!-- 日期网格 -->
          <div class="days-grid">
            <div
              v-for="(day, index) in calendarDays"
              :key="index"
              class="day-cell"
              :class="getDayCellClass(day)"
              @click="selectDate(day)"
            >
              <div class="day-header">
                <span class="day-number">{{ day.date }}</span>
                <span v-if="day.todos.length > 0" class="todo-count">{{ day.todos.length }}</span>
              </div>
              <div class="day-todos">
                <div
                  v-for="todo in day.todos.slice(0, 2)"
                  :key="todo.id"
                  class="todo-dot"
                  :class="{ completed: todo.completed }"
                ></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 待办详情面板 -->
      <div class="panel-section">
        <div class="panel-card">
          <div class="panel-header">
            <h3>{{ formatSelectedDate }} 的待办</h3>
            <button class="btn btn--primary btn--sm" @click="showAddDialogForDate">
              <el-icon><Plus /></el-icon>
              添加
            </button>
          </div>

          <!-- 筛选标签 -->
          <div class="filter-chips">
            <button
              :class="['filter-chip', statusFilter === 'all' && 'filter-chip--active']"
              @click="statusFilter = 'all'"
            >
              全部
              <span class="filter-chip__count">{{ selectedDayTodos.length }}</span>
            </button>
            <button
              :class="['filter-chip', statusFilter === 'pending' && 'filter-chip--active filter-chip--amber']"
              @click="statusFilter = 'pending'"
            >
              待完成
              <span class="filter-chip__count">{{ selectedDayTodos.filter(t => !t.completed).length }}</span>
            </button>
            <button
              :class="['filter-chip', statusFilter === 'completed' && 'filter-chip--active filter-chip--emerald']"
              @click="statusFilter = 'completed'"
            >
              已完成
              <span class="filter-chip__count">{{ selectedDayTodos.filter(t => t.completed).length }}</span>
            </button>
          </div>

          <div class="panel-content">
            <div v-if="filteredTodos.length === 0" class="empty-state">
              <el-icon :size="40" class="empty-state__icon"><Calendar /></el-icon>
              <p class="empty-state__text">暂无待办事项</p>
            </div>
            <div v-else class="panel-todos">
              <div
                v-for="todo in filteredTodos"
                :key="todo.id"
                class="panel-todo-item"
                :class="{ completed: todo.completed }"
              >
                <div class="todo-left">
                  <label class="todo-checkbox">
                    <input type="checkbox" v-model="todo.completed" @change="handleToggleComplete(todo)">
                    <span class="checkmark"></span>
                  </label>
                  <div class="todo-info">
                    <span class="todo-content">{{ todo.text }}</span>
                    <div class="todo-meta">
                      <span :class="['tag tag--sm', getPriorityClass(todo.priority)]">
                        {{ getPriorityText(todo.priority) }}
                      </span>
                    </div>
                  </div>
                </div>
                <div class="row-actions">
                  <button class="row-action row-action--primary" @click="showEditDialog(todo)" title="编辑">
                    <el-icon :size="14"><Edit /></el-icon>
                  </button>
                  <button class="row-action row-action--danger" @click="handleDelete(todo)" title="删除">
                    <el-icon :size="14"><Delete /></el-icon>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑待办' : '添加待办'"
      width="500px"
      class="custom-dialog"
    >
      <el-form :model="formData" label-width="100px" class="custom-form">
        <el-form-item label="待办内容" required>
          <el-input v-model="formData.content" type="textarea" :rows="3" placeholder="请输入待办内容" />
        </el-form-item>
        <el-form-item label="日期" required>
          <el-date-picker
            v-model="formData.todoDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="formData.priority" placeholder="请选择优先级">
            <el-option label="高" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="低" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.completed" :active-value="1" :inactive-value="0" active-text="已完成" inactive-text="未完成" />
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
import { ref, computed, onMounted, watch } from 'vue'
import { Plus, ArrowLeft, ArrowRight, Edit, Delete, Calendar, CircleCheck, Clock, Warning } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTodosByMonth, addTodo, updateTodo, deleteTodo, toggleTodoComplete } from '@/api/todo'

const today = new Date()
const currentYear = ref(today.getFullYear())
const currentMonth = ref(today.getMonth())
const selectedDate = ref(today)
const todos = ref([])
const statusFilter = ref('all')

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editingId = ref(null)

const weekdays = ['日', '一', '二', '三', '四', '五', '六']

const formData = ref({
  content: '',
  todoDate: '',
  priority: 2,
  sortOrder: 0,
  completed: 0
})

// 计算统计
const completedCount = computed(() => todos.value.filter(t => t.completed).length)
const pendingCount = computed(() => todos.value.filter(t => !t.completed).length)
const highPriorityCount = computed(() => todos.value.filter(t => t.priority === 1 && !t.completed).length)

// 格式化日期
const formatDate = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 格式化选中的日期显示
const formatSelectedDate = computed(() => {
  if (!selectedDate.value) return ''
  const date = selectedDate.value
  return `${date.getMonth() + 1}月${date.getDate()}日`
})

// 计算日历天数
const calendarDays = computed(() => {
  const year = currentYear.value
  const month = currentMonth.value

  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const startWeekday = firstDay.getDay()
  const daysInMonth = lastDay.getDate()

  const days = []

  // 上个月的天数
  const prevMonthLastDay = new Date(year, month, 0).getDate()
  for (let i = startWeekday - 1; i >= 0; i--) {
    const date = prevMonthLastDay - i
    const fullDate = new Date(year, month - 1, date)
    days.push({
      date,
      isCurrentMonth: false,
      isToday: false,
      fullDate,
      todos: getTodosForDate(fullDate)
    })
  }

  // 本月的天数
  const todayStr = formatDate(today)
  for (let i = 1; i <= daysInMonth; i++) {
    const fullDate = new Date(year, month, i)
    days.push({
      date: i,
      isCurrentMonth: true,
      isToday: formatDate(fullDate) === todayStr,
      fullDate,
      todos: getTodosForDate(fullDate)
    })
  }

  // 下个月的天数
  const remaining = 42 - days.length
  for (let i = 1; i <= remaining; i++) {
    const fullDate = new Date(year, month + 1, i)
    days.push({
      date: i,
      isCurrentMonth: false,
      isToday: false,
      fullDate,
      todos: getTodosForDate(fullDate)
    })
  }

  return days
})

// 获取某日期的待办事项
const getTodosForDate = (date) => {
  const dateStr = formatDate(date)
  return todos.value.filter(todo => todo.date === dateStr)
}

// 选中日期的待办事项
const selectedDayTodos = computed(() => {
  if (!selectedDate.value) return []
  return getTodosForDate(selectedDate.value)
})

// 筛选后的待办
const filteredTodos = computed(() => {
  if (statusFilter.value === 'all') return selectedDayTodos.value
  if (statusFilter.value === 'completed') return selectedDayTodos.value.filter(t => t.completed)
  return selectedDayTodos.value.filter(t => !t.completed)
})

// 获取日期单元格样式类
const getDayCellClass = (day) => {
  const classes = {
    'other-month': !day.isCurrentMonth,
    'is-today': day.isToday,
    'is-selected': formatDate(day.fullDate) === formatDate(selectedDate.value)
  }

  const todoCount = day.todos.length
  if (todoCount > 0) {
    if (todoCount > 5) {
      classes['tasks-many'] = true
    } else {
      classes[`tasks-${todoCount}`] = true
    }
  }

  return classes
}

// 获取优先级样式
const getPriorityClass = (priority) => {
  const classes = { 1: 'tag--red', 2: 'tag--amber', 3: 'tag--green' }
  return classes[priority] || 'tag--gray'
}

// 获取优先级文本
const getPriorityText = (priority) => {
  const texts = { 1: '高', 2: '中', 3: '低' }
  return texts[priority] || '中'
}

// 加载待办事项
const loadTodos = async () => {
  try {
    const year = currentYear.value
    const month = currentMonth.value + 1
    const res = await getTodosByMonth(year, month)
    if (res.data) {
      todos.value = res.data.map(item => ({
        id: item.id,
        text: item.content,
        date: item.todoDate,
        completed: item.completed === 1,
        priority: item.priority,
        sortOrder: item.sortOrder
      }))
    }
  } catch (error) {
    console.error('加载待办事项失败:', error)
    todos.value = []
  }
}

// 上一个月
const prevMonth = () => {
  if (currentMonth.value === 0) {
    currentMonth.value = 11
    currentYear.value--
  } else {
    currentMonth.value--
  }
}

// 下一个月
const nextMonth = () => {
  if (currentMonth.value === 11) {
    currentMonth.value = 0
    currentYear.value++
  } else {
    currentMonth.value++
  }
}

// 回到今天
const goToToday = () => {
  currentYear.value = today.getFullYear()
  currentMonth.value = today.getMonth()
  selectedDate.value = today
}

// 选择日期
const selectDate = (day) => {
  selectedDate.value = day.fullDate
}

// 显示添加对话框
const showAddDialog = () => {
  isEdit.value = false
  editingId.value = null
  formData.value = {
    content: '',
    todoDate: formatDate(selectedDate.value || today),
    priority: 2,
    sortOrder: 0,
    completed: 0
  }
  dialogVisible.value = true
}

// 为选中日期添加待办
const showAddDialogForDate = () => {
  showAddDialog()
}

// 显示编辑对话框
const showEditDialog = (todo) => {
  isEdit.value = true
  editingId.value = todo.id
  formData.value = {
    content: todo.text,
    todoDate: todo.date,
    priority: todo.priority,
    sortOrder: todo.sortOrder || 0,
    completed: todo.completed ? 1 : 0
  }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!formData.value.content) {
    ElMessage.warning('请输入待办内容')
    return
  }
  if (!formData.value.todoDate) {
    ElMessage.warning('请选择日期')
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateTodo(editingId.value, formData.value)
      ElMessage.success('更新成功')
    } else {
      await addTodo(formData.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadTodos()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

// 切换完成状态
const handleToggleComplete = async (todo) => {
  try {
    await toggleTodoComplete(todo.id)
  } catch (error) {
    console.error('操作失败:', error)
    todo.completed = !todo.completed
  }
}

// 删除待办
const handleDelete = async (todo) => {
  try {
    await ElMessageBox.confirm(`确定要删除待办 "${todo.text}" 吗？`, '确认删除', {
      type: 'warning'
    })
    await deleteTodo(todo.id)
    ElMessage.success('删除成功')
    loadTodos()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 监听月份变化
watch([currentYear, currentMonth], () => {
  loadTodos()
})

onMounted(() => {
  loadTodos()
})
</script>

<style scoped>
.todo-page {
  padding: 24px;
  max-width: 1400px;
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
  grid-template-columns: repeat(4, 1fr);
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

.stat-card--blue .stat-card__icon {
  background: #eff6ff;
  color: #3b82f6;
}

.stat-card--emerald .stat-card__icon {
  background: #ecfdf5;
  color: #10b981;
}

.stat-card--amber .stat-card__icon {
  background: #fffbeb;
  color: #f59e0b;
}

.stat-card--red .stat-card__icon {
  background: #fef2f2;
  color: #ef4444;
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

/* 日历和面板容器 */
.todo-container {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
}

/* 日历部分 */
.calendar-section {
  min-width: 0;
}

.calendar-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  padding: 20px;
}

/* 日历头部 */
.calendar-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.calendar-nav {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  background: #ffffff;
  color: #374151;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
}

.calendar-nav:hover {
  background: #f9fafb;
  border-color: #d1d5db;
}

.calendar-title {
  display: flex;
  gap: 6px;
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

/* 星期标题 */
.weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  margin-bottom: 8px;
}

.weekday-cell {
  text-align: center;
  font-size: 12px;
  font-weight: 500;
  color: #9ca3af;
  padding: 8px 0;
}

/* 日期网格 */
.days-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.day-cell {
  aspect-ratio: 1;
  padding: 6px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s;
  background: #f9fafb;
  display: flex;
  flex-direction: column;
}

.day-cell:hover {
  background: #f3f4f6;
}

.day-cell.other-month {
  opacity: 0.4;
  background: transparent;
}

.day-cell.is-today {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.day-cell.is-today .day-number {
  color: #fff;
  font-weight: 600;
}

.day-cell.is-today .todo-count {
  background: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.day-cell.is-selected {
  outline: 2px solid #667eea;
  outline-offset: -2px;
}

.day-cell.tasks-many {
  background: rgba(239, 68, 68, 0.1);
}

.day-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.day-number {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.todo-count {
  font-size: 10px;
  background: #667eea;
  color: #fff;
  padding: 1px 5px;
  border-radius: 8px;
  font-weight: 500;
}

.day-todos {
  display: flex;
  gap: 3px;
  flex-wrap: wrap;
}

.todo-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #667eea;
}

.todo-dot.completed {
  background: #10b981;
}

/* 面板部分 */
.panel-section {
  min-width: 0;
}

.panel-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.panel-header h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}

/* 筛选标签 */
.filter-chips {
  display: flex;
  gap: 6px;
  padding: 12px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.filter-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 12px;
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
}

.filter-chip--active.filter-chip--emerald {
  background: #10b981;
  border-color: #10b981;
}

.filter-chip__count {
  font-size: 10px;
  background: rgba(255, 255, 255, 0.2);
  padding: 1px 5px;
  border-radius: 8px;
}

.filter-chip:not(.filter-chip--active) .filter-chip__count {
  background: #f3f4f6;
  color: #9ca3af;
}

/* 面板内容 */
.panel-content {
  padding: 16px 20px;
  max-height: 500px;
  overflow-y: auto;
}

.panel-todos {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.panel-todo-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  transition: all 0.15s;
}

.panel-todo-item:hover {
  background: #f3f4f6;
}

.panel-todo-item.completed {
  opacity: 0.6;
}

.todo-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

/* 自定义复选框 */
.todo-checkbox {
  position: relative;
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.todo-checkbox input {
  position: absolute;
  opacity: 0;
  width: 100%;
  height: 100%;
  cursor: pointer;
}

.checkmark {
  position: absolute;
  top: 0;
  left: 0;
  width: 18px;
  height: 18px;
  border: 2px solid #d1d5db;
  border-radius: 4px;
  transition: all 0.15s;
}

.todo-checkbox input:checked ~ .checkmark {
  background: #10b981;
  border-color: #10b981;
}

.todo-checkbox input:checked ~ .checkmark::after {
  content: '';
  position: absolute;
  left: 5px;
  top: 2px;
  width: 4px;
  height: 8px;
  border: solid #fff;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.todo-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  min-width: 0;
}

.todo-content {
  font-size: 13px;
  color: #111827;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.panel-todo-item.completed .todo-content {
  text-decoration: line-through;
  color: #9ca3af;
}

.todo-meta {
  display: flex;
  gap: 6px;
}

/* 标签 */
.tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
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

/* 行操作按钮 */
.row-actions {
  display: flex;
  gap: 4px;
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

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.empty-state__icon {
  color: #d1d5db;
  margin-bottom: 12px;
}

.empty-state__text {
  font-size: 13px;
  color: #9ca3af;
  margin: 0;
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

/* 响应式 */
@media (max-width: 1024px) {
  .todo-container {
    grid-template-columns: 1fr;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .page-header {
    flex-direction: column;
    gap: 12px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
