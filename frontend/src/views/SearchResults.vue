<template>
  <MainLayout>
    <div class="search-page">
      <h2 class="page-title">
        搜索：{{ keyword }}
        <span v-if="total > 0" class="result-count">（共 {{ total }} 条结果）</span>
      </h2>

      <div v-if="loading" class="loading-state">
        <el-icon class="is-loading"><Loading /></el-icon>
        搜索中...
      </div>

      <div v-else-if="posts.length === 0" class="empty-state">
        <p>没有找到相关文章</p>
        <p class="empty-hint">换个关键词试试？</p>
      </div>

      <div v-else class="post-list">
        <div v-for="post in posts" :key="post.id" class="post-card" @click="goToPost(post.id)">
          <div class="post-cover" v-if="post.coverImage">
            <img :src="post.coverImage" :alt="post.title" />
          </div>
          <div class="post-info">
            <h3 class="post-title">{{ post.title }}</h3>
            <p class="post-summary">{{ post.summary }}</p>
            <div class="post-meta">
              <span class="post-date">{{ formatDate(post.createTime) }}</span>
              <span v-if="post.authorName" class="post-author">{{ post.authorName }}</span>
              <span class="post-views">{{ post.viewCount || 0 }} 阅读</span>
            </div>
            <div class="post-tags" v-if="post.tags && post.tags.length">
              <el-tag v-for="tag in post.tags" :key="tag" size="small" type="info">{{ tag }}</el-tag>
            </div>
          </div>
        </div>
      </div>

      <div v-if="total > pageSize" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="fetchSearchResults"
        />
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Loading } from '@element-plus/icons-vue'
import MainLayout from '@/components/MainLayout.vue'
import { searchPosts } from '@/api/post'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const posts = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const loading = ref(false)

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}

function goToPost(id) {
  router.push(`/post/${id}`)
}

async function fetchSearchResults() {
  if (!keyword.value) return
  loading.value = true
  try {
    const res = await searchPosts({ keyword: keyword.value, pageNum: currentPage.value, pageSize })
    posts.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('搜索失败:', e)
  } finally {
    loading.value = false
  }
}

watch(() => route.query.keyword, (val) => {
  keyword.value = val || ''
  currentPage.value = 1
  fetchSearchResults()
})

onMounted(() => {
  keyword.value = route.query.keyword || ''
  fetchSearchResults()
})
</script>

<style scoped>
.search-page {
  max-width: 800px;
  margin: 0 auto;
}

.page-title {
  color: #fff;
  font-size: 24px;
  margin-bottom: 30px;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.8);
}

.result-count {
  font-size: 14px;
  font-weight: normal;
  color: rgba(255, 255, 255, 0.6);
}

.loading-state {
  text-align: center;
  color: rgba(255, 255, 255, 0.7);
  padding: 60px 0;
  font-size: 16px;
}

.empty-state {
  text-align: center;
  color: rgba(255, 255, 255, 0.7);
  padding: 60px 0;
}

.empty-hint {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.4);
  margin-top: 8px;
}

.post-card {
  display: flex;
  gap: 20px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.post-card:hover {
  background: rgba(255, 255, 255, 0.12);
  transform: translateY(-2px);
}

.post-cover {
  flex-shrink: 0;
  width: 160px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
}

.post-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-info {
  flex: 1;
  min-width: 0;
}

.post-title {
  color: #fff;
  font-size: 18px;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-summary {
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  margin: 0 0 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.post-tags {
  margin-top: 8px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 640px) {
  .post-card {
    flex-direction: column;
  }
  .post-cover {
    width: 100%;
    height: 160px;
  }
}
</style>
