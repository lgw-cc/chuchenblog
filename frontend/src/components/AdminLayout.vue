<template>
  <div class="flex h-screen bg-gray-50 overflow-hidden">
    <!-- 移动端遮罩层 -->
    <div
      v-if="sidebarOpen"
      class="fixed inset-0 bg-black bg-opacity-50 z-20 lg:hidden"
      @click="sidebarOpen = false"
    ></div>

    <!-- 侧边栏 -->
    <div
      class="admin-sidebar"
      :class="{ 'admin-sidebar--open': sidebarOpen }"
    >
      <!-- Logo -->
      <div class="admin-sidebar__logo">
        <div class="admin-sidebar__logo-icon">C</div>
        <span class="admin-sidebar__logo-text">管理后台</span>
      </div>

      <!-- 菜单 -->
      <div class="admin-sidebar__nav">
        <nav class="admin-sidebar__menu">
          <router-link
            to="/admin/dashboard"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><HomeFilled /></el-icon>
            <span>仪表盘</span>
          </router-link>

          <router-link
            to="/admin/posts"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><Document /></el-icon>
            <span>文章管理</span>
          </router-link>

          <router-link
            to="/admin/photos"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><Picture /></el-icon>
            <span>摄影管理</span>
          </router-link>

          <router-link
            to="/admin/settings"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><Setting /></el-icon>
            <span>系统设置</span>
          </router-link>

          <router-link
            to="/admin/profile"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><User /></el-icon>
            <span>个人设置</span>
          </router-link>

          <router-link
            to="/admin/users"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><UserFilled /></el-icon>
            <span>用户管理</span>
          </router-link>

          <router-link
            to="/admin/comments"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><Message /></el-icon>
            <span>留言板管理</span>
          </router-link>

          <router-link
            to="/admin/links"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><Link /></el-icon>
            <span>友链管理</span>
          </router-link>

          <router-link
            to="/admin/music"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><Headset /></el-icon>
            <span>音乐管理</span>
          </router-link>

          <router-link
            to="/admin/todo"
            class="admin-sidebar__link"
            active-class="admin-sidebar__link--active"
            @click="closeSidebarOnMobile"
          >
            <el-icon class="admin-sidebar__link-icon"><Finished /></el-icon>
            <span>待办管理</span>
          </router-link>
        </nav>
      </div>

      <!-- 底部用户信息 -->
      <div class="admin-sidebar__footer">
        <div class="admin-sidebar__user">
          <div class="admin-sidebar__avatar">
            {{ username.charAt(0).toUpperCase() }}
          </div>
          <div class="admin-sidebar__user-info">
            <p class="admin-sidebar__username">{{ username }}</p>
            <p class="admin-sidebar__role">{{ role }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="flex-1 flex flex-col lg:ml-64">
      <!-- 顶部导航栏 -->
      <header class="admin-header">
        <div class="admin-header__left">
          <!-- 移动端汉堡菜单按钮 -->
          <button
            class="admin-header__menu-btn"
            @click="sidebarOpen = !sidebarOpen"
          >
            <el-icon :size="20"><Menu /></el-icon>
          </button>

          <el-breadcrumb separator="/" class="admin-header__breadcrumb">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRoute.meta.title || '页面' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="admin-header__right">
          <el-dropdown @command="handleCommand">
            <span class="admin-header__user-trigger">
              <div class="admin-header__avatar">
                {{ username.charAt(0).toUpperCase() }}
              </div>
              <span class="admin-header__username">{{ username }}</span>
              <el-icon class="admin-header__arrow"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">首页</el-dropdown-item>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区域 -->
      <main class="flex-1 p-4 lg:p-6 overflow-y-auto">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { HomeFilled, Document, Picture, Setting, ArrowDown, User, UserFilled, Message, Link, Menu, Headset, Finished } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const username = ref('')
const role = ref('')
const sidebarOpen = ref(false)

const currentRoute = computed(() => route)

onMounted(() => {
  username.value = localStorage.getItem('nickname') || localStorage.getItem('username') || '未命名用户'
  role.value = localStorage.getItem('role') || 'admin'

  // 在桌面端默认展开侧边栏
  if (window.innerWidth >= 1024) {
    sidebarOpen.value = true
  }

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

const handleResize = () => {
  if (window.innerWidth >= 1024) {
    sidebarOpen.value = true
  }
}

const closeSidebarOnMobile = () => {
  if (window.innerWidth < 1024) {
    sidebarOpen.value = false
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('nickname')
    localStorage.removeItem('role')

    ElMessage.success('退出登录成功')
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/admin/profile')
  } else if (command === 'home') {
    router.push('/home')
  }
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 侧边栏 */
.admin-sidebar {
  width: 256px;
  background: #ffffff;
  border-right: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  position: fixed;
  height: 100%;
  z-index: 30;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

@media (min-width: 1024px) {
  .admin-sidebar {
    transform: translateX(0);
  }
}

@media (max-width: 1023px) {
  .admin-sidebar {
    transform: translateX(-100%);
  }
  .admin-sidebar--open {
    transform: translateX(0);
  }
}

.admin-sidebar__logo {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 10px;
  border-bottom: 1px solid #f3f4f6;
}

.admin-sidebar__logo-icon {
  width: 32px;
  height: 32px;
  background: #111827;
  color: #ffffff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
}

.admin-sidebar__logo-text {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}

.admin-sidebar__nav {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.admin-sidebar__menu {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.admin-sidebar__link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  font-size: 14px;
  color: #6b7280;
  text-decoration: none;
  transition: all 0.15s ease;
}

.admin-sidebar__link:hover {
  color: #111827;
  background: #f9fafb;
}

.admin-sidebar__link--active {
  color: #111827;
  background: #f3f4f6;
  font-weight: 500;
}

.admin-sidebar__link-icon {
  font-size: 18px;
  width: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.admin-sidebar__footer {
  padding: 16px;
  border-top: 1px solid #f3f4f6;
}

.admin-sidebar__user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  border-radius: 8px;
}

.admin-sidebar__avatar {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: #f3f4f6;
  color: #374151;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.admin-sidebar__user-info {
  min-width: 0;
}

.admin-sidebar__username {
  font-size: 13px;
  font-weight: 500;
  color: #111827;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.admin-sidebar__role {
  font-size: 12px;
  color: #9ca3af;
}

/* 顶栏 */
.admin-header {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid #f0f0f0;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 10;
}

.admin-header__left {
  display: flex;
  align-items: center;
}

.admin-header__menu-btn {
  display: none;
  padding: 6px;
  border-radius: 6px;
  color: #6b7280;
  background: none;
  border: none;
  cursor: pointer;
  transition: all 0.15s;
  margin-right: 8px;
}

.admin-header__menu-btn:hover {
  background: #f3f4f6;
  color: #111827;
}

@media (max-width: 1023px) {
  .admin-header__menu-btn {
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.admin-header__breadcrumb :deep(.el-breadcrumb__inner) {
  font-size: 13px;
  color: #9ca3af;
}

.admin-header__breadcrumb :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #374151;
  font-weight: 500;
}

@media (max-width: 639px) {
  .admin-header__breadcrumb {
    display: none;
  }

  .admin-header__username {
    display: none;
  }
}

.admin-header__right {
  display: flex;
  align-items: center;
}

.admin-header__user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.15s;
}

.admin-header__user-trigger:hover {
  background: #f3f4f6;
}

.admin-header__avatar {
  width: 28px;
  height: 28px;
  border-radius: 7px;
  background: #f3f4f6;
  color: #374151;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}

.admin-header__username {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.admin-header__arrow {
  font-size: 12px;
  color: #9ca3af;
}
</style>
