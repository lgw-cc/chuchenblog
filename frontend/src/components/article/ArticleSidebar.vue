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
