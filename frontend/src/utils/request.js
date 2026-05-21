import axios from 'axios'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'
import cache from './cache'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const method = config?.method?.toUpperCase() || 'UNKNOWN'
    const url = config?.url || 'unknown'
    console.log('【请求拦截器】发送请求:', method, url, '参数:', config.params || config.data)
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
      console.log('【请求拦截器】添加认证令牌')
    } else if (authStore.tempUserId) {
      config.headers['X-Temp-User-Id'] = authStore.tempUserId
      console.log('【请求拦截器】添加临时用户 ID')
    }

    // 对GET请求添加缓存（只对特定API进行缓存）
    if (config.method === 'get') {
      const cacheableUrls = ['/posts', '/categories', '/tags', '/profile', '/site-config']
      const isCacheable = cacheableUrls.some(url => config.url.includes(url))

      if (isCacheable) {
        const cacheKey = `${config.url}_${JSON.stringify(config.params || {})}`
        const cachedData = cache.get(cacheKey)

        if (cachedData) {
          // 返回缓存数据，取消请求
          return Promise.resolve({
            data: cachedData,
            status: 200,
            statusText: 'OK',
            headers: {},
            config: config,
            fromCache: true
          })
        }

        // 将缓存键添加到配置中
        config.cacheKey = cacheKey
      }
    }

    return config
  },
  error => {
    console.error('【请求拦截器】请求发送失败:', error.message)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const method = response.config?.method?.toUpperCase() || 'UNKNOWN'
    const url = response.config?.url || 'unknown'
    console.log('【响应拦截器】收到响应:', method, url, '状态码:', response.status)

    // 如果是从缓存返回的，直接返回
    if (response.fromCache) {
      console.log('【响应拦截器】使用缓存数据')
      return response.data
    }

    // 如果是模拟的缓存响应对象
    if (response.config && response.config.cacheKey && response.data) {
      console.log('【响应拦截器】使用缓存数据（模拟响应）')
      return response.data
    }

    const res = response.data

    // 【关键修复】如果是上传接口，直接返回原始数据，不进行包装
    if (response.config.url.includes('/upload')) {
      console.log('【响应拦截器】上传接口，直接返回原始数据')
      return res
    }

    // 如果响应是数组或不包含 code 字段，直接返回数据（可能是后端直接返回的列表）
    if (Array.isArray(res) || !res.code) {
      console.log('【响应拦截器】请求成功（直接数据）')
      return { code: 200, message: 'success', data: res }
    }

    // 后端 Result 类使用 code: 200 表示成功
    if (res.code !== 200) {
      const errorMsg = res.message || res.msg || '请求失败'
      console.warn('【响应拦截器】业务逻辑失败:', res.code, errorMsg)
      return Promise.reject(new Error(errorMsg))
    }

    // 对GET请求的响应进行缓存
    if (response.config.method === 'get' && response.config.cacheKey) {
      // 只缓存成功的响应
      if (res.code === 200 || Array.isArray(res) || !res.code) {
        cache.set(response.config.cacheKey, res)
      }
    }

    console.log('【响应拦截器】请求成功:', res.message || '操作成功')
    return res
  },
  error => {
    // 提取具体的错误信息
    let errorMsg = '网络请求失败'
    if (error.response) {
      const { status, data, config } = error.response
      const method = config?.method?.toUpperCase() || 'UNKNOWN'
      const url = config?.url || 'unknown'
      console.warn('【响应拦截器】HTTP错误:', status, '请求:', method, url)

      // 提取业务错误信息
      if (data) {
        errorMsg = data.message || data.msg || `HTTP ${status}`
      } else {
        errorMsg = `HTTP ${status}`
      }

      if (status === 401) {
        console.warn('【响应拦截器】未授权，跳转到登录页面')
        const authStore = useAuthStore()
        authStore.logout()
        router.push('/login')
      } else if (status === 403) {
        errorMsg = '没有权限访问'
      }
    } else if (error.message) {
      errorMsg = error.message
    }

    console.warn('【响应拦截器】错误详情:', errorMsg)
    return Promise.reject(new Error(errorMsg))
  }
)

export default request