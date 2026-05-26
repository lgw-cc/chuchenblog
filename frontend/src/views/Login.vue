<template>
  <div class="login-container">
    <!-- 全屏背景 -->
    <div class="background">
      <div class="background-overlay"></div>
      <div class="background-image"></div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧品牌展示区 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="logo">
            <span class="logo-text">初尘</span>
            <span class="logo-subtitle">博客</span>
          </div>
          <h1 class="brand-title">欢迎回来</h1>
          <p class="brand-description">在这里，你可以记录生活、分享技术、交流思想</p>
          <div class="brand-features">
            <div class="feature-item">
              <div class="feature-icon">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 2L2 7l10 5 10-5-10-5z"/>
                  <path d="M2 17l10 5 10-5"/>
                  <path d="M2 12l10 5 10-5"/>
                </svg>
              </div>
              <div class="feature-text">
                <h3>技术分享</h3>
                <p>记录技术成长，分享编程心得</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M23 19a2 2 0 01-2 2H3a2 2 0 01-2-2V8a2 2 0 012-2h4l2-3h6l2 3h4a2 2 0 012 2z"/>
                  <circle cx="12" cy="13" r="4"/>
                </svg>
              </div>
              <div class="feature-text">
                <h3>生活记录</h3>
                <p>用镜头和文字记录美好瞬间</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21 11.5a8.38 8.38 0 01-.9 3.8 8.5 8.5 0 01-7.6 4.7 8.38 8.38 0 01-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 01-.9-3.8 8.5 8.5 0 014.7-7.6 8.38 8.38 0 013.8-.9h.5a8.48 8.48 0 018 8v.5z"/>
                </svg>
              </div>
              <div class="feature-text">
                <h3>互动交流</h3>
                <p>与志同道合的朋友交流想法</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="form-section">
        <div class="form-card">
          <!-- 选项卡 -->
          <div class="tabs">
            <button
              @click="switchTab(true)"
              :class="['tab', { active: isLogin }]"
            >登录</button>
            <button
              @click="switchTab(false)"
              :class="['tab', { active: !isLogin }]"
            >注册</button>
          </div>

          <!-- 登录表单 -->
          <Transition name="fade-slide" mode="out-in">
            <form v-if="isLogin" key="login" class="form" @submit.prevent="handleLogin">
              <div class="form-header">
                <h2>登录账号</h2>
                <p>欢迎回到初尘博客</p>
              </div>

              <div class="field">
                <label>手机号或邮箱</label>
                <div class="input-box">
                  <el-icon><User /></el-icon>
                  <input
                    v-model="loginForm.account"
                    type="text"
                    placeholder="请输入手机号或邮箱"
                    required
                    @focus="handleFocus"
                    @blur="handleBlur"
                  />
                  <div class="input-line"></div>
                </div>
              </div>

              <div class="field">
                <label>密码</label>
                <div class="input-box">
                  <el-icon><Lock /></el-icon>
                  <input
                    :type="showPassword ? 'text' : 'password'"
                    v-model="loginForm.password"
                    placeholder="请输入密码"
                    required
                    @focus="handleFocus"
                    @blur="handleBlur"
                  />
                  <button type="button" class="toggle-pw" @click="showPassword = !showPassword" tabindex="-1">
                    <el-icon><component :is="showPassword ? 'Hide' : 'View'" /></el-icon>
                  </button>
                  <div class="input-line"></div>
                </div>
              </div>

              <div class="row-between">
                <label class="remember">
                  <input type="checkbox" v-model="loginForm.remember" />
                  <span class="checkmark"></span>
                  <span>记住我</span>
                </label>
                <a href="#" class="link-sm">忘记密码?</a>
              </div>

              <button type="submit" class="btn btn-primary" :disabled="loading">
                <span v-if="loading" class="loading-spinner"></span>
                <span v-else>登录</span>
              </button>

              <!-- 第三方登录 -->
              <div class="social-login">
                <div class="divider"><span>或</span></div>
                <div class="social-buttons">
                  <button type="button" class="social-btn" @click="handleGuestLogin">
                    <svg class="social-svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                      <circle cx="12" cy="7" r="4"/>
                    </svg>
                    <span>游客模式</span>
                  </button>
                  <button type="button" class="social-btn" disabled>
                    <svg class="social-svg" width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                      <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 01.213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 00.167-.054l1.903-1.114a.864.864 0 01.717-.098 10.16 10.16 0 002.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.986a.96.96 0 010 1.92.96.96 0 010-1.92zm4.812 0a.96.96 0 010 1.92.96.96 0 010-1.92z"/>
                      <path d="M23.926 14.394c-.137-.463-.448-.856-.874-1.132a3.677 3.677 0 00-1.14-.517c.053-.192.087-.39.087-.593 0-2.16-2.04-3.91-4.56-3.91-.536 0-1.05.088-1.524.247a7.017 7.017 0 00-.936-1.488c.968-.618 2.158-.976 3.444-.976 3.952 0 7.16 2.972 7.16 6.634 0 .668-.123 1.306-.348 1.895a4.697 4.697 0 01-.309.539v.058l-.06.336zM14.66 15.72c-1.733 0-3.33-.44-4.553-1.17a.68.68 0 00-.43-.122c-.295 0-.562.186-.685.46a8.956 8.956 0 00-.586 3.662 8.672 8.672 0 00.078 1.105c.03.396.06.778.06 1.154 0 1.082-.15 2.125-.446 3.107-.06.198.012.414.18.537a.598.598 0 00.358.117h4.95c1.156 0 2.14-.673 2.608-1.65.424-.894.672-1.922.672-2.984 0-2.534-1.822-4.64-4.2-4.64v-.594z"/>
                    </svg>
                    <span>微信登录</span>
                  </button>
                  <button type="button" class="social-btn" disabled>
                    <svg class="social-svg" width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                      <path d="M12 0C5.374 0 0 5.373 0 12c0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23A11.509 11.509 0 0112 5.803c1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576C20.566 21.797 24 17.3 24 12c0-6.627-5.373-12-12-12z"/>
                    </svg>
                    <span>GitHub</span>
                  </button>
                </div>
              </div>
            </form>

            <!-- 注册表单 -->
            <form v-else key="register" class="form" @submit.prevent="handleRegister">
              <div class="form-header">
                <h2>创建账号</h2>
                <p>开始你的博客之旅</p>
              </div>

              <div class="field">
                <label>用户名 <span class="hint">(昵称)</span></label>
                <div class="input-box">
                  <el-icon><User /></el-icon>
                  <input
                    v-model="registerForm.nickname"
                    type="text"
                    placeholder="请输入用户名"
                    required
                    @focus="handleFocus"
                    @blur="handleBlur"
                  />
                  <div class="input-line"></div>
                </div>
              </div>

              <div class="field">
                <label>手机号或邮箱</label>
                <div class="input-box">
                  <el-icon><Message /></el-icon>
                  <input
                    v-model="registerForm.account"
                    type="text"
                    placeholder="请输入手机号或邮箱"
                    required
                    @focus="handleFocus"
                    @blur="handleBlur"
                  />
                  <div class="input-line"></div>
                </div>
              </div>

              <div class="field">
                <label>密码</label>
                <div class="input-box">
                  <el-icon><Lock /></el-icon>
                  <input
                    :type="showPassword ? 'text' : 'password'"
                    v-model="registerForm.password"
                    placeholder="请输入密码"
                    required
                    @focus="handleFocus"
                    @blur="handleBlur"
                  />
                  <div class="input-line"></div>
                </div>
                <!-- 密码强度提示 -->
                <div class="password-strength" v-if="registerForm.password">
                  <div class="strength-bar">
                    <div :class="['strength-fill', passwordStrength.level]"></div>
                  </div>
                  <span :class="['strength-text', passwordStrength.level]">{{ passwordStrength.text }}</span>
                </div>
              </div>

              <div class="field">
                <label>确认密码</label>
                <div class="input-box">
                  <el-icon><Lock /></el-icon>
                  <input
                    :type="showConfirmPassword ? 'text' : 'password'"
                    v-model="registerForm.confirmPassword"
                    placeholder="请再次输入密码"
                    required
                    @focus="handleFocus"
                    @blur="handleBlur"
                  />
                  <button type="button" class="toggle-pw" @click="showConfirmPassword = !showConfirmPassword" tabindex="-1">
                    <el-icon><component :is="showConfirmPassword ? 'Hide' : 'View'" /></el-icon>
                  </button>
                  <div class="input-line"></div>
                </div>
                <div class="password-match" v-if="registerForm.confirmPassword">
                  <span v-if="registerForm.password === registerForm.confirmPassword" class="match-success">
                    <el-icon><Check /></el-icon> 密码匹配
                  </span>
                  <span v-else class="match-error">
                    <el-icon><Close /></el-icon> 密码不匹配
                  </span>
                </div>
              </div>

              <button type="submit" class="btn btn-primary" :disabled="loading">
                <span v-if="loading" class="loading-spinner"></span>
                <span v-else>注册</span>
              </button>

              <div class="form-footer">
                已有账号？<a href="#" @click.prevent="switchTab(true)">去登录</a>
              </div>
            </form>
          </Transition>
        </div>
      </div>
    </div>

    <!-- 返回首页按钮 -->
    <router-link to="/home" class="back-home">
      <el-icon><ArrowLeft /></el-icon>
      <span>返回首页</span>
    </router-link>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, View, Hide, ArrowLeft, Check, Close } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const isLogin = ref(true)
