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
