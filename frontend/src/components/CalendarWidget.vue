<template>
  <div class="calendar-widget glass-card">
    <!-- 日历头部 -->
    <div class="calendar-header">
      <button class="nav-btn" @click="prevMonth">
        <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
          <path d="M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z"/>
        </svg>
      </button>
      <div class="header-title">
        <span class="year">{{ currentYear }}年</span>
        <span class="month">{{ currentMonth + 1 }}月</span>
      </div>
      <button class="nav-btn" @click="nextMonth">
        <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
          <path d="M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"/>
        </svg>
      </button>
    </div>

    <!-- 星期标题 -->
    <div class="weekdays">
      <span v-for="day in weekdays" :key="day">{{ day }}</span>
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
        <span class="day-number">{{ day.date }}</span>
        <div v-if="day.todos && day.todos.length > 0" class="todo-dots">
          <span
            v-for="(todo, i) in day.todos.slice(0, 3)"
            :key="i"
            class="todo-dot"
            :class="{ completed: todo.completed }"
          ></span>
        </div>
      </div>
    </div>

    <!-- 待办事项区域 -->
    <div class="todos-section">
      <div class="section-header">
        <h4 class="section-title">
          <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
            <path d="M19 3h-4.18C14.4 1.84 13.3 1 12 1c-1.3 0-2.4.84-2.82 2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm-2 14l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z"/>
          </svg>
          今日待办
        </h4>
        <span class="todo-count">{{ todayTodos.length }}/{{ allTodos.length }}</span>
      </div>

      <!-- 今日待办列表 -->
      <div class="todo-list">
        <div v-if="todayTodos.length === 0" class="empty-todos">
          <span class="empty-icon">✨</span>
          <span class="empty-text">今天没有待办事项</span>
        </div>
        <div
          v-for="todo in todayTodos.slice(0, 5)"
          :key="todo.id"
          class="todo-item"
          :class="{ completed: todo.completed }"
        >
          <label class="todo-checkbox">
            <input type="checkbox" v-model="todo.completed" @change="toggleTodo(todo)">
            <span class="checkmark"></span>
          </label>
          <span class="todo-text">{{ todo.text }}</span>
          <span v-if="todo.priority" class="todo-priority" :class="todo.priority">
            {{ todo.priority === 'high' ? '高' : todo.priority === 'medium' ? '中' : '低' }}
          </span>
        </div>
      </div>

      <!-- 添加待办 -->
      <div class="add-todo">
        <input
          v-model="newTodoText"
          type="text"
          placeholder="添加新待办..."
          class="todo-input"
          @keyup.enter="addTodo"
        >
        <button class="add-btn" @click="addTodo" :disabled="!newTodoText.trim()">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor">
            <path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { getTodosByMonth, addTodo as addTodoApi, toggleTodoComplete } from '@/api/todo'
import { ElMessage } from 'element-plus'

const today = new Date()
const currentYear = ref(today.getFullYear())
const currentMonth = ref(today.getMonth())
const selectedDate = ref(today)
const newTodoText = ref('')

const weekdays = ['日', '一', '二', '三', '四', '五', '六']

// 待办事项数据
const todos = ref([])

// 从后端加载待办事项
const loadTodos = async () => {
  try {
    const year = currentYear.value
    const month = currentMonth.value + 1
    const res = await getTodosByMonth(year, month)
    if (res.data) {
      // 转换数据格式，适配前端
      todos.value = res.data.map(item => ({
        id: item.id,
        text: item.content,
        date: item.todoDate,
        completed: item.completed === 1,
        priority: item.priority === 1 ? 'high' : item.priority === 2 ? 'medium' : 'low',
        sortOrder: item.sortOrder
      }))
    }
  } catch (error) {
    console.error('加载待办事项失败:', error)
    // 如果是未登录状态，使用空数据
    todos.value = []
  }
}

