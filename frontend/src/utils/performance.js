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
