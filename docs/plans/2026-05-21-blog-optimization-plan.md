# 博客优化实施计划

> **For implementer:** Use TDD throughout. Write failing test first. Watch it fail. Then implement.

**Goal:** 重构博客代码，优化前端组件拆分和后端接口规范，为后续优化打好基础

**Architecture:** 渐进式重构，从最需要优化的模块开始，逐步拆分组件和规范接口

**Tech Stack:** Vue 3, Pinia, Element Plus, Spring Boot, MyBatis-Plus, Knife4j

---

## 阶段一：前端组件拆分

### Task 1: 创建通用分页器组件

**Files:**
- Create: `frontend/src/components/common/Pagination.vue`
- Modify: `frontend/src/views/Articles.vue`

**Step 1: Write the failing test**
```javascript
// 测试分页器组件是否存在
describe('Pagination Component', () => {
  it('renders pagination component', () => {
    const wrapper = mount(Pagination)
    expect(wrapper.exists()).toBe(true)
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/components/common/Pagination.vue'"

**Step 3: Write minimal implementation**
```vue
<!-- frontend/src/components/common/Pagination.vue -->
<template>
  <div class="pagination-container">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="pageSizes"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      background
      @size-change="handleSizeChange"
      @current-change="handlePageChange"
    />
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  total: {
    type: Number,
    default: 0
  },
  pageSizes: {
    type: Array,
    default: () => [10, 20, 50]
  },
  initialPage: {
    type: Number,
    default: 1
  },
  initialPageSize: {
    type: Number,
    default: 10
  }
})

const emit = defineEmits(['page-change', 'size-change'])

const currentPage = ref(props.initialPage)
const pageSize = ref(props.initialPageSize)

watch(currentPage, (newPage) => {
  emit('page-change', newPage)
})

watch(pageSize, (newSize) => {
  emit('size-change', newSize)
})

function handleSizeChange(size) {
  pageSize.value = size
  currentPage.value = 1
  emit('size-change', size)
}

function handlePageChange(page) {
  currentPage.value = page
  emit('page-change', page)
}
</script>

