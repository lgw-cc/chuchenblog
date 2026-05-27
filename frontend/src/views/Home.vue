<template>
  <MainLayout>
    <div class="home-container">
      <div class="hero-section">
        <div class="hero-content">
          <h1 class="hero-title fade-in-up">{{ homeSlogan || '人生如逆旅，我亦是行人' }}</h1>
          <p class="hero-subtitle fade-in-up" style="animation-delay: 0.3s;">记录技术，分享生活</p>
        </div>
        <div class="scroll-indicator fade-in-up" style="animation-delay: 0.6s;">
          <span class="scroll-text">向下滚动</span>
          <div class="scroll-arrow">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 5v14M19 12l-7 7-7-7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
        </div>
      </div>

      <div class="w-full px-4 sm:px-6 lg:px-12 relative">

        <!-- 侧边栏绝对定位：悬浮在页面的最左侧 -->
        <div class="hidden lg:block absolute left-0 top-0 w-72 h-screen overflow-y-auto sidebar-scroll">
          <div class="sticky top-24 space-y-6">
            <div class="flip-card mb-6">
              <div class="flip-card-inner" :class="{ flipped: isProfileFlipped }">
                <!-- 正面 -->
                <div class="flip-card-front glass-card">
                  <div class="text-center">
                    <div class="avatar mb-4 avatar-clickable" @click.stop="handleAvatarClick">
                      <img :src="adminProfile.avatar || defaultAvatar" alt="博主头像" class="w-32 h-32 rounded-full mx-auto" @error="handleImageError" >
                    </div>
                    <h3 class="font-bold text-xl text-white text-shadow">{{ adminProfile.nickname || '初尘' }}</h3>
                    <p class="text-gray-300 mt-2 text-shadow">{{ adminProfile.bio || '热爱技术，分享生活' }}</p>
                    <div class="mt-4 flex justify-center space-x-3">
                      <el-tooltip :content="adminProfile.github ? 'GitHub' : '暂未配置GitHub'" placement="bottom">
                        <a v-if="adminProfile.github" :href="adminProfile.github" target="_blank" class="social-icon">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
                        </a>
                        <span v-else class="social-icon disabled">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
                        </span>
                      </el-tooltip>
                      <el-tooltip :content="adminProfile.gitee ? 'Gitee' : '暂未配置Gitee'" placement="bottom">
                        <a v-if="adminProfile.gitee" :href="adminProfile.gitee" target="_blank" class="social-icon gitee">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M11.984 0A12 12 0 1 0 24 12 12.013 12.013 0 0 0 11.984 0zm5.152 16.808c-.153.274-.522.372-.796.219l-2.682-1.56a.49.49 0 0 0-.677.048l-3.414 3.95a.465.465 0 0 1-.775-.156l-1.894-4.405a.487.487 0 0 0-.376-.298l-4.71-.64a.463.463 0 0 1-.388-.696l2.467-4.06a.487.487 0 0 0 .005-.432L4.156 7.77a.463.463 0 0 1 .28-.776l4.71-.64a.487.487 0 0 0 .376-.298l1.894-4.405a.465.465 0 0 1 .775-.156l3.414 3.95a.49.49 0 0 0 .677.048l2.682-1.56a.463.463 0 0 1 .696.28l2.12 5.285a.463.463 0 0 1-.115.527l-3.18 3.18a.487.487 0 0 0-.082.596l1.47 3.074a.463.463 0 0 1-.258.62z"/></svg>
                        </a>
                        <span v-else class="social-icon gitee disabled">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M11.984 0A12 12 0 1 0 24 12 12.013 12.013 0 0 0 11.984 0zm5.152 16.808c-.153.274-.522.372-.796.219l-2.682-1.56a.49.49 0 0 0-.677.048l-3.414 3.95a.465.465 0 0 1-.775-.156l-1.894-4.405a.487.487 0 0 0-.376-.298l-4.71-.64a.463.463 0 0 1-.388-.696l2.467-4.06a.487.487 0 0 0 .005-.432L4.156 7.77a.463.463 0 0 1 .28-.776l4.71-.64a.487.487 0 0 0 .376-.298l1.894-4.405a.465.465 0 0 1 .775-.156l3.414 3.95a.49.49 0 0 0 .677.048l2.682-1.56a.463.463 0 0 1 .696.28l2.12 5.285a.463.463 0 0 1-.115.527l-3.18 3.18a.487.487 0 0 0-.082.596l1.47 3.074a.463.463 0 0 1-.258.62z"/></svg>
                        </span>
                      </el-tooltip>
                      <el-tooltip :content="adminProfile.email || '暂无邮箱'" placement="bottom">
                        <button class="social-icon email-icon" @click.stop="copyEmail">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/></svg>
                        </button>
                      </el-tooltip>
                    </div>
                  </div>
                </div>
                <!-- 背面 -->
                <div class="flip-card-back glass-card">
                  <MusicPlayer :songs="musicList" @click.stop="handleMusicCenterClick" />
                </div>
              </div>
            </div>

            <el-card class="glass-card">
              <template #header>
                <div class="flex justify-between items-center">
                  <span class="font-bold text-white text-shadow">标签云</span>
                </div>
              </template>
              <div class="tag-cloud">
                <el-tag v-for="tag in tagList" :key="tag" size="small" class="mr-2 mb-2 cursor-pointer tag-hover" effect="plain" @click="handleTagClick(tag)" >
                  {{ tag }}
                </el-tag>
                <span v-if="tagList.length === 0" class="no-tags">暂无标签</span>
              </div>
            </el-card>

            <el-card class="glass-card">
              <template #header>
                <div class="flex justify-between items-center">
                  <span class="font-bold text-white text-shadow">站点统计</span>
                </div>
              </template>
              <div class="site-stats">
                <div class="stat-item">
                  <span class="stat-value">{{ postStore.total || 0 }}</span>
                  <span class="stat-label">文章</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ tagList.length }}</span>
                  <span class="stat-label">标签</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ categories.length }}</span>
                  <span class="stat-label">分类</span>
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <!-- 文章区域：整体居中 -->
        <div class="article-content-area relative z-10 mb-12">
          <div class="article-inner">
            <div class="header">
              <h2>{{ selectedCategoryId ? categories.find(c => c.id === selectedCategoryId)?.name || '文章分类' : '最新文章' }}</h2>
            </div>

            <div v-loading="loading" class="article-list">
              <el-empty v-if="!loading && postStore.posts.length === 0" description="暂无文章" />
              <el-card v-for="post in postStore.posts" :key="post.id" class="article-card" shadow="hover" @click="goToDetail(post.id)" :style="{ backgroundImage: post.coverImage ? `url(${post.coverImage})` : 'none', backgroundSize: 'cover', backgroundPosition: 'center' }" >
                <div class="article-overlay">
                  <div class="article-header">
                    <div class="article-meta">
                      <el-tag v-if="post.categoryName" size="small" class="category-tag">{{ post.categoryName }}</el-tag>
                      <el-tag v-if="post.status === 1" type="success" size="small">已发布</el-tag>
                      <el-tag v-else type="info" size="small">草稿</el-tag>
                    </div>
                    <span class="read-time">{{ estimateReadTime(post.content) }} 分钟阅读</span>
                  </div>
                  <h3 class="article-title">{{ post.title || '无标题' }}</h3>
                  <p class="article-summary">{{ post.summary || post.content?.substring(0, 100) || '暂无内容' }}</p>
                  <div class="article-footer">
                    <span class="article-info">
                      <el-icon><View /></el-icon> {{ post.viewCount || post.views || 0 }}
                    </span>
                    <span class="article-info">
                      <el-icon><ChatLineSquare /></el-icon> {{ post.commentCount || 0 }}
                    </span>
                    <span class="article-info">
                      <el-icon><Calendar /></el-icon> {{ formatDate(post.createTime || post.createdAt) }}
                    </span>
                  </div>
                </div>
              </el-card>
            </div>

            <div v-if="postStore.posts.length > 0" class="pagination">
              <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]" :total="postStore.total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="handlePageChange" />
            </div>
          </div>
        </div>

        <!-- 右侧日历区域 -->
        <div class="hidden lg:block absolute right-0 top-0 w-72 h-screen overflow-y-auto sidebar-scroll">
          <div class="sticky top-24 space-y-6">
            <!-- 日历组件 -->
            <CalendarWidget />
          </div>
        </div>

      </div>
    </div>
    <!-- 回到顶部按钮 -->
    <BackToTop />
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, ChatLineSquare, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import MainLayout from '@/components/MainLayout.vue'
import BackToTop from '@/components/BackToTop.vue'
import MusicPlayer from '@/components/MusicPlayer.vue'
import CalendarWidget from '@/components/CalendarWidget.vue'
import { usePostStore } from '@/stores/post'
import { getSiteConfig } from '@/api/config'
import { getEnabledMusic } from '@/api/music'
import request from '@/utils/request'

