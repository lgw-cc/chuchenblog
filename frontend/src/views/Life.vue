<template>
  <MainLayout>
    <div class="jotting-page">
      <!-- 页面头部 -->
      <div class="jotting-header">
        <div class="header-logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" width="28" height="28" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 20h9"></path>
              <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path>
            </svg>
          </div>
          <span class="logo-text">碎碎念</span>
        </div>
        <div class="header-actions">
          <button
            class="mode-btn"
            :class="{ active: leafMode }"
            @click="toggleLeafMode"
            :title="leafMode ? '退出落叶模式' : '落叶模式'"
          >
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M12 22v-7"></path>
              <path d="M12 15C12 15 4 14 4 8c0-3 2-5 4-5 1 0 2.5.5 4 3"></path>
              <path d="M12 15c0 0 8-1 8-7 0-3-2-5-4-5-1 0-2.5.5-4 3"></path>
            </svg>
          </button>
        </div>
      </div>

      <!-- 内容区域 -->
      <div v-loading="loading" class="jotting-feed">
        <!-- 错误状态 -->
        <div v-if="!loading && error" class="empty-state">
          <el-empty description="加载失败" :image-size="160" />
          <p class="empty-text">{{ error }}</p>
        </div>

        <!-- 空状态 -->
        <div v-else-if="!loading && photoStore.photos.length === 0" class="empty-state">
          <p class="empty-text">还没有记录</p>
          <button class="publish-btn" @click="showUploadModal = true">发布第一条</button>
        </div>

        <!-- 随记列表 -->
        <div v-else class="feed-list">
          <div
            v-for="photo in photoStore.photos"
            :key="photo.id"
            class="feed-item"
          >
            <!-- 头像和内容 -->
            <div class="feed-main">
              <!-- 头像 -->
              <div class="feed-avatar">
                <img
                  v-if="userInfo.avatar"
                  :src="userInfo.avatar"
                  :alt="userInfo.nickname"
                  class="avatar-img"
                />
                <div v-else class="avatar-placeholder">
                  <el-icon><User /></el-icon>
                </div>
              </div>

              <!-- 右侧内容 -->
              <div class="feed-content">
                <!-- 用户名和徽章 -->
                <div class="feed-user">
                  <span class="user-name">{{ userInfo.nickname }}</span>
                  <span v-if="photo.albumName" class="user-tag">{{ photo.albumName }}</span>
                </div>

                <!-- 文字内容 -->
                <p v-if="photo.caption" class="feed-text">{{ photo.caption }}</p>

                <!-- 图片 -->
                <div v-if="photo.url" class="feed-images">
                  <img
                    :src="getImageUrl(photo.url, 'preview')"
                    :alt="photo.caption || photo.name"
                    class="feed-image"
                    loading="lazy"
                    @click="openPhotoDetail(photo)"
                  />
                </div>

                <!-- 底部：日期和操作 -->
                <div class="feed-footer">
                  <span class="feed-date">{{ formatDate(photo.shootTime || photo.createTime) }}</span>
                  <div class="feed-actions">
                    <button class="action-btn" title="评论" @click.stop="openPhotoDetail(photo)">
                      <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
                      </svg>
                    </button>
                    <button class="action-btn" title="分享" @click.stop="sharePhoto(photo)">
                      <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                        <circle cx="18" cy="5" r="3"></circle>
                        <circle cx="6" cy="12" r="3"></circle>
                        <circle cx="18" cy="19" r="3"></circle>
                        <line x1="8.59" y1="13.51" x2="15.42" y2="17.49"></line>
                        <line x1="15.41" y1="6.51" x2="8.59" y2="10.49"></line>
                      </svg>
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 分隔线 -->
            <div class="feed-divider"></div>
          </div>
        </div>
      </div>

      <!-- 悬浮发布按钮 -->
      <button class="fab-btn" @click="showUploadModal = true" title="发布随记">
        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2.5">
          <line x1="12" y1="5" x2="12" y2="19"></line>
          <line x1="5" y1="12" x2="19" y2="12"></line>
        </svg>
      </button>

      <!-- 落叶模式覆盖层 -->
      <div v-if="leafMode" class="leaf-overlay" ref="leafOverlay">
        <canvas ref="leafCanvas"></canvas>
        <button class="exit-leaf-btn" @click="toggleLeafMode">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
          退出落叶
        </button>
      </div>

      <!-- 上传随记弹窗 -->
      <el-dialog
        title="发布随记"
        :visible.sync="showUploadModal"
        width="560px"
        :close-on-click-modal="false"
        class="jotting-dialog"
      >
        <div class="upload-content">
          <!-- 文字输入 -->
          <textarea
            v-model="newCaption"
            class="caption-input"
            placeholder="记录一下..."
            rows="3"
          ></textarea>

          <!-- 图片上传 -->
          <el-upload
            ref="uploadRef"
            :action="uploadUrl"
            :multiple="false"
            :before-upload="beforeUpload"
            :on-success="onUploadSuccess"
            :on-error="onUploadError"
            :file-list="uploadFiles"
            accept="image/*"
            list-type="picture-card"
            :auto-upload="false"
            :limit="1"
          >
            <el-icon class="text-3xl text-gray-400"><Plus /></el-icon>
          </el-upload>

          <!-- 额外信息 -->
          <div class="upload-meta">
            <div class="meta-row">
              <label class="meta-label">拍摄时间</label>
              <el-date-picker
                v-model="shootTime"
                type="datetime"
                placeholder="选择时间（可选）"
                size="small"
              />
            </div>
            <div class="meta-row">
              <label class="meta-label">归属合集</label>
              <el-select
                v-model="albumId"
                placeholder="选择合集（可选）"
                size="small"
                clearable
              >
                <el-option
                  v-for="album in albumStore.albums"
                  :key="album.id"
                  :label="album.name"
                  :value="album.id"
                />
              </el-select>
            </div>
          </div>
        </div>

        <template #footer>
          <el-button @click="showUploadModal = false">取消</el-button>
          <el-button
            type="primary"
            @click="submitUpload"
            :loading="uploading"
            :disabled="!newCaption && uploadFiles.length === 0"
          >
            发布
          </el-button>
        </template>
      </el-dialog>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, User } from '@element-plus/icons-vue'
