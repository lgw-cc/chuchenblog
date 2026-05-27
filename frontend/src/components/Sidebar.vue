<template>
  <div class="space-y-6">
    <!-- 用户信息卡片 -->
    <div class="bg-slate-800/90 backdrop-blur-md rounded-2xl p-6 shadow-xl border border-slate-700/50">
      <div class="flex flex-col items-center text-center">
        <div class="w-24 h-24 rounded-full bg-gradient-to-br from-emerald-400 via-teal-400 to-green-500 flex items-center justify-center text-white shadow-lg mb-4 overflow-hidden">
          <img v-if="userAvatar" :src="userAvatar" :alt="userName" class="w-full h-full object-cover" />
          <span v-else class="text-3xl">{{ getInitial(userName) }}</span>
        </div>

        <h3 class="text-white mb-2">{{ userName || '博主' }}</h3>

        <p class="text-slate-300 text-sm mb-4">{{ userBio || '这个人很懒，什么都没写' }}</p>

        <div class="flex justify-center gap-3 mt-4">
          <el-tooltip :content="github ? 'GitHub' : '暂未配置GitHub'" placement="bottom">
            <a v-if="github" :href="github" target="_blank" class="social-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
            </a>
            <span v-else class="social-icon disabled">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
            </span>
          </el-tooltip>
          <el-tooltip :content="gitee ? 'Gitee' : '暂未配置Gitee'" placement="bottom">
            <a v-if="gitee" :href="gitee" target="_blank" class="social-icon gitee">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M11.984 0A12 12 0 1 0 24 12 12.013 12.013 0 0 0 11.984 0zm5.152 16.808c-.153.274-.522.372-.796.219l-2.682-1.56a.49.49 0 0 0-.677.048l-3.414 3.95a.465.465 0 0 1-.775-.156l-1.894-4.405a.487.487 0 0 0-.376-.298l-4.71-.64a.463.463 0 0 1-.388-.696l2.467-4.06a.487.487 0 0 0 .005-.432L4.156 7.77a.463.463 0 0 1 .28-.776l4.71-.64a.487.487 0 0 0 .376-.298l1.894-4.405a.465.465 0 0 1 .775-.156l3.414 3.95a.49.49 0 0 0 .677.048l2.682-1.56a.463.463 0 0 1 .696.28l2.12 5.285a.463.463 0 0 1-.115.527l-3.18 3.18a.487.487 0 0 0-.082.596l1.47 3.074a.463.463 0 0 1-.258.62z"/></svg>
            </a>
            <span v-else class="social-icon gitee disabled">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M11.984 0A12 12 0 1 0 24 12 12.013 12.013 0 0 0 11.984 0zm5.152 16.808c-.153.274-.522.372-.796.219l-2.682-1.56a.49.49 0 0 0-.677.048l-3.414 3.95a.465.465 0 0 1-.775-.156l-1.894-4.405a.487.487 0 0 0-.376-.298l-4.71-.64a.463.463 0 0 1-.388-.696l2.467-4.06a.487.487 0 0 0 .005-.432L4.156 7.77a.463.463 0 0 1 .28-.776l4.71-.64a.487.487 0 0 0 .376-.298l1.894-4.405a.465.465 0 0 1 .775-.156l3.414 3.95a.49.49 0 0 0 .677.048l2.682-1.56a.463.463 0 0 1 .696.28l2.12 5.285a.463.463 0 0 1-.115.527l-3.18 3.18a.487.487 0 0 0-.082.596l1.47 3.074a.463.463 0 0 1-.258.62z"/></svg>
            </span>
          </el-tooltip>
          <el-tooltip :content="email || '暂无邮箱'" placement="bottom">
            <button class="social-icon email-icon" @click.stop="copyEmail">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/></svg>
            </button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <!-- 标签云卡片 -->
    <div class="bg-slate-800/90 backdrop-blur-md rounded-2xl p-6 shadow-xl border border-slate-700/50">
      <h3 class="text-white mb-4">标签云</h3>
      <div class="flex flex-wrap gap-2">
        <span
          v-for="(tag, index) in tags"
          :key="index"
          class="px-3 py-1.5 bg-emerald-500/20 hover:bg-emerald-500/30 text-emerald-300 rounded-lg text-sm cursor-pointer transition-all border border-emerald-500/30 hover:border-emerald-500/50"
        >
          {{ tag }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'

const props = defineProps({
  userName: {
    type: String,
    default: ''
  },
  userAvatar: {
    type: String,
    default: ''
  },
  userBio: {
    type: String,
    default: ''
  },
  github: {
    type: String,
    default: ''
  },
  gitee: {
    type: String,
    default: ''
  },
  email: {
    type: String,
    default: ''
  },
  tags: {
    type: Array,
    default: () => []
  }
})

const getInitial = (name) => {
  if (!name) return '?'
  return name.charAt(0)
}

function copyEmail() {
  if (props.email) {
    navigator.clipboard.writeText(props.email).then(() => {
      ElMessage.success('邮箱已复制到剪贴板')
    }).catch(() => {
      ElMessage.error('复制失败，请手动复制')
    })
  }
}
</script>

<style scoped>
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
</style>