const router = useRouter()
const postStore = usePostStore()
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const homeSlogan = ref('')
const adminProfile = ref({
  nickname: '',
  avatar: '',
  bio: '',
  github: '',
  gitee: '',
  email: '',
  tags: ''
})
const defaultAvatar = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=profile%20picture%20of%20a%20young%20blogger%20with%20glasses%2C%20friendly%20smile%2C%20professional%20looking&image_size=square'

const categories = ref([])
const selectedCategoryId = ref(null)

const tagList = ref([])
const isProfileFlipped = ref(false)
const musicList = ref([])

async function fetchTags() {
  try {
    const response = await request.get('/profile')
    if (response.data && response.data.tags) {
      tagList.value = Array.isArray(response.data.tags) ? response.data.tags : response.data.tags.split(',').map(t => t.trim()).filter(t => t)
    }
  } catch (error) {
    console.error('【Home.vue】标签数据获取失败:', error.message)
    tagList.value = ['Vue', 'Java', 'Spring Boot', '前端开发', '后端开发', 'DevOps']
  }
}

async function fetchCategories() {
  try {
    const response = await request.get('/categories')
    if (response.data) {
      categories.value = response.data
    }
  } catch (error) {
    console.error('【Home.vue】分类数据获取失败:', error.message)
    categories.value = [
      { id: 1, name: '前端开发', articleCount: 0 },
      { id: 2, name: '后端开发', articleCount: 0 },
      { id: 3, name: 'DevOps', articleCount: 0 },
      { id: 4, name: 'Life', articleCount: 0 },
      { id: 5, name: 'Others', articleCount: 0 }
    ]
  }
}