import MainLayout from '@/components/MainLayout.vue'
import { usePhotoStore } from '@/stores/photo'
import { useAlbumStore } from '@/stores/album'
import { getImageUrl } from '@/utils/image'
import request from '@/utils/request'

const photoStore = usePhotoStore()
const albumStore = useAlbumStore()
const router = useRouter()

// 用户信息
const userInfo = ref({
  nickname: '博主',
  avatar: ''
})

// 状态
const loading = ref(false)
const error = ref('')
const showUploadModal = ref(false)
const uploading = ref(false)
const leafMode = ref(false)
const leafOverlay = ref(null)
const leafCanvas = ref(null)
let leafAnimationId = null
let leaves = []
let mousePos = { x: 0, y: 0 }
let images = []

// 上传相关
const uploadRef = ref(null)
const uploadFiles = ref([])
const uploadUrl = import.meta.env.VITE_API_BASE_URL + '/photos/upload'
const newCaption = ref('')
const shootTime = ref(null)
const albumId = ref(null)

// 初始化
onMounted(async () => {
  loading.value = true
  try {
    await Promise.all([
      photoStore.fetchPhotos(1, 100),
      albumStore.fetchAlbums(),
      fetchUserInfo()
    ])
  } catch (err) {
    console.error('加载失败:', err.message)
    error.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
})

// 组件卸载时清理
onUnmounted(() => {
  stopLeafMode()
})

// 获取用户信息
async function fetchUserInfo() {
  try {
    const response = await request.get('/config/admin/profile')
    if (response.data) {
      userInfo.value = {
        nickname: response.data.nickname || '博主',
        avatar: response.data.avatar || ''
      }
    }
  } catch (err) {
    console.error('获取用户信息失败:', err)
  }
}

// 日期格式化
function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

// 查看照片详情
function openPhotoDetail(photo) {
  router.push(`/photo/${photo.id}`)
}

// 分享
function sharePhoto(photo) {
  const url = window.location.origin + `/photo/${photo.id}`
  if (navigator.clipboard) {
    navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制')
  }
}

// 落叶模式
function toggleLeafMode() {
  leafMode.value = !leafMode.value
  if (leafMode.value) {
    nextTick(() => initLeafMode())
  } else {
    stopLeafMode()
  }
}

function initLeafMode() {
  const canvas = leafCanvas.value
  if (!canvas) return

  canvas.width = window.innerWidth
  canvas.height = window.innerHeight

  const ctx = canvas.getContext('2d')

  // 收集所有图片
  images = photoStore.photos.filter(p => p.url).map(p => ({
    id: p.id,
    src: getImageUrl(p.url, 'preview'),
    caption: p.caption || p.name || '照片'
  }))

  // 初始化落叶
  leaves = []
  for (let i = 0; i < Math.min(images.length, 20); i++) {
    leaves.push(createLeaf(images[i], canvas.width, canvas.height, true))
  }

  // 鼠标监听
  canvas.addEventListener('mousemove', handleMouseMove)
  canvas.addEventListener('click', handleLeafClick)
  window.addEventListener('resize', handleResize)

  // 开始动画
  animateLeaves(ctx, canvas)
}

function createLeaf(image, canvasW, canvasH, randomY = false) {
  const size = 100 + Math.random() * 80
  // 预加载图片
  const img = new Image()
  img.src = image.src
  return {
    x: Math.random() * canvasW,
    y: randomY ? Math.random() * canvasH : -size,
    size,
    rotation: Math.random() * 360,
    rotationSpeed: (Math.random() - 0.5) * 1.5,
    speedX: (Math.random() - 0.5) * 0.6,
    speedY: 0.5 + Math.random() * 0.8,
    wobble: Math.random() * Math.PI * 2,
    wobbleSpeed: 0.015 + Math.random() * 0.015,
    wobbleAmount: 30 + Math.random() * 40,
    opacity: 0.75 + Math.random() * 0.25,
    image,
    img,
    hovered: false,
    hoverTimer: 0,
    pushX: 0,
    pushY: 0
  }
}

function handleMouseMove(e) {
  mousePos.x = e.clientX
  mousePos.y = e.clientY

  // 检测悬停
  leaves.forEach(leaf => {
    const dx = leaf.x - mousePos.x
    const dy = leaf.y - mousePos.y
    const dist = Math.sqrt(dx * dx + dy * dy)
    const hitRadius = leaf.size * 0.6

    if (dist < hitRadius) {
      if (!leaf.hovered) {
        leaf.hovered = true
        leaf.hoverTimer = 0
        // 轻微推开，力度小很多
        const pushForce = Math.max(0, (hitRadius - dist) / hitRadius) * 5
        leaf.pushX = (dx / dist) * pushForce
        leaf.pushY = (dy / dist) * pushForce * 0.5
      }
      // 持续悬停时，跟随鼠标轻微漂移
      leaf.hoverTimer++
      if (leaf.hoverTimer > 20) {
        leaf.pushX += (mousePos.x + 30 - leaf.x) * 0.01
        leaf.pushY += (mousePos.y - leaf.y) * 0.005
      }
    } else {
      leaf.hovered = false
      leaf.hoverTimer = 0
    }
  })
}

function handleLeafClick(e) {
  const clickX = e.clientX
  const clickY = e.clientY

  // 检测点击了哪个叶子
  for (const leaf of leaves) {
    const dx = leaf.x - clickX
    const dy = leaf.y - clickY
    const dist = Math.sqrt(dx * dx + dy * dy)

    if (dist < leaf.size * 0.5) {
      // 点击到了叶子，跳转到详情页
      const photoId = leaf.image.id
      leafMode.value = false
      stopLeafMode()
      router.push(`/photo/${photoId}`)
      return
    }
  }
}

function handleResize() {
  const canvas = leafCanvas.value
  if (canvas) {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }
}

function animateLeaves(ctx, canvas) {
  ctx.clearRect(0, 0, canvas.width, canvas.height)

  // 绘制半透明背景
  ctx.fillStyle = 'rgba(0, 0, 0, 0.3)'
  ctx.fillRect(0, 0, canvas.width, canvas.height)

  leaves.forEach(leaf => {
    // 更新摇摆
    leaf.wobble += leaf.wobbleSpeed

    // 应用推开力（逐渐衰减）
    leaf.x += leaf.pushX
    leaf.y += leaf.pushY
    leaf.pushX *= 0.92
    leaf.pushY *= 0.92

    // 悬停时减速，非悬停时恢复正常速度
    const speedMult = leaf.hovered ? 0.2 : 1

    // 正常移动
    leaf.x += (leaf.speedX + Math.sin(leaf.wobble) * 0.4) * speedMult
    leaf.y += leaf.speedY * speedMult
    leaf.rotation += leaf.rotationSpeed * speedMult

    // 超出边界时重置
    if (leaf.y > canvas.height + leaf.size) {
      leaf.y = -leaf.size
      leaf.x = Math.random() * canvas.width
    }
    if (leaf.x < -leaf.size) leaf.x = canvas.width + leaf.size
    if (leaf.x > canvas.width + leaf.size) leaf.x = -leaf.size

    // 绘制
    ctx.save()
    ctx.globalAlpha = leaf.opacity
    ctx.translate(leaf.x, leaf.y)

    // 悬停效果
    if (leaf.hovered) {
      // 渐进放大效果
      const scale = 1 + Math.min(leaf.hoverTimer * 0.005, 0.2)
      ctx.shadowColor = 'rgba(255, 255, 255, 0.9)'
      ctx.shadowBlur = 25
      ctx.scale(scale, scale)
      // 悬停时图片不旋转，文字可读
      ctx.rotate(0)
    } else {
      ctx.rotate((leaf.rotation * Math.PI) / 180)
    }

    // 绘制图片
    if (leaf.img.complete) {
      // 圆角矩形裁剪
      const radius = 8
      ctx.beginPath()
      ctx.roundRect(-leaf.size / 2, -leaf.size / 2, leaf.size, leaf.size, radius)
      ctx.clip()
      ctx.drawImage(leaf.img, -leaf.size / 2, -leaf.size / 2, leaf.size, leaf.size)

      // 悬停时显示文字
      if (leaf.hovered && leaf.hoverTimer > 15) {
        const textAlpha = Math.min((leaf.hoverTimer - 15) / 20, 1)
        ctx.globalAlpha = textAlpha
        ctx.fillStyle = 'rgba(0, 0, 0, 0.75)'
        ctx.fillRect(-leaf.size / 2, leaf.size / 2 - 32, leaf.size, 32)
        ctx.fillStyle = '#fff'
        ctx.font = '13px -apple-system, sans-serif'
        ctx.textAlign = 'center'
        ctx.textBaseline = 'middle'
        // 截断过长的文字
        const maxLen = 12
        const text = leaf.image.caption.length > maxLen
          ? leaf.image.caption.slice(0, maxLen) + '...'
          : leaf.image.caption
        ctx.fillText(text, 0, leaf.size / 2 - 14)
      }
    }

    ctx.restore()
  })

  leafAnimationId = requestAnimationFrame(() => animateLeaves(ctx, canvas))
}

function stopLeafMode() {
  if (leafAnimationId) {
    cancelAnimationFrame(leafAnimationId)
    leafAnimationId = null
  }

  const canvas = leafCanvas.value
  if (canvas) {
    canvas.removeEventListener('mousemove', handleMouseMove)
    canvas.removeEventListener('click', handleLeafClick)
  }
  window.removeEventListener('resize', handleResize)

  leaves = []
}

// 上传相关
function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  const isLt20M = file.size / 1024 / 1024 < 20
  if (!isLt20M) {
    ElMessage.error('图片大小不能超过 20MB')
    return false
  }
  return true
}

