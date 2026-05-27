<template>
  <div class="profile-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">个人设置</h1>
        <p class="page-subtitle">管理你的个人信息和偏好</p>
      </div>
    </div>

    <!-- 个人资料 -->
    <div class="settings-card">
      <div class="settings-card__header">
        <div class="settings-card__icon settings-card__icon--blue">
          <el-icon :size="18"><User /></el-icon>
        </div>
        <div>
          <h2 class="settings-card__title">个人资料</h2>
          <p class="settings-card__desc">管理你的头像和基本信息</p>
        </div>
      </div>
      <div class="settings-card__body">
        <!-- 头像区域 -->
        <div class="profile-avatar-section">
          <div class="avatar-wrapper">
            <img
              :src="profile.avatar || defaultAvatar"
              alt="头像"
              class="avatar-wrapper__img"
              @error="handleImageError"
            />
            <label class="avatar-wrapper__overlay">
              <input
                type="file"
                accept="image/*"
                class="avatar-wrapper__input"
                @change="handleAvatarUpload"
              />
              <span class="avatar-wrapper__text">更换</span>
            </label>
          </div>
          <div class="profile-info">
            <h3 class="profile-info__name">{{ profile.nickname || username }}</h3>
            <p class="profile-info__role">{{ role }}</p>
          </div>
        </div>

        <!-- 表单 -->
        <div class="form-grid">
          <div class="form-group">
            <label class="form-label">登录账号</label>
            <input
              :value="profile.username"
              type="text"
              class="form-input form-input--disabled"
              disabled
            />
          </div>
          <div class="form-group">
            <label class="form-label">昵称</label>
            <input
              v-model="profile.nickname"
              type="text"
              class="form-input"
              placeholder="请输入昵称"
            />
          </div>
          <div class="form-group">
            <label class="form-label">邮箱</label>
            <input
              v-model="profile.email"
              type="email"
              class="form-input"
              placeholder="请输入邮箱"
            />
          </div>
          <div class="form-group form-group--full">
            <label class="form-label">个人简介</label>
            <textarea
              v-model="profile.bio"
              class="form-textarea"
              rows="3"
              placeholder="介绍一下自己..."
            ></textarea>
          </div>
          <div class="form-group">
            <label class="form-label">GitHub地址</label>
            <input
              v-model="profile.github"
              type="url"
              class="form-input"
              placeholder="https://github.com/username"
            />
          </div>
          <div class="form-group">
            <label class="form-label">Gitee地址</label>
            <input
              v-model="profile.gitee"
              type="url"
              class="form-input"
              placeholder="https://gitee.com/username"
            />
          </div>
        </div>

        <div class="form-actions">
          <button class="btn btn--primary" @click="saveProfile" :disabled="loading">
            {{ loading ? '保存中...' : '保存信息' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 个人标签 -->
    <div class="settings-card">
      <div class="settings-card__header">
        <div class="settings-card__icon settings-card__icon--violet">
          <el-icon :size="18"><Collection /></el-icon>
        </div>
        <div>
          <h2 class="settings-card__title">个人标签</h2>
          <p class="settings-card__desc">这些标签将显示在首页侧边栏的"标签云"中</p>
        </div>
      </div>
      <div class="settings-card__body">
        <!-- 输入区域 -->
        <div class="tag-input-row">
          <input
            v-model="newTag"
            type="text"
            class="form-input"
            placeholder="输入标签后点击添加"
            @keyup.enter="addTag"
          />
          <button class="btn btn--primary" @click="addTag" :disabled="!newTag.trim()">添加</button>
        </div>

        <!-- 标签列表 -->
        <div class="tag-list">
          <div
            v-for="(tag, index) in profile.tags"
            :key="index"
            class="tag-item"
          >
            <span class="tag-item__text">{{ tag }}</span>
            <button class="tag-item__remove" @click="removeTag(index)" title="移除">
              <el-icon :size="12"><Close /></el-icon>
            </button>
          </div>
          <p v-if="profile.tags.length === 0" class="tag-empty">暂无标签，添加一个吧</p>
        </div>
      </div>
    </div>

    <!-- 关于页面设置 -->
    <div class="settings-card">
      <div class="settings-card__header">
        <div class="settings-card__icon settings-card__icon--green">
          <el-icon :size="18"><Document /></el-icon>
        </div>
        <div>
          <h2 class="settings-card__title">关于页面</h2>
          <p class="settings-card__desc">管理关于页面展示的内容</p>
        </div>
      </div>
      <div class="settings-card__body">
        <!-- 技能标签 -->
        <div class="form-group form-group--full">
          <label class="form-label">技能标签</label>
          <div class="tag-input-row">
            <input
              v-model="newSkill"
              type="text"
              class="form-input"
              placeholder="输入技能后点击添加"
              @keyup.enter="addSkill"
            />
            <button class="btn btn--primary" @click="addSkill" :disabled="!newSkill.trim()">添加</button>
          </div>
          <div class="tag-list">
            <div
              v-for="(skill, index) in aboutInfo.skills"
              :key="index"
              class="tag-item"
            >
              <span class="tag-item__text">{{ skill }}</span>
              <button class="tag-item__remove" @click="removeSkill(index)" title="移除">
                <el-icon :size="12"><Close /></el-icon>
              </button>
            </div>
            <p v-if="aboutInfo.skills.length === 0" class="tag-empty">暂无技能标签</p>
          </div>
        </div>

        <!-- 个人经历 -->
        <div class="form-group form-group--full">
          <label class="form-label">个人经历</label>
          <div class="experience-list">
            <div
              v-for="(item, index) in aboutInfo.experience"
              :key="index"
              class="experience-item"
            >
              <div class="experience-form">
                <input v-model="item.date" type="text" class="form-input" placeholder="年份" />
                <input v-model="item.title" type="text" class="form-input" placeholder="标题" />
                <input v-model="item.description" type="text" class="form-input" placeholder="描述" />
                <input v-model="item.details" type="text" class="form-input" placeholder="详情（可选）" />
                <button class="btn btn--danger" @click="removeExperience(index)">删除</button>
              </div>
            </div>
          </div>
          <button class="btn btn--secondary" @click="addExperience">+ 添加经历</button>
        </div>

        <div class="form-actions">
          <button class="btn btn--primary" @click="saveAboutInfo" :disabled="aboutLoading">
            {{ aboutLoading ? '保存中...' : '保存关于页面' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Collection, Close, Document } from '@element-plus/icons-vue'
import request from '@/utils/request'

const username = ref('')
const role = ref('')
const loading = ref(false)
const aboutLoading = ref(false)
const defaultAvatar = '/src/assets/login.png'

const profile = ref({
  username: '',
  nickname: '',
  email: '',
  avatar: '',
  bio: '',
  github: '',
  gitee: '',
  tags: []
})

const aboutInfo = ref({
  name: '',
  title: '',
  avatarUrl: '',
  bio: '',
  skills: [],
  experience: []
})

const newTag = ref('')
const newSkill = ref('')

onMounted(() => {
  username.value = localStorage.getItem('username') || '管理员'
  role.value = localStorage.getItem('role') || 'admin'
  fetchProfile()
  fetchAboutInfo()
})

const fetchProfile = async () => {
  try {
    const res = await request.get('/admin/profile')
    profile.value = res.data
    if (res.data.tags) {
      profile.value.tags = Array.isArray(res.data.tags)
        ? res.data.tags
        : res.data.tags.split(',').map(t => t.trim()).filter(t => t)
    } else {
      profile.value.tags = []
    }
  } catch (error) {
    console.error('获取个人资料失败:', error)
    ElMessage.error('获取个人资料失败')
    profile.value.tags = []
  }
}

const handleAvatarUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  const formData = new FormData()
  formData.append('file', file)

  try {
    const res = await request.post('/admin/upload', formData)
    profile.value.avatar = res.data
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败')
  }
}

const handleImageError = (event) => {
  event.target.src = defaultAvatar
}

const saveProfile = async () => {
  loading.value = true
  try {
    await request.put('/admin/profile', profile.value)
    ElMessage.success('个人信息保存成功')
  } catch (error) {
    console.error('保存个人信息失败:', error)
    ElMessage.error('保存个人信息失败')
  } finally {
    loading.value = false
  }
}

const addTag = () => {
  const tag = newTag.value.trim()
  if (tag && !profile.value.tags.includes(tag)) {
    profile.value.tags.push(tag)
    newTag.value = ''
  } else if (profile.value.tags.includes(tag)) {
    ElMessage.warning('标签已存在')
  }
}

const removeTag = (index) => {
  profile.value.tags.splice(index, 1)
}

const fetchAboutInfo = async () => {
  try {
    const res = await request.get('/about')
    if (res.data) {
      aboutInfo.value = {
        name: res.data.name || '',
        title: res.data.title || '',
        avatarUrl: res.data.avatarUrl || '',
        bio: res.data.bio || '',
        skills: res.data.skills || [],
        experience: res.data.experience || []
      }
    }
  } catch (error) {
    console.error('获取关于页面信息失败:', error)
  }
}

const addSkill = () => {
  const skill = newSkill.value.trim()
  if (skill && !aboutInfo.value.skills.includes(skill)) {
    aboutInfo.value.skills.push(skill)
    newSkill.value = ''
  } else if (aboutInfo.value.skills.includes(skill)) {
    ElMessage.warning('技能已存在')
  }
}

const removeSkill = (index) => {
  aboutInfo.value.skills.splice(index, 1)
}

const addExperience = () => {
  aboutInfo.value.experience.push({
    date: '',
    title: '',
    description: '',
    details: ''
  })
}

const removeExperience = (index) => {
  aboutInfo.value.experience.splice(index, 1)
}

const saveAboutInfo = async () => {
  aboutLoading.value = true
  try {
    await request.put('/admin/about', aboutInfo.value)
    ElMessage.success('关于页面保存成功')
  } catch (error) {
    console.error('保存关于页面失败:', error)
    ElMessage.error('保存关于页面失败')
  } finally {
    aboutLoading.value = false
  }
}
</script>

<style scoped>
/* 页面结构 */
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 720px;
}

.page-header {
  margin-bottom: 4px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.025em;
}

.page-subtitle {
  font-size: 13px;
  color: #9ca3af;
  margin-top: 2px;
}

/* 设置卡片 */
.settings-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
}