async function fetchHomeSlogan() {
  try {
    const response = await getSiteConfig('home_slogan')
    if (response.data && response.data.configValue) {
      homeSlogan.value = response.data.configValue
    }
  } catch (error) {
    console.error('【Home.vue】首页标语获取失败:', error.message)
  }
}

async function fetchAdminProfile() {
  try {
    const response = await request.get('/config/admin/profile')
    if (response.data) {
      adminProfile.value = { ...adminProfile.value, ...response.data }
    }
  } catch (error) {
    console.error('【Home.vue】管理员信息获取失败:', error.message)
  }
}

async function fetchPosts() {
  loading.value = true
  try {
    if (selectedCategoryId.value) {
      const response = await request.get(`/categories/${selectedCategoryId.value}/posts`)
      if (response.data) {
        postStore.posts = response.data
        postStore.total = response.data.length
      }
    } else {
      await postStore.fetchPosts(pageNum.value, pageSize.value, 1)
    }
  } catch (error) {
    console.error('【Home.vue】文章列表获取失败:', error.message)
  } finally {
    loading.value = false
  }
}

async function fetchMusic() {
  try {
    const response = await getEnabledMusic()
    if (response.data) {
      musicList.value = response.data
    }
  } catch (error) {
    console.error('【Home.vue】音乐列表获取失败:', error.message)
  }
}

function handleTagClick(tag) {
  // 标签点击处理
}

