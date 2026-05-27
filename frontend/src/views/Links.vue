<template>
  <MainLayout>
    <div class="links-page">
      <!-- 友情链接整体卡片 -->
      <div class="friends-hero-card" v-if="approvedLinks.length > 0">
        <!-- 页面标题区域 -->
        <div class="page-header">
          <div class="flink-banners">
            <div class="flink-banners-subtitle">友情链接</div>
            <div class="flink-banners-title">与数百名博主无限进步</div>
          </div>
          <div class="banner-button-group">
            <a class="banner-button" @click="scrollToApply">
              <svg class="banner-button-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"></path>
                <path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"></path>
              </svg>
              <span class="banner-button-text">申请友链</span>
            </a>
          </div>
        </div>

        <!-- 滚动友链区域 -->
        <div class="friends-scroll-section">
        <!-- 第一行：从左到右滚动 -->
        <div class="tags-group-wrapper">
          <div class="tags-group-scroll scroll-left">
            <div
              v-for="(link, index) in approvedLinks"
              :key="'row1-' + link.id"
              class="tags-group-icon-pair"
              :style="{ '--size': getAvatarSize(index, 0) + 'px' }"
            >
              <a
                class="tags-group-icon"
                :href="link.siteUrl"
                target="_blank"
                :title="link.siteName"
              >
                <img
                  :src="getAvatarUrl(link)"
                  :alt="link.siteName"
                  @error="(e) => handleAvatarError(e, link)"
                >
              </a>
            </div>
            <!-- 重复一份用于无缝滚动 -->
            <div
              v-for="(link, index) in approvedLinks"
              :key="'row1-dup-' + link.id"
              class="tags-group-icon-pair"
              :style="{ '--size': getAvatarSize(index, 0) + 'px' }"
            >
              <a
                class="tags-group-icon"
                :href="link.siteUrl"
                target="_blank"
                :title="link.siteName"
              >
                <img
                  :src="getAvatarUrl(link)"
                  :alt="link.siteName"
                  @error="(e) => handleAvatarError(e, link)"
                >
              </a>
            </div>
          </div>
        </div>
        <!-- 第二行：从右到左滚动 -->
        <div class="tags-group-wrapper">
          <div class="tags-group-scroll scroll-right">
            <div
              v-for="(link, index) in approvedLinks"
              :key="'row2-' + link.id"
              class="tags-group-icon-pair"
              :style="{ '--size': getAvatarSize(index, 1) + 'px' }"
            >
              <a
                class="tags-group-icon"
                :href="link.siteUrl"
                target="_blank"
                :title="link.siteName"
              >
                <img
                  :src="getAvatarUrl(link)"
                  :alt="link.siteName"
                  @error="(e) => handleAvatarError(e, link)"
                >
              </a>
            </div>
            <!-- 重复一份用于无缝滚动 -->
            <div
              v-for="(link, index) in approvedLinks"
              :key="'row2-dup-' + link.id"
              class="tags-group-icon-pair"
              :style="{ '--size': getAvatarSize(index, 1) + 'px' }"
            >
              <a
                class="tags-group-icon"
                :href="link.siteUrl"
                target="_blank"
                :title="link.siteName"
              >
                <img
                  :src="getAvatarUrl(link)"
                  :alt="link.siteName"
                  @error="(e) => handleAvatarError(e, link)"
                >
              </a>
            </div>
          </div>
        </div>
      </div>
      </div>

      <!-- 推荐博客区域 -->
      <div class="section" v-if="recommendedLinks.length > 0">
        <h2 class="section-title">推荐博客({{ recommendedLinks.length }})</h2>
        <div class="flexcard-flink-list">
          <a
            v-for="link in recommendedLinks"
            :key="link.id"
            class="flink-list-card cf-friends-link"
            :href="link.siteUrl"
            target="_blank"
          >
            <div class="wrapper cover">
              <img
                class="cover"
                :src="getSiteScreenshot(link.siteUrl)"
                :alt="link.siteName"
                @error="(e) => handleScreenshotError(e, link)"
              >
            </div>
            <div class="info">
              <img
                class="flink-avatar"
                :src="getAvatarUrl(link)"
                :alt="link.siteName"
                @error="(e) => handleAvatarError(e, link)"
              >
              <span class="flink-sitename cf-friends-name">{{ link.siteName }}</span>
            </div>
          </a>
        </div>
      </div>

      <!-- 小伙伴列表 -->
      <div class="section" v-if="approvedLinks.length > 0">
        <h2 class="section-title">小伙伴({{ approvedLinks.length }})</h2>
        <div class="flink-desc">那些人，那些事</div>
        <div class="anzhiyu-flink-list">
          <div
            v-for="(link, index) in approvedLinks"
            :key="link.id"
            class="flink-list-item"
          >
            <span v-if="link.tag" class="site-card-tag" :class="link.tagType || ''">{{ link.tag }}</span>
            <a
              class="flink-item-link"
              :href="link.siteUrl"
              target="_blank"
              :title="link.siteName"
            >
              <img
                class="flink-avatar"
                :src="getAvatarUrl(link)"
                :alt="link.siteName"
                @error="(e) => handleAvatarError(e, link)"
              >
              <div class="flink-item-info">
                <div class="flink-item-name cf-friends-name">{{ link.siteName }}</div>
                <div class="flink-item-desc" :title="link.siteDescript">{{ link.siteDescript }}</div>
              </div>
            </a>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="approvedLinks.length === 0" class="empty-state">
        <div class="empty-icon">📝</div>
        <p class="empty-text">暂无友人博客</p>
        <p class="empty-hint">成为第一个添加友链的人吧！</p>
      </div>

      <!-- 免责声明 -->
      <div class="section disclaimer-section">
        <details class="folding-tag">
          <summary>📜 免责声明</summary>
          <div class="content">
            <p>本博客遵守中华人民共和国相关法律，本页内容仅作为方便学习而产生的快速链接的链接方式。对与友情链接中存在的链接、好文推荐、链接等均为其他网站，我本人能力有限，无法逐个甄别每篇文章的每个字，并无法获知是否在收录后原作者是否对链接增加了违反法律甚至其他破坏用户计算机等行为。</p>
            <p>因为部分友链网站甚至没有做备案，域名并未做实名认证等，所以友链网站均可能存在风险。请你须知，所以在力所能及的情况下，我会包括但不限于针对收录的博客中的绝大多数内容通过标题来鉴别是否存在有风险的内容。</p>
            <p>如果你发现其中包含违反中华人民共和国法律的内容，请及时联系和举报，该友链会被拉黑。</p>
          </div>
        </details>
      </div>

      <!-- 我的友链格式说明 -->
      <div class="section mylink-section">
        <h2 class="section-title">我的友链</h2>
        <div class="tabs">
          <div class="tab-buttons">
            <button
              v-for="(tab, index) in tabs"
              :key="index"
              class="tab-button"
              :class="{ active: activeTab === index }"
              @click="activeTab = index"
            >
              {{ tab.name }}
            </button>
          </div>
          <div class="tab-content">
            <pre><code>{{ tabs[activeTab].content }}</code></pre>
          </div>
        </div>
      </div>

      <!-- 申请友链区域 -->
      <div class="apply-section" ref="applySection">
        <h2 class="section-title">友情链接申请</h2>

        <!-- 加入本站友链须知 -->
        <details class="folding-tag">
          <summary>✅ 加入本站友链须知</summary>
          <div class="content">
            <h3>本站添加的友链要求</h3>
            <ol>
              <li>能够正常访问</li>
              <li>含本站友链</li>
              <li>网站类型为<strong>个人博客</strong></li>
            </ol>

            <h3>你提交的信息有可能被修改</h3>
            <p>如果有修改，我会将修改内容进行告知：</p>
            <ol>
              <li>为了友链相关页面和组件的统一性和美观性，可能会对你的昵称进行缩短处理。例如昵称包含"博客"等内容或形式将被简化</li>
              <li>为了图片加载速度和内容安全性考虑，头像实际展示图片均使用博客自己图床，所以无法收到贵站自己的头像更新</li>
              <li>为了保证友链链接要求为博客主页链接，而不是个人主页链接</li>
            </ol>
          </div>
        </details>

        <!-- 我的站点信息 -->
        <div class="my-site-info">
          <h3>📋 提交友链信息</h3>
          <p>为了避免图床问题，建议你将头像存储到贵站图床。</p>
          <div class="site-info-grid">
            <div class="site-info-item">
              <span class="info-label">我的名称</span>
              <code class="info-value">{{ siteInfo.name }}</code>
            </div>
            <div class="site-info-item">
              <span class="info-label">网站地址</span>
              <code class="info-value">{{ siteInfo.url }}</code>
            </div>
            <div class="site-info-item">
              <span class="info-label">描述</span>
              <code class="info-value">{{ siteInfo.description }}</code>
            </div>
            <div class="site-info-item">
              <span class="info-label">头像</span>
              <code class="info-value">{{ siteInfo.avatar }}</code>
            </div>
          </div>

          <p class="format-hint">参照以下格式留言即可：</p>
          <pre class="format-example"><code>昵称（请勿包含博客等字样）：
