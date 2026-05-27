<template>
  <MainLayout>
    <div class="about-page">
      <!-- Hero 区域 -->
      <div class="hero-section">
        <div class="hero-content">
          <div class="avatar-container">
            <img :src="aboutInfo.avatarUrl || defaultAvatar" alt="博主头像" class="hero-avatar" @error="handleAvatarError" />
          </div>
          <h1 class="hero-name">{{ aboutInfo.name }}</h1>
          <p class="hero-bio">{{ aboutInfo.bio }}</p>
        </div>
      </div>

      <!-- 主内容区域 -->
      <div class="main-content">
        <!-- 技能标签 -->
        <div class="content-card" v-if="aboutInfo.skills.length > 0">
          <div class="card-header">
            <h2 class="card-title">技能标签</h2>
          </div>
          <div class="skills-cloud">
            <span v-for="(tag, index) in aboutInfo.skills" :key="tag" class="skill-tag">
              {{ tag }}
            </span>
          </div>
        </div>

        <!-- 个人经历 -->
        <div class="content-card" v-if="aboutInfo.experience.length > 0">
          <div class="card-header">
            <h2 class="card-title">个人经历</h2>
          </div>
          <div class="experience-list">
            <div v-for="(item, index) in aboutInfo.experience" :key="index" class="experience-item"
                 :class="{ expanded: expandedItem === index }" @click="toggleExpand(index)">
              <div class="experience-year">{{ item.date }}</div>
              <div class="experience-content">
                <h3 class="experience-title">{{ item.title }}</h3>
                <p class="experience-desc">{{ item.description }}</p>
                <div v-if="item.details" class="experience-details" :class="{ show: expandedItem === index }">
                  <p>{{ item.details }}</p>
                </div>
              </div>
              <div class="experience-arrow" :class="{ rotate: expandedItem === index }">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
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
import MainLayout from '@/components/MainLayout.vue'
import request from '@/utils/request'

const activeSkill = ref(null)
const expandedItem = ref(null)

const aboutInfo = ref({
  name: '初尘',
  title: '关于我',
  avatarUrl: '',
  bio: '热爱技术，分享生活',
  skills: [],
  experience: []
})

const defaultAvatar = 'https://chuchenblog.oss-cn-beijing.aliyuncs.com/uploads/2026/04/28/33abfece-6615-4938-8555-c6d43cb27208.jpg'

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

function toggleExpand(index) {
  expandedItem.value = expandedItem.value === index ? null : index
}

onMounted(async () => {
  try {
    const res = await request.get('/about')
    if (res.data) {
      aboutInfo.value = {
        name: res.data.name || '初尘',
        title: res.data.title || '关于我',
        avatarUrl: res.data.avatarUrl || '',
        bio: res.data.bio || '热爱技术，分享生活',
        skills: res.data.skills || [],
        experience: res.data.experience || []
      }
    }
  } catch (e) {
    console.error('获取关于页面数据失败:', e)
  }
})
</script>

<style scoped>
.about-page {
  max-width: 900px;
  margin: 0 auto;
}

/* Hero 区域 */
.hero-section {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 16px;
  margin-bottom: 20px;
  overflow: hidden;
}

.hero-content {
  padding: 48px 32px;
  text-align: center;
}

.avatar-container {
  display: inline-block;
  margin-bottom: 20px;
}

.hero-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #f3f4f6;
  transition: transform 0.3s ease;
}

.hero-avatar:hover {
  transform: scale(1.05);
}

.hero-name {
  font-size: 28px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
}

.hero-bio {
  font-size: 15px;
  color: #6b7280;
  margin: 0 0 24px 0;
  line-height: 1.6;
}

.hero-social {
  display: flex;
  justify-content: center;
  gap: 10px;
}

.social-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  color: #4b5563;
  text-decoration: none;
  font-size: 13px;
  transition: all 0.2s ease;
}

.social-btn:hover {
  background: #f3f4f6;
  color: #1f2937;
}

/* 主内容区域 */
.main-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.content-card {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 16px;
  padding: 24px;
}

.card-header {
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f3f4f6;
}

.card-title {
  font-size: 17px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

/* 技能标签 */
.skills-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.skill-tag {
  position: relative;
  padding: 8px 16px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  color: #4b5563;
  font-size: 13px;
  cursor: default;
  transition: all 0.2s ease;
}

.skill-tag:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
}

.skill-tooltip {
  position: absolute;
  bottom: calc(100% + 6px);
  left: 50%;
  transform: translateX(-50%) scale(0.9);
  padding: 4px 10px;
  background: #374151;
  color: #ffffff;
  font-size: 12px;
  border-radius: 4px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: all 0.2s ease;
}

.skill-tooltip::after {
  content: '';
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  border: 4px solid transparent;
  border-top-color: #374151;
}

.skill-tag:hover .skill-tooltip {
  opacity: 1;
  transform: translateX(-50%) scale(1);
}

/* 个人经历 */
.experience-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.experience-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background: #f9fafb;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.experience-item:hover {
  background: #f3f4f6;
}

.experience-year {
  flex-shrink: 0;
  padding: 6px 12px;
  background: #374151;
  border-radius: 6px;
  color: #ffffff;
  font-size: 13px;
  font-weight: 500;
}

.experience-content {
  flex: 1;
  min-width: 0;
}

.experience-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 4px 0;
}

.experience-desc {
  font-size: 13px;
  color: #6b7280;
  margin: 0;
  line-height: 1.5;
}

.experience-details {
  max-height: 0;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.experience-details.show {
  max-height: 200px;
}

.experience-details p {
  font-size: 13px;
  color: #4b5563;
  margin: 8px 0 0 0;
  line-height: 1.6;
  padding-top: 8px;
  border-top: 1px solid #e5e7eb;
}

.experience-arrow {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  transition: transform 0.2s ease;
}

.experience-arrow.rotate {
  transform: rotate(180deg);
}

/* 关于博客内容 */
.blog-content {
  color: #4b5563;
  font-size: 14px;
  line-height: 1.8;
}

.blog-content :deep(h1) {
  color: #1f2937;
  font-size: 20px;
  margin: 20px 0 10px;
}

.blog-content :deep(h2) {
  color: #1f2937;
  font-size: 17px;
  margin: 16px 0 8px;
}

.blog-content :deep(h3) {
  color: #1f2937;
  font-size: 15px;
  margin: 12px 0 6px;
}

.blog-content :deep(a) {
  color: #2563eb;
  text-decoration: none;
}

.blog-content :deep(a:hover) {
  text-decoration: underline;
}

.blog-content :deep(code) {
  background: #f3f4f6;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
}

.blog-content :deep(strong) {
  color: #1f2937;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #9ca3af;
}

.empty-state p {
  margin: 0 0 6px 0;
  font-size: 14px;
}

.empty-hint {
  font-size: 12px;
  color: #d1d5db;
}

/* 响应式 */
@media (max-width: 768px) {
  .hero-content {
    padding: 32px 20px;
  }

  .hero-avatar {
    width: 90px;
    height: 90px;
  }

  .hero-name {
    font-size: 22px;
  }

  .content-card {
    padding: 18px;
  }

  .experience-item {
    flex-direction: column;
    gap: 10px;
  }

  .social-btn span {
    display: none;
  }

  .social-btn {
    padding: 10px;
  }
}
</style>