function goToDetail(id) {
  router.push(`/post/${id}`)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

function handleImageError(event) {
  event.target.src = defaultAvatar
}

function handleAvatarClick() {
  isProfileFlipped.value = !isProfileFlipped.value
}

function copyEmail() {
  if (adminProfile.value.email) {
    navigator.clipboard.writeText(adminProfile.value.email).then(() => {
      ElMessage.success('邮箱已复制到剪贴板')
    }).catch(() => {
      ElMessage.error('复制失败，请手动复制')
    })
  }
}

function handleMusicCenterClick(event) {
  // 只有点击音乐播放器中央区域（唱片区域）才触发翻转
  const rect = event.currentTarget.getBoundingClientRect()
  const centerX = rect.left + rect.width / 2
  const centerY = rect.top + rect.height / 2
  const distance = Math.sqrt(
    Math.pow(event.clientX - centerX, 2) + Math.pow(event.clientY - centerY, 2)
  )
  // 只有点击距离中心100px范围内才触发翻转
  if (distance < 100) {
    isProfileFlipped.value = !isProfileFlipped.value
  }
}

function estimateReadTime(content) {
  if (!content) return 1
  const wordsPerMinute = 200
  const words = content.split(/\s+/).length
  return Math.max(1, Math.ceil(words / wordsPerMinute))
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  fetchPosts()
}

function handlePageChange(page) {
  pageNum.value = page
  fetchPosts()
}

onMounted(() => {
  fetchHomeSlogan()
  fetchAdminProfile()
  fetchCategories()
  fetchTags()
  fetchPosts()
  fetchMusic()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Ma+Shan+Zheng&display=swap');

.home-container {
  min-height: 100vh;
  background-color: transparent;
  margin-top: -80px;
  padding-top: 0;
  padding-bottom: 60px;
}

.social-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  color: rgba(255, 255, 255, 0.7);
  transition: all 0.3s ease;
  border: none;
  cursor: pointer;
  padding: 0;
}

.social-icon:hover {
  background: rgba(102, 126, 234, 0.5);
  color: #fff;
  transform: translateY(-2px);
}

.social-icon.gitee {
  color: #c71d23;
}

.social-icon.gitee:hover {
  background: rgba(199, 29, 35, 0.5);
  color: #fff;
}

.social-icon.email-icon:hover {
  background: rgba(16, 185, 129, 0.5);
  color: #fff;
}

.social-icon.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.social-icon.disabled:hover {
  transform: none;
  background: rgba(255, 255, 255, 0.1);
}

.hero-section {
  position: relative;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
  padding: 80px 20px;
  overflow: hidden;
  text-align: center;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-color: transparent;
  margin-bottom: 0;
}

.hero-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 0;
}

.hero-background::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.2), rgba(0, 0, 0, 0.4));
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
}

.hero-title {
  font-family: 'Ma Shan Zheng', 'ZCOOL XiaoWei', 'STKaiti', 'KaiTi', 'FangSong', STFangsong, serif;
  font-size: 3.5rem;
  font-weight: 400;
  color: #ffffff;
  line-height: 1.4;
  letter-spacing: 12px;
  text-shadow: 2px 2px 12px rgba(0, 0, 0, 0.8);
  margin: 0 0 24px 0;
  animation: fadeInUp 1.2s ease-out forwards;
  opacity: 0;
}

.hero-subtitle {
  font-family: 'Ma Shan Zheng', 'ZCOOL XiaoWei', 'STKaiti', 'KaiTi', 'FangSong', STFangsong, serif;
  font-size: 1.2rem;
  color: #ffffff;
  text-shadow: 1px 1px 4px rgba(0, 0, 0, 0.8);
  margin: 0;
}

@keyframes fadeInUp {
  0% {
    opacity: 0;
    transform: translateY(40px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in-up {
  animation: fadeInUp 1.2s ease-out forwards;
  opacity: 0;
}

@keyframes breathe {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.8;
  }
}

.breathe {
  animation: breathe 3s infinite ease-in-out;
}

.scroll-indicator {
  position: absolute;
  bottom: 60px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  opacity: 0;
}

.scroll-text {
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
  letter-spacing: 2px;
}

.scroll-arrow {
  color: rgba(255, 255, 255, 0.6);
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-8px);
  }
  60% {
    transform: translateY(-4px);
  }
}

