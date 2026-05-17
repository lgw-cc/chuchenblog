<template>
  <MainLayout>
    <div class="about-page">
      <div class="about-card">
        <div class="avatar-section">
          <img :src="avatar || defaultAvatar" alt="博主头像" class="avatar" @error="handleAvatarError" />
        </div>
        <div class="content-section" v-html="renderedContent"></div>
        <div v-if="!content" class="placeholder">
          <p>关于页面内容尚未配置</p>
          <p class="placeholder-hint">请在后台管理 → 系统设置中配置 about_content</p>
        </div>
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import MainLayout from '@/components/MainLayout.vue'
import request from '@/utils/request'

const content = ref('')
const avatar = ref('')
const defaultAvatar = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=profile%20picture%20of%20a%20young%20blogger%20with%20glasses%2C%20friendly%20smile%2C%20professional%20looking&image_size=square'

const renderedContent = computed(() => {
  if (!content.value) return ''
  let html = content.value
  // 简单 Markdown 转 HTML
  html = html.replace(/^### (.+)$/gm, '<h3>$1</h3>')
  html = html.replace(/^## (.+)$/gm, '<h2>$1</h2>')
  html = html.replace(/^# (.+)$/gm, '<h1>$1</h1>')
  html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  html = html.replace(/\*(.+?)\*/g, '<em>$1</em>')
  html = html.replace(/`(.+?)`/g, '<code>$1</code>')
  html = html.replace(/\[(.+?)\]\((.+?)\)/g, '<a href="$2" target="_blank">$1</a>')
  html = html.replace(/\n/g, '<br>')
  return html
})

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

onMounted(async () => {
  try {
    const [contentRes, avatarRes] = await Promise.all([
      request.get('/config/site/about_content'),
      request.get('/config/site/about_avatar')
    ])
    content.value = contentRes.data || ''
    avatar.value = avatarRes.data || ''
  } catch (e) {
    console.error('获取关于页面数据失败:', e)
  }
})
</script>

<style scoped>
.about-page {
  max-width: 700px;
  margin: 0 auto;
}

.about-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 16px;
  padding: 40px;
}

.avatar-section {
  text-align: center;
  margin-bottom: 30px;
}

.avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.content-section {
  color: rgba(255, 255, 255, 0.85);
  font-size: 16px;
  line-height: 1.8;
}

.content-section :deep(h1) {
  color: #fff;
  font-size: 24px;
  margin: 20px 0 12px;
}

.content-section :deep(h2) {
  color: #fff;
  font-size: 20px;
  margin: 18px 0 10px;
}

.content-section :deep(h3) {
  color: #fff;
  font-size: 17px;
  margin: 14px 0 8px;
}

.content-section :deep(a) {
  color: #10b981;
  text-decoration: none;
}

.content-section :deep(a:hover) {
  text-decoration: underline;
}

.content-section :deep(code) {
  background: rgba(255, 255, 255, 0.1);
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 14px;
}

.placeholder {
  text-align: center;
  color: rgba(255, 255, 255, 0.4);
  padding: 40px 0;
}

.placeholder-hint {
  font-size: 13px;
  margin-top: 8px;
}

@media (max-width: 640px) {
  .about-card {
    padding: 24px 20px;
  }
}
</style>