function onUploadSuccess(response, file) {
  console.log('上传成功:', response)
}

function onUploadError(err) {
  ElMessage.error('上传失败: ' + err.message)
}

async function submitUpload() {
  if (!newCaption.value && uploadFiles.value.length === 0) {
    ElMessage.warning('请输入内容或上传图片')
    return
  }

  uploading.value = true
  try {
    // 先上传文件
    if (uploadFiles.value.length > 0 && uploadRef.value) {
      uploadRef.value.submit()
      await new Promise(resolve => setTimeout(resolve, 2000))
    }

    // 创建照片记录
    const photoData = {
      caption: newCaption.value,
      shootTime: shootTime.value,
      albumId: albumId.value
    }

    // 如果有上传的文件，关联文件
    const uploadedFile = uploadFiles.value[0]
    if (uploadedFile?.response?.data) {
      photoData.url = uploadedFile.response.data.url
      photoData.name = uploadedFile.name
    }

    await photoStore.createPhoto(photoData)
    ElMessage.success('发布成功')

    // 重置表单
    showUploadModal.value = false
    newCaption.value = ''
    shootTime.value = null
    albumId.value = null
    uploadFiles.value = []

    // 刷新列表
    await photoStore.fetchPhotos(1, 100)
  } catch (err) {
    ElMessage.error('发布失败: ' + err.message)
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.jotting-page {
  min-height: calc(100vh - 100px);
  padding: 20px;
}

/* 页面头部 */
.jotting-header {
  max-width: 680px;
  margin: 0 auto 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.mode-btn {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  color: var(--text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.mode-btn:hover {
  background: var(--bg-hover);
  border-color: var(--accent);
  color: var(--accent);
}

.mode-btn.active {
  background: var(--accent);
  border-color: var(--accent);
  color: #fff;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.4);
}

.logo-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(135deg, var(--accent), #059669);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 1px;
}

/* 内容区域 */
.jotting-feed {
  max-width: 680px;
  margin: 0 auto;
  min-height: 300px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-text {
  color: var(--text-secondary);
  font-size: 15px;
  margin: 0 0 16px;
}

.publish-btn {
  padding: 8px 20px;
  background: var(--accent);
  color: #fff;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.publish-btn:hover {
  background: var(--accent-hover);
}

/* 信息流列表 */
.feed-list {
  background: var(--bg-card);
  backdrop-filter: var(--glass-blur);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  overflow: hidden;
}

.feed-item {
  padding: 0;
}

.feed-main {
  display: flex;
  gap: 14px;
  padding: 20px 24px;
}

/* 头像 */
.feed-avatar {
  flex-shrink: 0;
}

.avatar-img {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--border-color);
}

.avatar-placeholder {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: var(--bg-hover);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
  border: 2px solid var(--border-color);
}

/* 右侧内容 */
.feed-content {
  flex: 1;
  min-width: 0;
}

/* 用户名和徽章 */
.feed-user {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-tag {
  font-size: 11px;
  color: var(--accent);
  background: rgba(16, 185, 129, 0.12);
  padding: 1px 8px;
  border-radius: 10px;
}

/* 文字内容 */
.feed-text {
  font-size: 14px;
  line-height: 1.7;
  color: var(--text-primary);
  margin: 0 0 10px;
  word-break: break-word;
}

/* 图片 */
.feed-images {
  margin-bottom: 10px;
}

.feed-image {
  width: 100%;
  max-width: 400px;
  border-radius: 8px;
  cursor: pointer;
  transition: opacity 0.2s;
  display: block;
}

.feed-image:hover {
  opacity: 0.9;
}

/* 底部 */
.feed-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feed-date {
  font-size: 12px;
  color: var(--text-muted);
}

.feed-actions {
  display: flex;
  gap: 4px;
}

.action-btn {
  width: 30px;
  height: 30px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.action-btn:hover {
  background: var(--bg-hover);
  color: var(--text-secondary);
}

/* 分隔线 */
.feed-divider {
  border-bottom: 1px dashed var(--border-color);
  margin: 0 24px;
}

.feed-item:last-child .feed-divider {
  display: none;
}

/* 悬浮发布按钮 */
.fab-btn {
  position: fixed;
  bottom: 32px;
  right: 32px;
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: var(--accent);
  color: #fff;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.4);
  transition: all 0.3s;
  z-index: 100;
}

.fab-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(16, 185, 129, 0.5);
}

.fab-btn:active {
  transform: scale(0.95);
}

/* 落叶模式覆盖层 */
.leaf-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1000;
}

.leaf-overlay canvas {
  display: block;
  width: 100%;
  height: 100%;
}

.exit-leaf-btn {
  position: fixed;
  top: 24px;
  left: 24px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 8px;
  color: #333;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
  z-index: 1001;
}

.exit-leaf-btn:hover {
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
}

/* 上传弹窗 */
.upload-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.caption-input {
  width: 100%;
  padding: 12px 14px;
  background: var(--bg-hover);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1.6;
  resize: vertical;
  outline: none;
  font-family: inherit;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.caption-input:focus {
  border-color: var(--accent);
}

.caption-input::placeholder {
  color: var(--text-muted);
}

.upload-meta {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.meta-label {
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  min-width: 70px;
}

/* 响应式 */
@media (max-width: 768px) {
  .jotting-page {
    padding: 12px;
  }

  .jotting-header {
    margin-bottom: 16px;
  }

  .feed-main {
    padding: 16px;
    gap: 12px;
  }

  .avatar-img,
  .avatar-placeholder {
    width: 36px;
    height: 36px;
  }

  .feed-divider {
    margin: 0 16px;
  }

  .feed-image {
    max-width: 100%;
  }

  .fab-btn {
    bottom: 24px;
    right: 24px;
    width: 48px;
    height: 48px;
  }

  .meta-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }
}
</style>
