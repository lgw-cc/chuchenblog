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
