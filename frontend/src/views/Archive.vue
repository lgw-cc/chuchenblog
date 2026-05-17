<template>
  <MainLayout>
    <div class="archive-page">
      <h2 class="page-title">文章归档</h2>
      <p class="page-subtitle">共 {{ totalPosts }} 篇文章</p>

      <div v-if="loading" class="loading-state">
        <el-icon class="is-loading"><Loading /></el-icon>
        加载中...
      </div>

      <div v-else class="timeline">
        <div v-for="(group, yearMonth) in groupedPosts" :key="yearMonth" class="year-month-group">
          <div class="group-header">
            <span class="group-label">{{ yearMonth }}</span>
            <span class="group-count">{{ group.length }} 篇</span>
          </div>
          <div class="group-items">
            <div v-for="post in group" :key="post.id" class="timeline-item" @click="goToPost(post.id)">
              <div class="item-dot"></div>
              <div class="item-content">
                <span class="item-date">{{ formatDay(post.createTime) }}</span>
                <span class="item-title">{{ post.title }}</span>
                <span v-if="post.categoryName" class="item-category">{{ post.categoryName }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading } from '@element-plus/icons-vue'
import MainLayout from '@/components/MainLayout.vue'
import { getArchive } from '@/api/post'

const router = useRouter()
const posts = ref([])
const loading = ref(false)

const totalPosts = computed(() => posts.value.length)

const groupedPosts = computed(() => {
  const groups = {}
  for (const post of posts.value) {
    const d = new Date(post.createTime)
    const key = `${d.getFullYear()}年${String(d.getMonth() + 1).padStart(2, '0')}月`
    if (!groups[key]) groups[key] = []
    groups[key].push(post)
  }
  return groups
})

function formatDay(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${String(d.getDate()).padStart(2, '0')}日`
}

function goToPost(id) {
  router.push(`/post/${id}`)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getArchive()
    posts.value = res.data || []
  } catch (e) {
    console.error('获取归档失败:', e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.archive-page {
  max-width: 700px;
  margin: 0 auto;
}

.page-title {
  color: #fff;
  font-size: 28px;
  margin: 0 0 8px;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.8);
}

.page-subtitle {
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
  margin: 0 0 40px;
}

.loading-state {
  text-align: center;
  color: rgba(255, 255, 255, 0.7);
  padding: 60px 0;
  font-size: 16px;
}

.timeline {
  position: relative;
  padding-left: 30px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 8px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: rgba(255, 255, 255, 0.15);
}

.year-month-group {
  margin-bottom: 30px;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  position: relative;
}

.group-label {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.group-count {
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
}

.group-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.timeline-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  position: relative;
}

.timeline-item:hover {
  background: rgba(255, 255, 255, 0.08);
}

.item-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  flex-shrink: 0;
  position: absolute;
  left: -26px;
}

.timeline-item:hover .item-dot {
  background: #10b981;
}

.item-content {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.item-date {
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
  flex-shrink: 0;
  width: 40px;
}

.item-title {
  color: rgba(255, 255, 255, 0.85);
  font-size: 15px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.timeline-item:hover .item-title {
  color: #fff;
}

.item-category {
  color: rgba(255, 255, 255, 0.4);
  font-size: 12px;
  background: rgba(255, 255, 255, 0.08);
  padding: 2px 8px;
  border-radius: 4px;
  flex-shrink: 0;
}

@media (max-width: 640px) {
  .archive-page {
    padding: 0 10px;
  }
  .item-content {
    flex-wrap: wrap;
  }
  .item-category {
    display: none;
  }
}
</style>