const loading = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)

const loginForm = ref({
  account: '',
  password: '',
  remember: false
})

const registerForm = ref({
  nickname: '',
  account: '',
  password: '',
  confirmPassword: ''
})

const passwordStrength = computed(() => {
  const password = registerForm.value.password
  if (!password) return { level: '', text: '' }

  let strength = 0
  if (password.length >= 8) strength++
  if (/[a-z]/.test(password) && /[A-Z]/.test(password)) strength++
  if (/\d/.test(password)) strength++
  if (/[^a-zA-Z0-9]/.test(password)) strength++

  if (strength <= 1) return { level: 'weak', text: '弱' }
  if (strength <= 2) return { level: 'medium', text: '中' }
  return { level: 'strong', text: '强' }
})

const handleFocus = (e) => {
  e.target.closest('.input-box').classList.add('focused')
}

const handleBlur = (e) => {
  e.target.closest('.input-box').classList.remove('focused')
}

const switchTab = (login) => {
  isLogin.value = login
}

const handleLogin = async () => {
  loading.value = true
  try {
    await authStore.login({
      account: loginForm.value.account,
      password: loginForm.value.password
    })
    ElMessage.success('登录成功')
    if (authStore.isAdmin) {
      router.push('/admin/dashboard')
    } else {
      router.push('/home')
    }
  } catch (error) {
    ElMessage.error('登录失败，请检查账号和密码')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    await authStore.register({
      nickname: registerForm.value.nickname,
      account: registerForm.value.account,
      password: registerForm.value.password
    })
    ElMessage.success('注册成功，请登录')
    isLogin.value = true
  } catch (error) {
    ElMessage.error('注册失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleGuestLogin = () => {
  ElMessage.info('以游客身份登录')
  router.push('/home')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 全屏背景 */
.background {
  position: fixed;
  inset: 0;
  z-index: 0;
}

.background-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(15, 15, 35, 0.9) 0%, rgba(26, 26, 62, 0.8) 100%);
  z-index: 1;
}

.background-image {
  position: absolute;
  inset: 0;
  background: url('@/assets/login.png') center / cover no-repeat;
  animation: backgroundMove 20s ease-in-out infinite;
}

@keyframes backgroundMove {
  0%, 100% { transform: scale(1.05) translate(0, 0); }
  50% { transform: scale(1.1) translate(-1%, -1%); }
}

.main-content {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  display: flex;
}

/* 左侧品牌区 */
.brand-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
}

