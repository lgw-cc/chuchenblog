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