<style scoped>
.pagination-container {
  margin-top: 32px;
  display: flex;
  justify-content: center;
  padding: 20px;
  width: 100%;
  box-sizing: border-box;
}
</style>
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/components/common/Pagination.vue && git commit -m "feat: 添加通用分页器组件"`

---

### Task 2: 创建文章卡片组件

**Files:**
- Create: `frontend/src/components/article/ArticleCard.vue`
- Modify: `frontend/src/views/Articles.vue`

**Step 1: Write the failing test**
```javascript
// 测试文章卡片组件是否存在
describe('ArticleCard Component', () => {
  it('renders article card component', () => {
    const wrapper = mount(ArticleCard, {
      props: {
        article: {
          id: 1,
          title: '测试文章',
          summary: '测试摘要',
          coverImage: 'test.jpg',
          createTime: '2026-05-21',
          viewCount: 100,
          commentCount: 10,
          categoryName: '测试分类',
          tags: ['标签1', '标签2']
        }
      }
    })
    expect(wrapper.exists()).toBe(true)
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/components/article/ArticleCard.vue'"

**Step 3: Write minimal implementation**
```vue
<!-- frontend/src/components/article/ArticleCard.vue -->
<template>
  <div class="article-card" @click="goToDetail">
    <div class="card-inner">
      <div class="card-image" v-if="article.coverImage">
        <img :src="article.coverImage" :alt="article.title" />
      </div>
      <div class="card-content">
        <div class="card-header">
          <h3 class="card-title">{{ article.title }}</h3>
          <el-tag v-if="article.categoryName" type="primary" size="small" effect="plain">
            {{ article.categoryName }}
          </el-tag>
        </div>
        <p class="card-summary">{{ article.summary || '暂无摘要' }}</p>
        <div class="card-meta">
          <span class="meta-item">
            <el-icon><Calendar /></el-icon>
            {{ formatDate(article.createTime) }}
          </span>
          <span class="meta-item">
            <el-icon><View /></el-icon>
            {{ article.viewCount || 0 }}
          </span>
          <span class="meta-item">
            <el-icon><ChatLineSquare /></el-icon>
            {{ article.commentCount || 0 }}
          </span>
        </div>
        <div class="card-tags" v-if="article.tags">
          <el-tag
            v-for="tag in (Array.isArray(article.tags) ? article.tags : String(article.tags || '').split(',')).slice(0, 3)"
            :key="Array.isArray(article.tags) ? tag : tag.trim()"
            size="small"
            type="info"
            effect="plain"
          >{{ Array.isArray(article.tags) ? tag : tag.trim() }}</el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Calendar, View, ChatLineSquare } from '@element-plus/icons-vue'

const props = defineProps({
  article: {
    type: Object,
    required: true
  }
})

const router = useRouter()

function goToDetail() {
  router.push(`/post/${props.article.id}`)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}
</script>

<style scoped>
.article-card {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  border-color: rgba(255, 255, 255, 0.4);
}

.card-inner {
  display: flex;
  flex-direction: row;
  box-sizing: border-box;
}

.card-image {
  width: 200px;
  min-height: 160px;
  flex-shrink: 0;
  overflow: hidden;
  box-sizing: border-box;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.article-card:hover .card-image img {
  transform: scale(1.1);
}

.card-content {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 12px;
}

.card-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  line-height: 1.4;
  flex: 1;
  transition: color 0.3s;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.article-card:hover .card-title {
  color: #667eea;
}

.card-summary {
  color: #e0e0e0;
  margin: 0 0 16px;
  line-height: 1.8;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
  flex: 1;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.card-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 12px;
  color: #b0b0b0;
  font-size: 14px;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-item .el-icon {
  font-size: 16px;
}

.card-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.card-tags .el-tag {
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  color: #ffffff !important;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}
</style>
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/components/article/ArticleCard.vue && git commit -m "feat: 添加文章卡片组件"`

---

### Task 3: 创建时间轴组件

**Files:**
- Create: `frontend/src/components/article/ArticleTimeline.vue`
- Modify: `frontend/src/views/Articles.vue`

**Step 1: Write the failing test**
```javascript
// 测试时间轴组件是否存在
describe('ArticleTimeline Component', () => {
  it('renders article timeline component', () => {
    const wrapper = mount(ArticleTimeline, {
      props: {
        timelineData: {
          2026: [
            {
              id: 1,
              title: '测试文章',
              summary: '测试摘要',
              createTime: '2026-05-21',
              viewCount: 100,
              categoryName: '测试分类'
            }
          ]
        }
      }
    })
    expect(wrapper.exists()).toBe(true)
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/components/article/ArticleTimeline.vue'"

**Step 3: Write minimal implementation**
```vue
<!-- frontend/src/components/article/ArticleTimeline.vue -->
<template>
  <div class="timeline-container">
    <div v-for="(yearPosts, year) in timelineData" :key="year" class="timeline-year">
      <div class="timeline-header">
        <div class="timeline-year-badge">{{ year }}</div>
        <div class="timeline-year-line"></div>
      </div>
      <div class="timeline-items">
        <div
          v-for="post in yearPosts"
          :key="post.id"
          class="timeline-item"
          @click="goToDetail(post.id)"
        >
          <div class="timeline-date">
            <span class="date-day">{{ getDay(post.createTime) }}</span>
            <span class="date-month">{{ getMonth(post.createTime) }}</span>
          </div>
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <h4 class="timeline-title">{{ post.title }}</h4>
            <p class="timeline-summary">{{ post.summary }}</p>
            <div class="timeline-meta">
              <el-tag v-if="post.categoryName" size="small">{{ post.categoryName }}</el-tag>
              <span class="meta-views"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { View } from '@element-plus/icons-vue'

const props = defineProps({
  timelineData: {
    type: Object,
    required: true
  }
})

const router = useRouter()

function goToDetail(id) {
  router.push(`/post/${id}`)
}

function getDay(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).getDate()
}

function getMonth(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN', { month: 'short' })
}
</script>

<style scoped>
.timeline-container {
  padding: 16px 0;
}

.timeline-year {
  margin-bottom: 32px;
}

.timeline-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.timeline-year-badge {
  color: #ffffff;
  padding: 6px 20px;
  border-radius: 4px;
  font-size: 18px;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.timeline-year-line {
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
  margin-left: 16px;
}

.timeline-items {
  position: relative;
  padding-left: 24px;
}

.timeline-items::before {
  content: '';
  position: absolute;
  left: 3px;
  top: 0;
  bottom: 0;
  width: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.timeline-item {
  position: relative;
  display: flex;
  gap: 16px;
  padding: 14px 16px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(4px);
}

.timeline-item:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.2);
}

.timeline-date {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 44px;
}

.date-day {
  font-size: 24px;
  font-weight: 600;
  color: #a0a0a0;
  line-height: 1;
}

.date-month {
  font-size: 12px;
  color: #888888;
  margin-top: 4px;
}

.timeline-dot {
  position: absolute;
  left: -22px;
  top: 22px;
  width: 8px;
  height: 8px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
}

.timeline-content {
  flex: 1;
}

.timeline-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 500;
  color: #ffffff;
}

.timeline-summary {
  color: #a0a0a0;
  font-size: 13px;
  margin: 0 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.timeline-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.timeline-meta .el-tag {
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  color: #ffffff !important;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.meta-views {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #b0b0b0;
  font-size: 13px;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}
</style>
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/components/article/ArticleTimeline.vue && git commit -m "feat: 添加时间轴组件"`

---

### Task 4: 创建侧边栏组件

**Files:**
- Create: `frontend/src/components/article/ArticleSidebar.vue`
- Modify: `frontend/src/views/Articles.vue`

**Step 1: Write the failing test**
```javascript
// 测试侧边栏组件是否存在
describe('ArticleSidebar Component', () => {
  it('renders article sidebar component', () => {
    const wrapper = mount(ArticleSidebar, {
      props: {
        archives: [],
        categories: []
      }
    })
    expect(wrapper.exists()).toBe(true)
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/components/article/ArticleSidebar.vue'"

**Step 3: Write minimal implementation**
```vue
<!-- frontend/src/components/article/ArticleSidebar.vue -->
<template>
  <div class="sidebar w-full lg:flex-[0_0_300px] flex-shrink-0 mt-8 lg:mt-0">
    <div class="sticky top-4">
      <el-card class="archive-card glass-card" shadow="hover">
        <template #header>
          <div class="flex justify-between items-center">
            <span class="font-bold text-lg">
              <el-icon class="mr-2"><Calendar /></el-icon>年份归档
            </span>
            <el-tag type="info" size="small">{{ total }} 篇</el-tag>
          </div>
        </template>
        <div class="archive-list">
          <el-collapse v-model="activeYears" class="custom-collapse">
            <el-collapse-item
              v-for="year in archives"
              :key="year.year"
              :name="year.year"
            >
              <template #title>
                <div class="year-header" @click.stop="toggleYear(year.year)">
                  <span class="year-label">
                    <el-icon class="year-arrow" :class="{ 'is-active': activeYears.includes(year.year) }">
                      <ArrowRight />
                    </el-icon>
                    {{ year.year }}年
                  </span>
                  <span class="year-count">{{ year.total }}</span>
                </div>
              </template>
              <ul class="month-list">
                <li
                  v-for="month in year.months"
                  :key="month.month"
                  class="month-item"
                  :class="{ 'is-active': selectedYear === year.year && selectedMonth === month.month }"
                  @click="selectMonth(year.year, month.month)"
                >
                  <span class="month-label">{{ month.month }}月</span>
                  <span class="month-count">{{ month.count }}</span>
                </li>
              </ul>
            </el-collapse-item>
          </el-collapse>
        </div>

        <div class="archive-actions" v-if="selectedYear || selectedMonth">
          <el-button text size="small" @click="clearFilter">
            <el-icon><RefreshRight /></el-icon>
            清除筛选
          </el-button>
        </div>
      </el-card>

      <el-card class="mt-4 category-card glass-card" shadow="hover">
        <template #header>
          <span class="font-bold text-lg">
            <el-icon class="mr-2"><PriceTag /></el-icon>分类筛选
          </span>
        </template>
        <div class="category-list">
          <div
            v-for="cat in categories"
            :key="cat.id"
            class="category-item"
            :class="{ 'is-active': selectedCategory === cat.id }"
            @click="selectCategory(cat.id)"
          >
            <span class="category-name">{{ cat.name }}</span>
            <span class="category-count">{{ cat.articleCount || 0 }}</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Calendar, ArrowRight, RefreshRight, PriceTag } from '@element-plus/icons-vue'

const props = defineProps({
  archives: {
    type: Array,
    default: () => []
  },
  categories: {
    type: Array,
    default: () => []
  },
  total: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['year-select', 'month-select', 'category-select', 'clear-filter'])

const activeYears = ref([])
const selectedYear = ref(null)
const selectedMonth = ref(null)
const selectedCategory = ref(null)

function toggleYear(year) {
  const index = activeYears.value.indexOf(year)
  if (index > -1) {
    activeYears.value.splice(index, 1)
  } else {
    activeYears.value.push(year)
  }
}

function selectMonth(year, month) {
  if (selectedYear.value === year && selectedMonth.value === month) {
    selectedMonth.value = null
  } else {
    selectedYear.value = year
    selectedMonth.value = month
  }
  emit('month-select', { year, month })
}

function selectCategory(catId) {
  selectedCategory.value = selectedCategory.value === catId ? null : catId
  emit('category-select', selectedCategory.value)
}

function clearFilter() {
  selectedYear.value = null
  selectedMonth.value = null
  selectedCategory.value = null
  emit('clear-filter')
}
</script>

<style scoped>
.glass-card {
  background-color: transparent !important;
  backdrop-filter: none;
  border-radius: 8px !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: none !important;
  padding: 16px !important;
  margin-bottom: 16px !important;
}

.archive-card :deep(.el-card__header),
.category-card :deep(.el-card__header) {
  background: transparent;
  color: #ffffff;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.archive-card :deep(.el-card__header) span,
.category-card :deep(.el-card__header) span {
  color: #ffffff;
  font-weight: 600;
}

.custom-collapse :deep(.el-collapse-item__header) {
  background: transparent;
  border: none;
  height: 44px;
  line-height: 44px;
  padding: 0;
  font-size: 14px;
  color: #ffffff;
}

.custom-collapse :deep(.el-collapse-item__wrap) {
  border: none;
  background: transparent;
}

.custom-collapse :deep(.el-collapse-item__content) {
  padding-bottom: 0;
}

.year-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 6px 0;
}

.year-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: #ffffff;
}

.year-arrow {
  transition: transform 0.3s;
  font-size: 12px;
}

.year-arrow.is-active {
  transform: rotate(90deg);
}

.month-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.month-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  margin: 2px 0;
  cursor: pointer;
  transition: all 0.2s;
  color: #a0a0a0;
}

.month-item:hover {
  background: rgba(255, 255, 255, 0.05);
  padding: 10px 8px;
  border-radius: 4px;
}

.month-item.is-active {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.08);
  padding: 10px 8px;
  border-radius: 4px;
}

.year-count {
  color: #888888;
  font-size: 12px;
  font-weight: 400;
}

.month-count {
  color: #888888;
  font-size: 12px;
  font-weight: 400;
}

.archive-actions {
  padding: 12px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  text-align: center;
}

.archive-actions :deep(.el-button) {
  color: #a0a0a0 !important;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  cursor: pointer;
  transition: all 0.2s;
  color: #a0a0a0;
}

.category-item:hover {
  background: rgba(255, 255, 255, 0.05);
  padding: 10px 8px;
  border-radius: 4px;
}

.category-item.is-active {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.08);
  padding: 10px 8px;
  border-radius: 4px;
}

.category-item .category-count {
  color: #888888;
  font-size: 12px;
  font-weight: 400;
}
</style>
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/components/article/ArticleSidebar.vue && git commit -m "feat: 添加文章侧边栏组件"`

---

### Task 5: 重构Articles.vue使用新组件

**Files:**
- Modify: `frontend/src/views/Articles.vue`

**Step 1: Write the failing test**
```javascript
// 测试Articles.vue重构后功能正常
describe('Articles View', () => {
  it('renders articles page with new components', () => {
    const wrapper = mount(Articles)
    expect(wrapper.exists()).toBe(true)
    expect(wrapper.find('.articles-page').exists()).toBe(true)
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/components/article/ArticleCard.vue'"

**Step 3: Write minimal implementation**
```vue
<!-- frontend/src/views/Articles.vue -->
<template>
  <MainLayout>
    <div class="articles-page w-full px-4 sm:px-6 lg:px-8 py-8 min-h-screen flex flex-col overflow-x-hidden">
      <div class="header">
        <div class="flex items-center justify-between flex-wrap gap-4">
          <h2>文章归档</h2>
          <div class="view-toggle">
            <el-radio-group v-model="viewMode" size="default">
              <el-radio-button value="card">
                <el-icon><Grid /></el-icon> 卡片视图
              </el-radio-button>
              <el-radio-button value="timeline">
                <el-icon><Operation /></el-icon> 时间轴
              </el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </div>

      <div class="flex flex-col lg:flex-row items-start gap-6 lg:gap-8 flex-1">
        <div class="flex-1 w-full">
          <div v-loading="loading" class="article-list">
            <el-empty v-if="!loading && error" description="加载失败" :image-size="200" />
            <el-empty v-else-if="!loading && filteredPosts.length === 0" description="暂无文章" />

            <template v-else>
              <transition-group name="fade" tag="div" class="card-list" v-if="viewMode === 'card'">
                <ArticleCard
                  v-for="post in paginatedPosts"
                  :key="post.id"
                  :article="post"
                />
              </transition-group>

              <ArticleTimeline
                v-else
                :timeline-data="timelineData"
              />
            </template>
          </div>

          <Pagination
            v-if="filteredPosts.length > 0"
            :total="filteredPosts.length"
            @page-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>

        <ArticleSidebar
          :archives="archives"
          :categories="categories"
          :total="total"
          @month-select="handleMonthSelect"
          @category-select="handleCategorySelect"
          @clear-filter="clearFilter"
        />
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Grid, Operation } from '@element-plus/icons-vue'
import MainLayout from '@/components/MainLayout.vue'
import ArticleCard from '@/components/article/ArticleCard.vue'
import ArticleTimeline from '@/components/article/ArticleTimeline.vue'
import ArticleSidebar from '@/components/article/ArticleSidebar.vue'
import Pagination from '@/components/common/Pagination.vue'
import request from '@/utils/request'

const posts = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const error = ref('')
const viewMode = ref('card')
const selectedYear = ref(null)
const selectedMonth = ref(null)
const selectedCategory = ref(null)

const allPosts = computed(() => posts.value)
const filteredPosts = computed(() => {
  let result = allPosts.value
  if (selectedYear.value && selectedMonth.value) {
    result = result.filter(p => {
      const date = new Date(p.createTime)
      return date.getFullYear() === selectedYear.value && date.getMonth() + 1 === selectedMonth.value
    })
  } else if (selectedYear.value) {
    result = result.filter(p => new Date(p.createTime).getFullYear() === selectedYear.value)
  }
  if (selectedCategory.value) {
    result = result.filter(p => p.categoryId === selectedCategory.value)
  }
  return result
})

const paginatedPosts = computed(() => {
  const start = (pageNum.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredPosts.value.slice(start, end)
})

const timelineData = computed(() => {
  const data = {}
  for (const post of filteredPosts.value) {
    const year = new Date(post.createTime).getFullYear()
    if (!data[year]) data[year] = []
    data[year].push(post)
  }
  return data
})

const archives = computed(() => {
  const yearMap = {}
  for (const post of posts.value) {
    const date = new Date(post.createTime)
    const year = date.getFullYear()
    const month = date.getMonth() + 1
    if (!yearMap[year]) {
      yearMap[year] = { year, total: 0, months: {} }
    }
    yearMap[year].total++
    yearMap[year].months[month] = (yearMap[year].months[month] || 0) + 1
  }
  return Object.values(yearMap)
    .map(y => ({
      ...y,
      months: Object.entries(y.months)
        .map(([month, count]) => ({ month: parseInt(month), count }))
        .sort((a, b) => b.month - a.month)
    }))
    .sort((a, b) => b.year - a.year)
})

async function fetchPosts() {
  loading.value = true
  error.value = ''
  try {
    const res = await request.get('/posts/all')
    posts.value = Array.isArray(res.data) ? res.data : (res.data?.list || res.data?.records || [])
    total.value = posts.value.length
  } catch (err) {
    console.error('加载失败:', err)
    error.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await request.get('/categories')
    categories.value = res.data || []
  } catch (err) {
    console.error('分类加载失败:', err)
  }
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
}

function handlePageChange(page) {
  pageNum.value = page
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function handleMonthSelect({ year, month }) {
  selectedYear.value = year
  selectedMonth.value = month
  pageNum.value = 1
}

function handleCategorySelect(catId) {
  selectedCategory.value = catId
  pageNum.value = 1
}

function clearFilter() {
  selectedYear.value = null
  selectedMonth.value = null
  selectedCategory.value = null
  pageNum.value = 1
}

onMounted(() => {
  fetchPosts()
  fetchCategories()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Ma+Shan+Zheng&display=swap');

.articles-page {
  background: transparent;
  min-height: calc(100vh - 120px);
}

.header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid rgba(255, 255, 255, 0.1);
}

.header h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.view-toggle :deep(.el-radio-button__inner) {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.3);
  color: #ffffff;
}

.view-toggle :deep(.el-radio-button__orig-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: #ffffff;
}

.card-list {
  display: grid;
  gap: 20px;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
  padding: 20px;
  width: 100%;
  box-sizing: border-box;
}

.fade-enter-active,
.fade-leave-active {
  transition: all 0.4s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

:deep(.el-empty__description) {
  color: #ffffff !important;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

@media (max-width: 768px) {
  .articles-page {
    padding: 12px;
    background: transparent;
    min-height: 100vh;
  }

  .header {
    margin-bottom: 16px;
    padding-bottom: 12px;
  }

  .header h2 {
    font-size: 22px;
  }

  .view-toggle {
    width: 100%;
  }

  .card-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .sidebar {
    display: none;
  }

  .pagination {
    padding: 10px;
    margin-top: 20px;
  }
}

@media (max-width: 480px) {
  .articles-page {
    padding: 8px;
  }

  .header h2 {
    font-size: 20px;
  }
}
</style>
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/views/Articles.vue && git commit -m "feat: 重构Articles.vue使用新组件"`

---

## 阶段二：后端接口规范

### Task 6: 统一API响应格式

**Files:**
- Modify: `backend/src/main/java/com/chuchen/blog/common/Result.java`

**Step 1: Write the failing test**
```java
// 测试Result类统一响应格式
@Test
void testResultSuccess() {
    Result<String> result = Result.success("测试数据");
    assertEquals(200, result.getCode());
    assertEquals("操作成功", result.getMessage());
    assertEquals("测试数据", result.getData());
}

@Test
void testResultError() {
    Result<String> result = Result.error("操作失败");
    assertEquals(500, result.getCode());
    assertEquals("操作失败", result.getMessage());
    assertNull(result.getData());
}
```

**Step 2: Run test — confirm it fails**
Command: `cd backend && mvn test`
Expected: FAIL — "Result.success() method not found"

**Step 3: Write minimal implementation**
```java
// backend/src/main/java/com/chuchen/blog/common/Result.java
package com.chuchen.blog.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public Result() {}

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
```

**Step 4: Run test — confirm it passes**
Command: `cd backend && mvn test`
Expected: PASS

**Step 5: Commit**
`git add backend/src/main/java/com/chuchen/blog/common/Result.java && git commit -m "feat: 统一API响应格式"`

---

### Task 7: 完善异常处理

**Files:**
- Create: `backend/src/main/java/com/chuchen/blog/common/BusinessException.java`
- Modify: `backend/src/main/java/com/chuchen/blog/common/GlobalExceptionHandler.java`

**Step 1: Write the failing test**
```java
// 测试业务异常类
@Test
void testBusinessException() {
    BusinessException exception = new BusinessException("用户不存在");
    assertEquals("用户不存在", exception.getMessage());
}

// 测试全局异常处理器
@Test
void testHandleBusinessException() {
    GlobalExceptionHandler handler = new GlobalExceptionHandler();
    BusinessException exception = new BusinessException("用户不存在");
    Result<?> result = handler.handleBusinessException(exception);
    assertEquals(500, result.getCode());
    assertEquals("用户不存在", result.getMessage());
}
```

**Step 2: Run test — confirm it fails**
Command: `cd backend && mvn test`
Expected: FAIL — "BusinessException class not found"

**Step 3: Write minimal implementation**
```java
// backend/src/main/java/com/chuchen/blog/common/BusinessException.java
package com.chuchen.blog.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
```

```java
// backend/src/main/java/com/chuchen/blog/common/GlobalExceptionHandler.java
package com.chuchen.blog.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        log.error("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常: {}", e.getMessage());
        return Result.error("系统内部错误");
    }
}
```

**Step 4: Run test — confirm it passes**
Command: `cd backend && mvn test`
Expected: PASS

**Step 5: Commit**
`git add backend/src/main/java/com/chuchen/blog/common/BusinessException.java backend/src/main/java/com/chuchen/blog/common/GlobalExceptionHandler.java && git commit -m "feat: 完善异常处理机制"`

---

## 执行说明

### 两种执行模式

计划已保存到 `docs/plans/2026-05-21-blog-optimization-plan.md`。两种执行选项：

1. **Subagent-Driven（当前会话）** — 我为每个任务调度一个子代理，任务间进行审查
2. **Manual（手动执行）** — 你自己运行任务

### 建议

对于这个项目，我建议使用 **Manual 模式**，因为：
1. 项目结构已经清晰，不需要复杂的子代理调度
2. 你可以逐步执行，随时测试
3. 可以更好地控制重构节奏

### 下一步行动

1. **确认计划：** 检查计划是否符合你的预期
2. **开始执行：** 从Task 1开始，逐步执行每个任务
3. **持续测试：** 每个任务完成后运行测试，确保功能正常
4. **调整计划：** 根据实际情况调整后续任务

需要我开始执行计划吗？还是你想先查看或修改计划？