// 格式化日期
const formatDate = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 计算日历天数
const calendarDays = computed(() => {
  const year = currentYear.value
  const month = currentMonth.value

  // 本月第一天
  const firstDay = new Date(year, month, 1)
  // 本月最后一天
  const lastDay = new Date(year, month + 1, 0)

  // 第一天是星期几（0-6）
  const startWeekday = firstDay.getDay()
  // 本月总天数
  const daysInMonth = lastDay.getDate()

  const days = []

  // 上个月的天数（填充前面的空白）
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

  // 下个月的天数（填充后面的空白）
  const remaining = 42 - days.length // 6行 x 7天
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

// 今日待办
const todayTodos = computed(() => {
  return getTodosForDate(today)
})

// 所有待办（未完成）
const allTodos = computed(() => {
  return todos.value.filter(todo => !todo.completed)
})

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

// 选择日期
const selectDate = (day) => {
  selectedDate.value = day.fullDate
}

// 获取日期单元格的样式类
const getDayCellClass = (day) => {
  const classes = {
    'other-month': !day.isCurrentMonth,
    'is-today': day.isToday
  }

  // 判断是否是过去的日期（不包括今天）
  const todayStart = new Date(today.getFullYear(), today.getMonth(), today.getDate())
  const dayStart = new Date(day.fullDate.getFullYear(), day.fullDate.getMonth(), day.fullDate.getDate())
  const isPast = dayStart < todayStart

  const todoCount = day.todos ? day.todos.length : 0

  // 根据任务数量和日期状态设置样式类
  if (isPast) {
    if (todoCount === 0) {
      // 过去的日期且没有任务：浅绿色
      classes['past-no-tasks'] = true
    } else if (todoCount > 0 && todoCount <= 5) {
      // 有1-5个任务：根据数量设置不同深度的绿色
      classes[`past-tasks-${todoCount}`] = true
    } else if (todoCount > 5) {
      // 超过5个任务：红色
      classes['past-tasks-many'] = true
    }
  } else {
    // 未来的日期或今天
    if (todoCount > 0) {
      if (todoCount <= 5) {
        classes[`tasks-${todoCount}`] = true
      } else {
        classes['tasks-many'] = true
      }
    }
  }

  return classes
}

// 添加待办
const addTodo = async () => {
  if (!newTodoText.value.trim()) return

  try {
    const todoData = {
      content: newTodoText.value.trim(),
      todoDate: formatDate(selectedDate.value),
      priority: 2,
      completed: 0,
      sortOrder: 0
    }

    const res = await addTodoApi(todoData)
    if (res.data) {
      // 添加到本地列表
      todos.value.push({
        id: res.data.id,
        text: res.data.content,
        date: res.data.todoDate,
        completed: false,
        priority: 'medium',
        sortOrder: 0
      })
      newTodoText.value = ''
      ElMessage.success('添加成功')
    }
  } catch (error) {
    console.error('添加待办失败:', error)
    ElMessage.error('添加失败')
  }
}

// 切换待办状态
const toggleTodo = async (todo) => {
  try {
    await toggleTodoComplete(todo.id)
  } catch (error) {
    console.error('更新待办状态失败:', error)
    // 回滚本地状态
    todo.completed = !todo.completed
  }
}

// 监听月份变化，重新加载待办事项
watch([currentYear, currentMonth], () => {
  loadTodos()
})

onMounted(() => {
  loadTodos()
})
</script>

<style scoped>
.calendar-widget {
  background-color: var(--bg-card) !important;
  backdrop-filter: var(--glass-blur);
  border-radius: 16px !important;
  border: 1px solid var(--border-color) !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2) !important;
  padding: 20px !important;
  margin-bottom: 20px !important;
}

/* 日历头部 */
.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.header-title {
  display: flex;
  gap: 6px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.nav-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  padding: 6px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.nav-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* 星期标题 */
.weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  margin-bottom: 8px;
}

.weekdays span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  font-weight: 500;
}

/* 日期网格 */
.days-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
}

.day-cell {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
  position: relative;
}

.day-cell:hover {
  background: rgba(255, 255, 255, 0.1);
}

.day-cell.other-month {
  opacity: 0.3;
}