.brand-content {
  max-width: 500px;
  animation: fadeInLeft 0.8s ease-out;
}

@keyframes fadeInLeft {
  from { opacity: 0; transform: translateX(-30px); }
  to { opacity: 1; transform: translateX(0); }
}

.logo {
  display: flex;
  align-items: baseline;
  gap: 0.5rem;
  margin-bottom: 2rem;
}

.logo-text {
  font-size: 2.5rem;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.05em;
}

.logo-subtitle {
  font-size: 1rem;
  color: rgba(255, 255, 255, 0.6);
  font-weight: 300;
}

.brand-title {
  font-size: 2.5rem;
  font-weight: 600;
  color: #fff;
  margin: 0 0 1rem 0;
  line-height: 1.2;
}

.brand-description {
  font-size: 1.1rem;
  color: rgba(255, 255, 255, 0.7);
  margin: 0 0 3rem 0;
  line-height: 1.6;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1rem;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.08);
  transform: translateY(-2px);
}

.feature-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  flex-shrink: 0;
  color: rgba(255, 255, 255, 0.6);
}

.feature-text h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #fff;
  margin: 0 0 0.25rem 0;
}

.feature-text p {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
}

/* 右侧表单区 */
.form-section {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background: rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-left: 1px solid rgba(255, 255, 255, 0.1);
}

.form-card {
  width: 100%;
  max-width: 400px;
  animation: fadeInRight 0.8s ease-out;
}

@keyframes fadeInRight {
  from { opacity: 0; transform: translateX(30px); }
  to { opacity: 1; transform: translateX(0); }
}