@media (max-width: 768px) {
  .home-container {
    margin-top: -60px;
    padding-top: 0;
    padding-bottom: 60px;
    /* 移除移动端独立背景，使用 App.vue 的全局背景 */
    background: transparent;
  }

  .hero-section {
    padding: 40px 15px;
    min-height: 100vh;
    margin-bottom: 0;
    background: none;
  }

  .hero-title {
    font-size: 2rem;
    letter-spacing: 4px;
    line-height: 1.4;
  }

  .hero-subtitle {
    font-size: 1rem;
  }
  
  /* 移动端文章卡片优化 */
  .article-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .article-card {
    width: 100%;
    max-width: none;
    min-height: 200px;
    border-radius: 16px !important;
    border: 1px solid var(--border-color) !important;
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.3) !important;
    overflow: hidden;
  }

  .article-overlay {
    padding: 20px;
    background: var(--glass-bg);
    backdrop-filter: var(--glass-blur);
  }
  
  .article-header {
    margin-bottom: 12px;
  }
  
  .article-title {
    font-size: 18px;
    font-weight: 600;
    line-height: 1.4;
  }
  
  .article-summary {
    font-size: 14px;
    line-height: 1.7;
    -webkit-line-clamp: 3;
    line-clamp: 3;
    color: rgba(255, 255, 255, 0.85);
  }
  
  /* 移动端文章元数据缩小 */
  .article-footer {
    font-size: 12px;
    gap: 15px;
    color: #888;
    text-shadow: none;
    margin-top: 12px;
  }
  
  .article-info {
    opacity: 0.8;
  }
  
  .article-info svg {
    width: 12px;
    height: 12px;
  }
  
  .header h2 {
    font-size: 20px;
    font-weight: 600;
  }
  
  .pagination {
    justify-content: center;
    padding: 16px 0;
  }
  
  /* 隐藏侧边栏 */
  .hidden.lg\\:block {
    display: none !important;
  }

  /* 移动端文章区域居中 */
  .article-content-area {
    margin-left: 0;
    margin-right: 0;
    justify-content: center;
  }

  /* 调整内容区域 */
  .w-full.px-4.sm\\:px-6.lg\\:px-12 {
    padding-left: 15px;
    padding-right: 15px;
  }
}

@media (max-width: 480px) {
  .home-container {
    padding-top: 0;
  }

  .hero-section {
    padding: 30px 12px;
    min-height: 100vh;
  }

  .hero-title {
    font-size: 1.7rem;
    letter-spacing: 3px;
  }

  .hero-subtitle {
    font-size: 0.95rem;
  }

  /* 小屏移动端文章区域居中 */
  .article-content-area {
    margin-left: 0;
    margin-right: 0;
    justify-content: center;
  }

  .article-card {
    min-height: 180px;
  }

  .article-overlay {
    padding: 16px;
  }

  .article-title {
    font-size: 16px;
  }

  .article-summary {
    font-size: 13px;
    line-height: 1.7;
  }

  .article-footer {
    font-size: 11px;
    gap: 12px;
  }

  .tag-cloud {
    gap: 8px;
  }
  
  .w-full.px-4.sm\\:px-6.lg\\:px-12 {
    padding-left: 12px;
    padding-right: 12px;
  }
}

.header {
  margin-bottom: 32px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
  padding-top: 20px;
}

.header h2 {
  margin: 0;
  color: #ffffff;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
  font-size: 24px;
  font-weight: 600;
}

/* 文章区域整体居中 */
.article-content-area {
  display: flex;
  justify-content: center;
  margin-left: 280px; /* 为左侧侧边栏留出空间 */
  margin-right: 280px; /* 为右侧侧边栏留出空间 */
}

.article-inner {
  width: 100%;
  max-width: 720px;
}

.article-list {
  display: grid;
  gap: 24px;
  margin-bottom: 40px;
}

.article-card {
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  background-color: transparent !important;
  box-shadow: none !important;
  border: 1px solid var(--border-color) !important;
  padding: 0 !important;
  border-radius: 16px;
  overflow: hidden;
  min-height: 200px;
  width: 100%;
  max-width: none;
}

