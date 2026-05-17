import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'

describe('auth store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('未登录时 isAuthenticated 为 false', () => {
    const store = useAuthStore()
    expect(store.isAuthenticated).toBe(false)
  })

  it('isAdmin 在 role 为 admin 时返回 true', () => {
    const store = useAuthStore()
    store.role = 'admin'
    expect(store.isAdmin).toBe(true)
  })

  it('isAdmin 在 role 为 user 时返回 false', () => {
    const store = useAuthStore()
    store.role = 'user'
    expect(store.isAdmin).toBe(false)
  })

  it('logout 清除所有状态', () => {
    const store = useAuthStore()
    store.token = 'test-token'
    store.username = 'testuser'
    store.role = 'admin'
    store.logout()
    expect(store.token).toBe('')
    expect(store.username).toBe('')
    expect(store.role).toBe('')
  })
})