.day-cell.is-today {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.day-cell.is-today .day-number {
  color: #fff;
  font-weight: 600;
}

.day-number {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

/* 过去日期且无任务：浅绿色 */
.day-cell.past-no-tasks {
  background: rgba(34, 197, 94, 0.15);
}

.day-cell.past-no-tasks .day-number {
  color: rgba(34, 197, 94, 0.8);
}

/* 过去日期有任务：根据任务数量设置不同深度的绿色 */
.day-cell.past-tasks-1 {
  background: rgba(34, 197, 94, 0.25);
}

.day-cell.past-tasks-1 .day-number {
  color: rgba(34, 197, 94, 0.9);
}

.day-cell.past-tasks-2 {
  background: rgba(34, 197, 94, 0.35);
}

.day-cell.past-tasks-2 .day-number {
  color: #22c55e;
}

.day-cell.past-tasks-3 {
  background: rgba(34, 197, 94, 0.45);
}

.day-cell.past-tasks-3 .day-number {
  color: #22c55e;
}

.day-cell.past-tasks-4 {
  background: rgba(34, 197, 94, 0.55);
}

.day-cell.past-tasks-4 .day-number {
  color: #fff;
}

.day-cell.past-tasks-5 {
  background: rgba(34, 197, 94, 0.65);
}

.day-cell.past-tasks-5 .day-number {
  color: #fff;
}

/* 过去日期任务过多：红色 */
.day-cell.past-tasks-many {
  background: rgba(239, 68, 68, 0.6);
}

.day-cell.past-tasks-many .day-number {
  color: #fff;
}

/* 未来日期有任务：根据任务数量设置不同深度的紫色 */
.day-cell.tasks-1 {
  background: rgba(102, 126, 234, 0.2);
}

.day-cell.tasks-2 {
  background: rgba(102, 126, 234, 0.3);
}

.day-cell.tasks-3 {
  background: rgba(102, 126, 234, 0.4);
}

.day-cell.tasks-4 {
  background: rgba(102, 126, 234, 0.5);
}

.day-cell.tasks-5 {
  background: rgba(102, 126, 234, 0.6);
}

/* 未来日期任务过多：红色 */
.day-cell.tasks-many {
  background: rgba(239, 68, 68, 0.5);
}

.day-cell.tasks-many .day-number {
  color: #fff;
}

/* 待办指示点 */
.todo-dots {
  display: flex;
  gap: 2px;
  margin-top: 2px;
}

.todo-dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: #667eea;
}

.todo-dot.completed {
  background: rgba(255, 255, 255, 0.3);
}

/* 待办事项区域 */
.todos-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.todo-count {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  background: rgba(255, 255, 255, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
}

/* 待办列表 */
.todo-list {
  max-height: 200px;
  overflow-y: auto;
}

.empty-todos {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  color: rgba(255, 255, 255, 0.4);
}

.empty-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.empty-text {
  font-size: 13px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 8px;
  transition: background 0.2s;
}

.todo-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.todo-item.completed .todo-text {
  text-decoration: line-through;
  opacity: 0.5;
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
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  transition: all 0.2s;
}

.todo-checkbox input:checked ~ .checkmark {
  background: linear-gradient(135deg, #22c55e, #16a34a);
  border-color: transparent;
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

.todo-text {
  flex: 1;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.todo-priority {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 500;
}

.todo-priority.high {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

.todo-priority.medium {
  background: rgba(234, 179, 8, 0.2);
  color: #eab308;
}

.todo-priority.low {
  background: rgba(34, 197, 94, 0.2);
  color: #22c55e;
}

/* 添加待办 */
.add-todo {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.todo-input {
  flex: 1;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 8px 12px;
  color: #fff;
  font-size: 13px;
  outline: none;
  transition: border-color 0.2s;
}

.todo-input::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.todo-input:focus {
  border-color: rgba(34, 197, 94, 0.5);
}

.add-btn {
  background: linear-gradient(135deg, #22c55e, #16a34a);
  border: none;
  border-radius: 8px;
  padding: 8px 12px;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.add-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(34, 197, 94, 0.4);
}

.add-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 滚动条样式 */
.todo-list::-webkit-scrollbar {
  width: 4px;
}

.todo-list::-webkit-scrollbar-track {
  background: transparent;
}

.todo-list::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
}
</style>
