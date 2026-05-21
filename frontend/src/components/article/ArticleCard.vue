<template>
  <div class="article-card" @click="goToDetail">
    <div class="card-inner">
      <div class="card-image" v-if="article.coverImage">
        <img v-lazy="article.coverImage" :alt="article.title" />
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