.settings-card__header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 24px;
  border-bottom: 1px solid #f3f4f6;
}

.settings-card__icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.settings-card__icon--blue {
  background: #eff6ff;
  color: #3b82f6;
}

.settings-card__icon--violet {
  background: #f5f3ff;
  color: #8b5cf6;
}

.settings-card__icon--green {
  background: #ecfdf5;
  color: #10b981;
}

.settings-card__title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}

.settings-card__desc {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 1px;
}

.settings-card__body {
  padding: 24px;
}

/* 头像区域 */
.profile-avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f3f4f6;
}

.avatar-wrapper {
  position: relative;
  width: 80px;
  height: 80px;
  flex-shrink: 0;
}

.avatar-wrapper__img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
}

.avatar-wrapper__overlay {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.2s;
}

.avatar-wrapper:hover .avatar-wrapper__overlay {
  opacity: 1;
}

.avatar-wrapper__input {
  position: absolute;
  inset: 0;
  opacity: 0;
  cursor: pointer;
}

.avatar-wrapper__text {
  font-size: 12px;
  font-weight: 500;
  color: #ffffff;
  z-index: 1;
}

.profile-info__name {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.profile-info__role {
  font-size: 13px;
  color: #9ca3af;
  margin-top: 2px;
  text-transform: capitalize;
}

/* 表单网格 */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group--full {
  grid-column: 1 / -1;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.form-input,
.form-textarea {
  width: 100%;
  padding: 9px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 13px;
  color: #111827;
  background: #ffffff;
  outline: none;
  transition: border-color 0.15s, box-shadow 0.15s;
  font-family: inherit;
}

.form-input::placeholder,
.form-textarea::placeholder {
  color: #9ca3af;
}

.form-input:focus,
.form-textarea:focus {
  border-color: #111827;
  box-shadow: 0 0 0 3px rgba(17, 24, 39, 0.06);
}

.form-input--disabled {
  background: #f9fafb;
  color: #9ca3af;
  cursor: not-allowed;
}

.form-textarea {
  resize: vertical;
  min-height: 80px;
}

.form-actions {
  padding-top: 8px;
}

/* 按钮 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 18px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.15s ease;
  white-space: nowrap;
}

.btn--primary {
  background: #111827;
  color: #ffffff;
}

.btn--primary:hover {
  background: #374151;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 标签输入 */
.tag-input-row {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.tag-input-row .form-input {
  flex: 1;
}

/* 标签列表 */
.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 40px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
}

.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 10px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 13px;
  color: #374151;
  transition: all 0.15s;
}

.tag-item:hover {
  border-color: #d1d5db;
}

.tag-item__text {
  line-height: 1;
}

.tag-item__remove {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  transition: all 0.15s;
  padding: 0;
}

.tag-item__remove:hover {
  background: #fef2f2;
  color: #dc2626;
}

.tag-empty {
  font-size: 13px;
  color: #9ca3af;
  padding: 4px 0;
}

/* 个人经历 */
.experience-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 12px;
}

.experience-item {
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
}

.experience-form {
  display: grid;
  grid-template-columns: 100px 1fr 1fr;
  gap: 8px;
}

.experience-form .form-input:nth-child(4) {
  grid-column: 1 / -1;
}

.btn--secondary {
  background: #f3f4f6;
  color: #374151;
}

.btn--secondary:hover {
  background: #e5e7eb;
}

.btn--danger {
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.btn--danger:hover {
  background: #fee2e2;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .profile-page {
    max-width: 100%;
  }

  .profile-avatar-section {
    flex-direction: column;
    text-align: center;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .tag-input-row {
    flex-direction: column;
  }

  .experience-form {
    grid-template-columns: 1fr;
  }

  .settings-card__header {
    padding: 16px 18px;
  }

  .settings-card__body {
    padding: 18px;
  }
}
</style>
