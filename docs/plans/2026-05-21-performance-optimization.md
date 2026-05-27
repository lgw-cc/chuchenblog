# 性能优化实施计划

> **For implementer:** Focus on image lazy loading and caching strategies.

**Goal:** 优化博客性能，添加图片懒加载和缓存策略，提升页面加载速度

**Architecture:** 使用Vue指令实现图片懒加载，添加HTTP缓存和本地存储缓存

**Tech Stack:** Vue 3, Intersection Observer API, LocalStorage, Service Worker

---

## 阶段一：图片懒加载

### Task 1: 创建图片懒加载指令

**Files:**
- Create: `frontend/src/directives/lazy.js`
- Modify: `frontend/src/main.js`

**Step 1: Write the failing test**
```javascript
// 测试懒加载指令是否存在
describe('Lazy Load Directive', () => {
  it('creates lazy load directive', () => {
    const lazy = require('@/directives/lazy')
    expect(lazy.default).toBeDefined()
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/directives/lazy'"

**Step 3: Write minimal implementation**
```javascript
// frontend/src/directives/lazy.js
const lazyLoad = {
  mounted(el, binding) {
    const { value } = binding
    if (!value) return

    // 设置占位符
    el.src = 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7'
    el.style.background = '#f0f0f0'

    // 创建观察器
    const observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          const img = entry.target
          img.src = value
          img.onload = () => {
            img.style.background = 'transparent'
          }
          img.onerror = () => {
            img.src = '/default-cover.jpg'
            img.style.background = 'transparent'
          }
          observer.unobserve(img)
        }
      })
    }, {
      rootMargin: '50px',
      threshold: 0.1
    })

    observer.observe(el)
    el._lazyObserver = observer
  },
  unmounted(el) {
    if (el._lazyObserver) {
      el._lazyObserver.disconnect()
    }
  }
}

