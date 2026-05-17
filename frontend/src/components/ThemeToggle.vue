<template>
  <div class="theme-toggle" @click="themeStore.toggleTheme" :title="themeStore.isDark ? '切换到亮色模式' : '切换到暗色模式'">
    <el-icon :size="18">
      <Sunny v-if="themeStore.isDark" />
      <Moon v-else />
    </el-icon>
  </div>
</template>

<script setup>
import { Sunny, Moon } from '@element-plus/icons-vue'
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()
</script>

<style scoped>
.theme-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  cursor: pointer;
  color: #fff;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
  transition: background 0.2s;
}

.theme-toggle:hover {
  background: rgba(255, 255, 255, 0.15);
}
</style>
