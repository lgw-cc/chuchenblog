const lazyLoad = {
  mounted(el, binding) {
    const { value } = binding
    if (!value) return

    // 设置占位符
    el.src = 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7'
    el.style.background = '#f0f0f0'
    el.style.transition = 'opacity 0.3s ease'
    el.style.opacity = '0.5'

    // 创建观察器
    const observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          const img = entry.target
          img.src = value
          img.onload = () => {
            img.style.background = 'transparent'
            img.style.opacity = '1'
          }
          img.onerror = () => {
            // 图片加载失败时，尝试使用原始URL
            img.src = value
            img.style.background = 'transparent'
            img.style.opacity = '1'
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