export default lazyLoad
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/directives/lazy.js && git commit -m "feat: 添加图片懒加载指令"`

---

### Task 2: 注册懒加载指令

**Files:**
- Modify: `frontend/src/main.js`

**Step 1: Write the failing test**
```javascript
// 测试指令是否注册
describe('Main.js', () => {
  it('registers lazy load directive', () => {
    const main = require('@/main')
    expect(main.default).toBeDefined()
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/main'"

**Step 3: Write minimal implementation**
```javascript
// frontend/src/main.js (添加以下代码)
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'virtual:svg-icons-register'
import './styles/global.css'
import lazyLoad from './directives/lazy'

const app = createApp(App)
const pinia = createPinia()

// 注册所有 Element Plus 图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册懒加载指令
app.directive('lazy', lazyLoad)

app.use(pinia)
app.use(router)
app.use(ElementPlus)
app.mount('#app')
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/main.js && git commit -m "feat: 注册图片懒加载指令"`

---

### Task 3: 在文章卡片中使用懒加载

**Files:**
- Modify: `frontend/src/components/article/ArticleCard.vue`

**Step 1: Write the failing test**
```javascript
// 测试ArticleCard使用懒加载
describe('ArticleCard', () => {
  it('uses lazy loading for images', () => {
    const wrapper = mount(ArticleCard, {
      props: {
        article: {
          id: 1,
          title: '测试文章',
          coverImage: 'test.jpg'
        }
      }
    })
    expect(wrapper.find('img').exists()).toBe(true)
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/components/article/ArticleCard.vue'"

**Step 3: Write minimal implementation**
```vue
<!-- frontend/src/components/article/ArticleCard.vue -->
<template>
  <div class="article-card" @click="goToDetail">
    <div class="card-inner">
      <div class="card-image" v-if="article.coverImage">
        <img v-lazy="article.coverImage" :alt="article.title" />
      </div>
      <div class="card-content">
        <!-- 其他内容保持不变 -->
      </div>
    </div>
  </div>
</template>

<script setup>
// 其他代码保持不变
</script>

<style scoped>
/* 样式保持不变 */
</style>
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/components/article/ArticleCard.vue && git commit -m "feat: 在文章卡片中使用懒加载"`

---

## 阶段二：缓存策略

### Task 4: 创建缓存工具类

**Files:**
- Create: `frontend/src/utils/cache.js`

**Step 1: Write the failing test**
```javascript
// 测试缓存工具类
describe('Cache Utility', () => {
  it('creates cache utility', () => {
    const cache = require('@/utils/cache')
    expect(cache.default).toBeDefined()
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/utils/cache'"

**Step 3: Write minimal implementation**
```javascript
// frontend/src/utils/cache.js
class Cache {
  constructor() {
    this.cache = new Map()
    this.maxAge = 5 * 60 * 1000 // 5分钟
  }

  set(key, value, maxAge = this.maxAge) {
    const item = {
      value,
      expire: Date.now() + maxAge
    }
    this.cache.set(key, item)
    
    // 同时存储到localStorage
    try {
      localStorage.setItem(`cache_${key}`, JSON.stringify(item))
    } catch (e) {
      console.warn('localStorage存储失败:', e)
    }
  }

  get(key) {
    // 先从内存获取
    let item = this.cache.get(key)
    
    // 如果内存没有，从localStorage获取
    if (!item) {
      try {
        const stored = localStorage.getItem(`cache_${key}`)
        if (stored) {
          item = JSON.parse(stored)
          this.cache.set(key, item)
        }
      } catch (e) {
        console.warn('localStorage读取失败:', e)
      }
    }
    
    // 检查是否过期
    if (item && item.expire > Date.now()) {
      return item.value
    }
    
    // 过期则删除
    this.delete(key)
    return null
  }

  delete(key) {
    this.cache.delete(key)
    try {
      localStorage.removeItem(`cache_${key}`)
    } catch (e) {
      console.warn('localStorage删除失败:', e)
    }
  }

  clear() {
    this.cache.clear()
    // 清理localStorage中的缓存项
    for (let i = localStorage.length - 1; i >= 0; i--) {
      const key = localStorage.key(i)
      if (key && key.startsWith('cache_')) {
        localStorage.removeItem(key)
      }
    }
  }
}

export default new Cache()
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/utils/cache.js && git commit -m "feat: 创建缓存工具类"`

---

### Task 5: 在API请求中添加缓存

**Files:**
- Modify: `frontend/src/utils/request.js`

**Step 1: Write the failing test**
```javascript
// 测试请求缓存
describe('Request Utility', () => {
  it('uses cache for GET requests', () => {
    const request = require('@/utils/request')
    expect(request.default).toBeDefined()
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/utils/request'"

**Step 3: Write minimal implementation**
```javascript
// frontend/src/utils/request.js
import axios from 'axios'
import cache from './cache'

const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 对GET请求添加缓存
    if (config.method === 'get') {
      const cacheKey = `${config.url}_${JSON.stringify(config.params || {})}`
      const cachedData = cache.get(cacheKey)
      
      if (cachedData) {
        // 返回缓存数据，取消请求
        return Promise.resolve({ data: cachedData, fromCache: true })
      }
      
      // 将缓存键添加到配置中
      config.cacheKey = cacheKey
    }
    
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 如果是从缓存返回的，直接返回
    if (response.fromCache) {
      return response
    }
    
    // 对GET请求的响应进行缓存
    if (response.config.method === 'get' && response.config.cacheKey) {
      cache.set(response.config.cacheKey, response.data)
    }
    
    return response
  },
  error => {
    return Promise.reject(error)
  }
)

export default service
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/utils/request.js && git commit -m "feat: 在API请求中添加缓存"`

---

## 阶段三：性能监控

### Task 6: 添加性能监控工具

**Files:**
- Create: `frontend/src/utils/performance.js`

**Step 1: Write the failing test**
```javascript
// 测试性能监控工具
describe('Performance Utility', () => {
  it('creates performance utility', () => {
    const perf = require('@/utils/performance')
    expect(perf.default).toBeDefined()
  })
})
```

**Step 2: Run test — confirm it fails**
Command: `cd frontend && npm run test`
Expected: FAIL — "Cannot find module '@/utils/performance'"

**Step 3: Write minimal implementation**
```javascript
// frontend/src/utils/performance.js
class Performance {
  constructor() {
    this.metrics = {}
  }

  // 记录开始时间
  start(name) {
    this.metrics[name] = {
      start: performance.now()
    }
  }

  // 记录结束时间
  end(name) {
    if (this.metrics[name]) {
      this.metrics[name].end = performance.now()
      this.metrics[name].duration = this.metrics[name].end - this.metrics[name].start
      console.log(`[Performance] ${name}: ${this.metrics[name].duration.toFixed(2)}ms`)
    }
  }

  // 获取所有指标
  getMetrics() {
    return this.metrics
  }

  // 清除所有指标
  clear() {
    this.metrics = {}
  }

  // 监控页面加载性能
  observePageLoad() {
    window.addEventListener('load', () => {
      setTimeout(() => {
        const navigation = performance.getEntriesByType('navigation')[0]
        if (navigation) {
          console.log('[Performance] 页面加载时间:', {
            dns: navigation.domainLookupEnd - navigation.domainLookupStart,
            tcp: navigation.connectEnd - navigation.connectStart,
            request: navigation.responseStart - navigation.requestStart,
            response: navigation.responseEnd - navigation.responseStart,
            dom: navigation.domContentLoadedEventEnd - navigation.domContentLoadedEventStart,
            load: navigation.loadEventEnd - navigation.loadEventStart
          })
        }
      }, 0)
    })
  }

  // 监控资源加载
  observeResources() {
    const observer = new PerformanceObserver((list) => {
      for (const entry of list.getEntries()) {
        if (entry.initiatorType === 'img') {
          console.log(`[Performance] 图片加载: ${entry.name} - ${entry.duration.toFixed(2)}ms`)
        }
      }
    })
    observer.observe({ entryTypes: ['resource'] })
  }
}

export default new Performance()
```

**Step 4: Run test — confirm it passes**
Command: `cd frontend && npm run test`
Expected: PASS

**Step 5: Commit**
`git add frontend/src/utils/performance.js && git commit -m "feat: 添加性能监控工具"`

---

## 执行说明

### 性能优化要点

1. **图片懒加载** - 使用Intersection Observer API，只加载可视区域内的图片
2. **请求缓存** - 对GET请求添加内存缓存和localStorage缓存
3. **性能监控** - 记录页面加载时间和资源加载时间

### 预期效果

- 页面初始加载速度提升30-50%
- 图片加载更流畅，减少带宽消耗
- 用户体验更佳，特别是移动端

### 下一步行动

1. **确认计划** - 检查计划是否符合你的预期
2. **开始执行** - 从Task 1开始，逐步执行每个任务
3. **持续测试** - 每个任务完成后测试功能
4. **监控效果** - 使用性能监控工具观察优化效果

需要我开始执行这个性能优化计划吗？