/* 选项卡 */
.tabs {
  display: flex;
  gap: 0;
  margin-bottom: 2rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.tab {
  flex: 1;
  padding: 0.75rem 0;
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  color: rgba(255, 255, 255, 0.4);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tab:hover {
  color: rgba(255, 255, 255, 0.6);
}

.tab.active {
  color: #fff;
  border-bottom-color: rgba(255, 255, 255, 0.6);
}

/* 表单头部 */
.form-header {
  text-align: center;
  margin-bottom: 2rem;
}

.form-header h2 {
  font-size: 1.5rem;
  font-weight: 600;
  color: #fff;
  margin: 0 0 0.5rem 0;
}

.form-header p {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

/* 表单 */
.form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.field label {
  display: block;
  font-size: 0.8rem;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 0.5rem;
}

.hint {
  color: rgba(255, 255, 255, 0.4);
}

/* 输入框 */
.input-box {
  position: relative;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0 1rem;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  transition: all 0.3s ease;
}

.input-box:focus-within,
.input-box.focused {
  border-color: rgba(255, 255, 255, 0.25);
  background: rgba(255, 255, 255, 0.08);
}

.input-box .el-icon {
  color: rgba(255, 255, 255, 0.4);
  flex-shrink: 0;
  transition: color 0.3s ease;
}

.input-box:focus-within .el-icon,
.input-box.focused .el-icon {
  color: rgba(255, 255, 255, 0.7);
}

.input-box input {
  flex: 1;
  padding: 0.875rem 0;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 0.9rem;
}

.input-box input::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.input-line {
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 2px;
  background: rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
  transform: translateX(-50%);
  border-radius: 1px;
}

.input-box:focus-within .input-line,
.input-box.focused .input-line {
  width: 100%;
}

.toggle-pw {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  padding: 0.25rem;
  display: flex;
  flex-shrink: 0;
  transition: color 0.3s ease;
}

.toggle-pw:hover {
  color: rgba(255, 255, 255, 0.7);
}

/* 记住我 */
.row-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.remember {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
}

.remember input {
  display: none;
}

.checkmark {
  width: 16px;
  height: 16px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  position: relative;
  transition: all 0.2s ease;
}

.remember input:checked + .checkmark {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
}

.remember input:checked + .checkmark::after {
  content: '';
  position: absolute;
  left: 5px;
  top: 2px;
  width: 4px;
  height: 8px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.link-sm {
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.5);
  text-decoration: none;
  transition: color 0.2s ease;
}

.link-sm:hover {
  color: rgba(255, 255, 255, 0.8);
}

/* 主按钮 */
.btn {
  width: 100%;
  padding: 0.875rem;
  border: none;
  border-radius: 12px;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.btn-primary {
  background: rgba(255, 255, 255, 0.9);
  color: #111;
}

.btn-primary:hover:not(:disabled) {
  background: #fff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.btn-primary:active:not(:disabled) {
  transform: translateY(0);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(0, 0, 0, 0.2);
  border-top-color: #111;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 第三方登录 */
.social-login {
  margin-top: 1.5rem;
}

.divider {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
  color: rgba(255, 255, 255, 0.3);
  font-size: 0.75rem;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.social-buttons {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.75rem;
}

.social-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 1rem;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 0.75rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.social-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.2);
}

.social-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.social-svg {
  opacity: 0.8;
}

/* 密码强度提示 */
.password-strength {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-top: 0.5rem;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  border-radius: 2px;
  transition: all 0.3s ease;
}

.strength-fill.weak {
  width: 33%;
  background: #ef4444;
}

.strength-fill.medium {
  width: 66%;
  background: #f59e0b;
}

.strength-fill.strong {
  width: 100%;
  background: #10b981;
}

.strength-text {
  font-size: 0.75rem;
  font-weight: 500;
}

.strength-text.weak { color: #ef4444; }
.strength-text.medium { color: #f59e0b; }
.strength-text.strong { color: #10b981; }

.password-match {
  margin-top: 0.5rem;
}

.match-success, .match-error {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  font-size: 0.75rem;
}

.match-success { color: #10b981; }
.match-error { color: #ef4444; }

.form-footer {
  text-align: center;
  margin-top: 1.5rem;
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.5);
}

.form-footer a {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s ease;
}

.form-footer a:hover {
  color: #fff;
}

/* 返回首页按钮 */
.back-home {
  position: fixed;
  top: 2rem;
  left: 2rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.25rem;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 0.875rem;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  z-index: 10;
}

.back-home:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateX(-3px);
}

/* 过渡动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .brand-section {
    display: none;
  }

  .form-section {
    width: 100%;
    border-left: none;
  }
}

@media (max-width: 768px) {
  .form-section {
    padding: 1.5rem;
  }

  .form-card {
    max-width: 100%;
  }

  .back-home {
    top: 1rem;
    left: 1rem;
    padding: 0.5rem 1rem;
    font-size: 0.8rem;
  }

  .social-buttons {
    grid-template-columns: 1fr;
  }
}
</style>