网站地址（要求博客地址，请勿提交个人主页）：
头像图片（请提供尽可能清晰的图片）：
描述：
站点截图（可选）：</code></pre>

          <div class="format-example-block">
            <p><strong>示例：</strong></p>
            <pre><code>昵称：初尘
网站地址：https://chuchenblog.cn/
头像图片：https://chuchenblog.cn/logo.jpg
描述：一个热爱技术的开发者
站点截图：https://image.thum.io/get/https://chuchenblog.cn</code></pre>
          </div>
        </div>

        <!-- 申请表单 -->
        <div class="apply-form-card">
          <h3>✉️ 友情链接申请</h3>
          <p class="form-tip">申请后在我不忙的时候会统一添加，即使不通过也会给予邮件回复。</p>

          <el-form
            :model="form"
            :rules="rules"
            ref="formRef"
            class="apply-form"
          >
            <div class="form-group">
              <label class="form-label">昵称（请勿包含博客等字样）</label>
              <el-input
                v-model="form.siteName"
                placeholder="请输入您的昵称"
              />
            </div>

            <div class="form-group">
              <label class="form-label">网站地址（要求博客地址，请勿提交个人主页）</label>
              <el-input
                v-model="form.siteUrl"
                placeholder="请输入您的博客地址"
              />
            </div>

            <div class="form-group">
              <label class="form-label">头像图片（请提供尽可能清晰的图片）</label>
              <el-input
                v-model="form.avatarUrl"
                placeholder="请输入头像链接"
              />
            </div>

            <div class="form-group">
              <label class="form-label">描述</label>
              <el-input
                v-model="form.siteDescript"
                placeholder="请输入站点描述"
                type="textarea"
                :rows="2"
              />
            </div>

            <div class="form-group">
              <label class="form-label">站点截图（可选）</label>
              <el-input
                v-model="form.siteScreenshot"
                placeholder="请输入站点截图链接，可使用 https://image.thum.io/get/你的域名"
              />
              <p class="field-hint">建议使用 <code>https://image.thum.io/get/你的域名</code> 获取站点预览图</p>
            </div>

            <!-- 勾选条件 -->
            <div class="checkbox-group">
              <p class="checkbox-hint">请<strong>勾选</strong>你符合的条件：</p>
              <div class="checkbox-list">
                <label class="checkbox-item">
                  <input type="checkbox" v-model="conditions.addedLink" @change="checkForm">
                  我已添加 <b>{{ siteInfo.name }}</b> 博客的友情链接
                </label>
                <label class="checkbox-item">
                  <input type="checkbox" v-model="conditions.isPersonal" @change="checkForm">
                  我的链接主体为 <b>个人</b>，网站类型为 <b>博客</b>
                </label>
                <label class="checkbox-item">
                  <input type="checkbox" v-model="conditions.canAccess" @change="checkForm">
                  我的网站现在可以在中国大陆区域正常访问
                </label>
                <label class="checkbox-item">
                  <input type="checkbox" v-model="conditions.legal" @change="checkForm">
                  网站内容符合中国大陆法律法规
                </label>
                <label class="checkbox-item">
                  <input type="checkbox" v-model="conditions.fastLoad" @change="checkForm">
                  我的网站可以在1分钟内加载完成首屏
                </label>
              </div>
            </div>

            <el-form-item>
              <el-button
                type="primary"
                @click="handleSubmit"
                :loading="loading"
                :disabled="!allConditionsMet"
                class="submit-btn"
              >
                {{ loading ? '提交中...' : '提交申请' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import MainLayout from '@/components/MainLayout.vue'
import request from '@/utils/request'

const form = ref({
  siteName: '',
  siteDescript: '',
  siteUrl: '',
  avatarUrl: '',
  siteScreenshot: ''
})

const conditions = ref({
  addedLink: false,
  isPersonal: false,
  canAccess: false,
  legal: false,
  fastLoad: false
})

const allConditionsMet = computed(() => {
  return Object.values(conditions.value).every(v => v)
})

const rules = {
  siteName: [
    { required: true, message: '请输入站点名称', trigger: 'blur' },
    { max: 20, message: '站点名称不能超过20个字符', trigger: 'blur' }
  ],
  siteDescript: [
    { required: true, message: '请输入站点描述', trigger: 'blur' },
    { max: 50, message: '站点描述不能超过50个字符', trigger: 'blur' }
  ],
  siteUrl: [
    { required: true, message: '请输入站点链接', trigger: 'blur' },
    { type: 'url', message: '请输入有效的URL地址', trigger: 'blur' }
  ]
}

const formRef = ref(null)
const loading = ref(false)
const allLinks = ref([])
const applySection = ref(null)
const activeTab = ref(0)

const siteInfo = ref({
  name: '初尘',
  url: 'https://chuchenblog.cn/',
  description: '一个热爱技术的开发者',
  avatar: '/logo.jpg'
})

const tabs = ref([
  {
    name: 'butterfly',
    content: `- name: 初尘
  link: https://chuchenblog.cn/
  avatar: /logo.jpg
  descr: 一个热爱技术的开发者`
  },
  {
    name: 'Volantis',
    content: `{
  "title": "初尘",
  "avatar": "/logo.jpg",
  "url": "https://chuchenblog.cn/",
  "description": "一个热爱技术的开发者",
  "keywords": "初尘, 个人博客"
}`
  },
  {
    name: 'HTML',
    content: `<a href="https://chuchenblog.cn/" rel="external nofollow">初尘-一个热爱技术的开发者</a>`
  }
])

const approvedLinks = computed(() => {
  return allLinks.value.filter(link => link.status === 1)
})

const recommendedLinks = computed(() => {
  return approvedLinks.value.filter(link => link.isRecommended)
})

const extractDomain = (url) => {
  if (!url) return ''
  try {
    const urlObj = new URL(url)
    let domain = urlObj.hostname
    if (domain.startsWith('www.')) {
      domain = domain.slice(4)
    }
    return domain
  } catch {
    const match = url.match(/^(?:https?:\/\/)?(?:www\.)?([^\/:\?#]+)/)
    return match ? match[1] : ''
  }
}

const getFaviconUrl = (url) => {
  const domain = extractDomain(url)
  if (!domain) return ''
  return `https://${domain}/favicon.ico`
}

const getAvatarUrl = (link) => {
  const faviconUrl = getFaviconUrl(link.siteUrl)
  return faviconUrl || link.avatarUrl || '/logo.jpg'
}

// 头像大小数组，实现大小不一的效果
const avatarSizes = [64, 80, 56, 72, 60, 84, 68, 76, 52, 88]
const getAvatarSize = (index, row) => {
  // 根据索引和行号返回不同的大小
  const idx = (index + row * 3) % avatarSizes.length
  return avatarSizes[idx]
}

const getSiteScreenshot = (url) => {
  const domain = extractDomain(url)
  if (!domain) return '/logo.jpg'
  return `https://image.thum.io/get/width/400/crop/200/https://${domain}`
}

const handleAvatarError = (event, link) => {
  const target = event.target
  const domain = extractDomain(link.siteUrl)
  if (target.src.includes(domain + '/favicon.ico')) {
    if (link.avatarUrl) {
      target.src = link.avatarUrl
    } else {
      target.src = '/logo.jpg'
    }
  } else if (target.src !== '/logo.jpg') {
    target.src = '/logo.jpg'
  }
}

const handleScreenshotError = (event, link) => {
  const target = event.target
  if (target.src !== '/logo.jpg') {
    target.src = '/logo.jpg'
  }
}

const scrollToApply = () => {
  applySection.value?.scrollIntoView({ behavior: 'smooth' })
}

const randomVisit = () => {
  if (approvedLinks.value.length === 0) {
    ElMessage.warning('暂无友链可访问')
    return
  }
  const randomIndex = Math.floor(Math.random() * approvedLinks.value.length)
  const link = approvedLinks.value[randomIndex]
  window.open(link.siteUrl, '_blank')
}

const checkForm = () => {
  // 检查表单条件
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    loading.value = true

    const response = await request.post('/friend-links', {
      siteName: form.value.siteName,
      siteDescript: form.value.siteDescript,
      siteUrl: form.value.siteUrl,
      avatarUrl: form.value.avatarUrl || null,
      siteScreenshot: form.value.siteScreenshot || null,
      status: 0
    })

    if (response.code === 200) {
      ElMessage.success('申请提交成功！等待审核')
      form.value = {
        siteName: '',
        siteDescript: '',
        siteUrl: '',
        avatarUrl: '',
        siteScreenshot: ''
      }
      conditions.value = {
        addedLink: false,
        isPersonal: false,
        canAccess: false,
        legal: false,
        fastLoad: false
      }
    } else {
      ElMessage.error(response.message || '提交失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '提交失败')
  } finally {
    loading.value = false
  }
}

const loadLinks = async () => {
  try {
    const response = await request.get('/friend-links')
    if (response.data) {
      allLinks.value = response.data.map(link => ({
        ...link,
        status: parseInt(link.status) || 0
      }))
    }
  } catch (error) {
    console.error('加载友链失败:', error)
  }
}

onMounted(() => {
  loadLinks()
})
</script>

<style scoped>
.links-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px;
}

/* 页面标题区域 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0;
  padding: 0 0 32px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.flink-banners {
  flex: 1;
}

.flink-banners-subtitle {
  font-size: 14px;
  color: #9ca3af;
  font-weight: 400;
  margin-bottom: 8px;
}

.flink-banners-title {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

.banner-button-group {
  flex-shrink: 0;
}

.banner-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: #1f2937;
  color: white;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  text-decoration: none;
  border: none;
}

.banner-button:hover {
  background: #374151;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.banner-button-icon {
  width: 16px;
  height: 16px;
}

/* 友情链接整体卡片 */
.friends-hero-card {
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.5);
}

/* 滚动友链区域 */
.friends-scroll-section {
  overflow: hidden;
  padding: 40px 0 20px;
}

.tags-group-wrapper {
  overflow: hidden;
  mask-image: linear-gradient(to right, transparent, black 10%, black 90%, transparent);
  -webkit-mask-image: linear-gradient(to right, transparent, black 10%, black 90%, transparent);
}

.tags-group-scroll {
  display: flex;
  gap: 24px;
  animation-duration: 35s;
  animation-timing-function: linear;
  animation-iteration-count: infinite;
  width: max-content;
}

.tags-group-scroll.scroll-left {
  animation-name: scroll-left;
}

.tags-group-scroll.scroll-right {
  animation-name: scroll-right;
  margin-top: 24px;
}

.tags-group-scroll:hover {
  animation-play-state: paused;
}

@keyframes scroll-left {
  0% {
    transform: translateX(0);
  }
  100% {
    transform: translateX(-50%);
  }
}

@keyframes scroll-right {
  0% {
    transform: translateX(-50%);
  }
  100% {
    transform: translateX(0);
  }
}

.tags-group-icon-pair {
  flex-shrink: 0;
}

.tags-group-icon {
  display: flex;
  width: var(--size, 64px);
  height: var(--size, 64px);
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transition: all 0.3s ease;
  position: relative;
  background: white;
}

.tags-group-icon:hover {
  transform: scale(1.15) translateY(-4px);
  border-color: #667eea;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.35);
}

.tags-group-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 区块标题 */
.section {
  margin-bottom: 40px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 20px 0;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

/* 推荐博客卡片 */
.flexcard-flink-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.flink-list-card {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  text-decoration: none;
}

.flink-list-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

.flink-list-card .wrapper.cover {
  width: 100%;
  height: 140px;
  overflow: hidden;
}

.flink-list-card .cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.flink-list-card:hover .cover {
  transform: scale(1.08);
}

.flink-list-card .info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
}

.flink-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f3f4f6;
  flex-shrink: 0;
}

.flink-sitename {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 小伙伴列表 */
.flink-desc {
  font-size: 14px;
  color: #9ca3af;
  margin-bottom: 16px;
}

.anzhiyu-flink-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.flink-list-item {
  position: relative;
}

.site-card-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 3px 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 12px;
  border-radius: 12px;
  z-index: 1;
  font-weight: 500;
}

.site-card-tag.vip {
  background: linear-gradient(135deg, #f59e0b 0%, #ef4444 100%);
}

.flink-item-link {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  background: white;
  border-radius: 12px;
  text-decoration: none;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.flink-item-link:hover {
  background: #f8fafc;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.flink-item-info {
  flex: 1;
  min-width: 0;
}

.flink-item-name {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.flink-item-desc {
  font-size: 13px;
  color: #9ca3af;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
  margin-bottom: 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.empty-icon {
  font-size: 56px;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 20px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 8px 0;
}

.empty-hint {
  font-size: 14px;
  color: #9ca3af;
  margin: 0;
}

/* 免责声明 */
.disclaimer-section {
  margin-bottom: 24px;
}

/* 我的友链格式说明 */
.mylink-section {
  margin-bottom: 40px;
}

.tabs {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.tab-buttons {
  display: flex;
  border-bottom: 1px solid #e5e7eb;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}

.tab-button {
  flex: 1;
  min-width: fit-content;
  padding: 14px 24px;
  background: none;
  border: none;
  font-size: 14px;
  font-weight: 500;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.3s ease;
  border-bottom: 2px solid transparent;
  white-space: nowrap;
}

.tab-button:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.tab-button.active {
  color: #667eea;
  border-bottom-color: #667eea;
  font-weight: 600;
}

.tab-content {
  padding: 20px;
  background: #f8fafc;
}

.tab-content pre {
  margin: 0;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.8;
  color: #374151;
  white-space: pre-wrap;
  word-break: break-all;
}

/* 申请友链区域 */
.apply-section {
  margin-top: 40px;
}

/* 折叠面板 */
.folding-tag {
  margin-bottom: 24px;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.folding-tag summary {
  padding: 18px 24px;
  font-weight: 600;
  color: #1f2937;
  cursor: pointer;
  transition: background 0.3s ease;
  list-style: none;
  font-size: 15px;
}

.folding-tag summary::-webkit-details-marker {
  display: none;
}

.folding-tag summary::before {
  content: '▶';
  display: inline-block;
  margin-right: 10px;
  font-size: 11px;
  transition: transform 0.3s ease;
  color: #667eea;
}

.folding-tag[open] summary::before {
  transform: rotate(90deg);
}

.folding-tag summary:hover {
  background: #f8fafc;
}

.folding-tag .content {
  padding: 0 24px 24px;
}

.folding-tag .content h3 {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  margin: 20px 0 12px 0;
}

.folding-tag .content h3:first-child {
  margin-top: 0;
}

.folding-tag .content ol {
  margin: 0;
  padding-left: 20px;
}

.folding-tag .content li {
  font-size: 14px;
  color: #6b7280;
  line-height: 1.8;
  margin-bottom: 4px;
}

.folding-tag .content p {
  font-size: 14px;
  color: #6b7280;
  line-height: 1.8;
  margin: 12px 0;
}

.folding-tag .content p:first-child {
  margin-top: 0;
}

/* 我的站点信息 */
.my-site-info {
  background: white;
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.my-site-info h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px 0;
}

.my-site-info > p {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 16px 0;
  line-height: 1.6;
}

.site-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.site-info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 500;
}

.info-value {
  background: rgba(102, 126, 234, 0.08);
  color: #667eea;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 13px;
  word-break: break-all;
}

.format-hint {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 12px 0;
}

.format-example {
  background: #f8fafc;
  padding: 16px 20px;
  border-radius: 10px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.8;
  color: #374151;
  margin: 0 0 20px 0;
  white-space: pre-wrap;
  border: 1px solid #e5e7eb;
}

.format-example-block {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  padding: 16px 20px;
  border-radius: 10px;
  border: 1px dashed rgba(102, 126, 234, 0.3);
}

.format-example-block p {
  font-size: 14px;
  color: #374151;
  margin: 0 0 12px 0;
  font-weight: 500;
}

.format-example-block pre {
  background: white;
  padding: 16px 20px;
  border-radius: 8px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.8;
  color: #374151;
  margin: 0;
  white-space: pre-wrap;
  border: 1px solid #e5e7eb;
}

/* 申请表单卡片 */
.apply-form-card {
  background: white;
  padding: 28px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.apply-form-card h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
}

.form-tip {
  font-size: 13px;
  color: #9ca3af;
  margin: 0 0 20px 0;
}

.apply-form {
  margin-top: 0;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
}

.field-hint {
  font-size: 12px;
  color: #9ca3af;
  margin: 6px 0 0 0;
}

.field-hint code {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  padding: 1px 4px;
  border-radius: 3px;
  font-size: 11px;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
}

:deep(.el-textarea__inner) {
  border-radius: 8px;
}

/* 勾选条件 */
.checkbox-group {
  margin: 24px 0;
  padding: 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.03) 100%);
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.checkbox-hint {
  font-size: 14px;
  color: #374151;
  margin: 0 0 16px 0;
  font-weight: 500;
}

.checkbox-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #6b7280;
  cursor: pointer;
  transition: color 0.2s ease;
}

.checkbox-item:hover {
  color: #374151;
}

.checkbox-item input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #667eea;
}

.checkbox-item b {
  color: #374151;
  font-weight: 600;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  margin-top: 8px;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .links-page {
    padding: 20px 16px;
  }

  .friends-hero-card {
    padding: 24px 20px;
    border-radius: 16px;
  }

  .page-header {
    flex-direction: column;
    gap: 20px;
    padding-bottom: 24px;
  }

  .flink-banners-title {
    font-size: 22px;
  }

  .flink-banners-subtitle {
    font-size: 13px;
  }

  .banner-button-group {
    width: 100%;
  }

  .banner-button {
    width: 100%;
    justify-content: center;
  }

  .section-title {
    font-size: 20px;
  }

  .flexcard-flink-list {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .anzhiyu-flink-list {
    grid-template-columns: 1fr;
  }

  .site-info-grid {
    grid-template-columns: 1fr;
  }

  .apply-form-card {
    padding: 20px;
  }

  .tab-buttons {
    flex-wrap: nowrap;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }

  .tab-button {
    flex: none;
    padding: 12px 18px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .flexcard-flink-list {
    grid-template-columns: 1fr;
  }

  .flink-banners-title {
    font-size: 22px;
  }

  .tags-group-icon {
    width: 48px;
    height: 48px;
    --size: 48px !important;
  }

  .friends-scroll-section {
    padding: 24px 0;
  }

  .tags-group-scroll {
    gap: 16px;
  }
}
</style>