.article-overlay {
  background-color: var(--glass-bg);
  padding: 24px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.article-card:hover {
  transform: translateY(-4px);
  border-color: rgba(255, 255, 255, 0.5) !important;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4) !important;
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.article-meta {
  display: flex;
  gap: 8px;
  align-items: center;
}

.category-tag {
  background-color: rgba(102, 126, 234, 0.3) !important;
  border: 1px solid rgba(102, 126, 234, 0.5) !important;
  color: #fff !important;
}

.read-time {
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
}

.article-title {
  margin: 0;
  color: #ffffff;
  font-size: 20px;
  font-weight: 600;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
  line-height: 1.4;
}

.article-summary {
  color: #f0f0f0;
  margin: 16px 0;
  line-height: 1.7;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
  font-size: 15px;
}

.article-footer {
  display: flex;
  gap: 20px;
  margin-top: auto;
  padding-top: 16px;
  color: #e0e0e0;
  font-size: 14px;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.article-info {
  display: flex;
  align-items: center;
  gap: 5px;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: flex-end;
  margin-bottom: 40px;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 16px;
  margin-bottom: 24px;
}

.tag-hover:hover {
  transform: scale(1.08);
  background-color: rgba(102, 126, 234, 0.4) !important;
}

.no-tags {
  color: #9ca3af;
  font-size: 14px;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

.site-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  text-align: center;
}

.sidebar-scroll::-webkit-scrollbar {
  width: 0;
  background: transparent;
}

.sidebar-scroll {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

.glass-card {
  background-color: var(--bg-card) !important;
  backdrop-filter: var(--glass-blur);
  border-radius: 16px !important;
  border: 1px solid var(--border-color) !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2) !important;
  padding: 24px !important;
  margin-bottom: 20px !important;
  box-sizing: border-box;
}

.flip-card {
  perspective: 1000px;
  cursor: default;
  height: 420px;
}

.avatar-clickable {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.avatar-clickable:hover {
  transform: scale(1.05);
}

.flip-card:hover .flip-card-inner:not(.flipped) {
  /* 移除 hover 动画，只有点击才触发翻转 */
}

@keyframes flip-wobble {
  0%, 100% { transform: rotateY(0deg); }
  50% { transform: rotateY(15deg); }
}

.flip-card-inner {
  position: relative;
  width: 100%;
  height: 100%;
  transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  transform-style: preserve-3d;
}

.flip-card-inner.flipped {
  transform: rotateY(180deg);
}

.flip-card-front,
.flip-card-back {
  backface-visibility: hidden;
  -webkit-backface-visibility: hidden;
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  box-sizing: border-box;
  overflow: hidden;
}

.flip-card-back {
  transform: rotateY(180deg);
  display: flex;
  flex-direction: column;
}

.back-info {
  text-align: left;
  padding: 0 10px;
}

.back-info p {
  margin: 8px 0;
  font-size: 13px;
}

:deep(.flip-card-back .music-player) {
  height: 100%;
  justify-content: center;
}

.text-shadow {
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

:deep(.el-card:not(.glass-card)) {
  background-color: transparent !important;
  box-shadow: none !important;
  border: none !important;
}

:deep(.glass-card .el-card__header) {
  background-color: transparent !important;
  border-bottom: none !important;
  padding: 0 0 10px 0 !important;
}

:deep(.glass-card .el-button) {
  border-color: rgba(255, 255, 255, 0.5) !important;
  color: #ffffff !important;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

:deep(.glass-card .el-button:hover) {
  border-color: rgba(255, 255, 255, 0.8) !important;
  background-color: rgba(255, 255, 255, 0.1) !important;
}

:deep(.glass-card .el-tag) {
  background-color: var(--bg-primary) !important;
  border: 1px solid var(--border-color) !important;
  color: var(--text-primary) !important;
}

:deep(.el-empty__description) {
  color: #ffffff !important;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

:deep(.el-pagination__item) {
  background-color: var(--bg-primary) !important;
  border: none !important;
  color: var(--text-primary) !important;
}

:deep(.el-pagination__item:hover) {
  background-color: var(--bg-hover) !important;
}

:deep(.el-pagination__item.active) {
  background-color: var(--accent) !important;
  color: #fff !important;
}

:deep(.el-pagination__prev),
:deep(.el-pagination__next) {
  background-color: var(--bg-primary) !important;
  border: none !important;
  color: var(--text-primary) !important;
}

:deep(.el-pagination__prev:hover),
:deep(.el-pagination__next:hover) {
  background-color: var(--bg-hover) !important;
}

:deep(.el-tag:not(.glass-card .el-tag)) {
  background-color: var(--bg-primary) !important;
  border: none !important;
  color: var(--text-primary) !important;
}
</style>
