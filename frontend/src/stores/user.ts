// ==================== 文件路径：frontend/src/stores/user.ts ====================

import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import type { ScheduleEvent } from '@/types'

/**
 * 用户 Store（Composition API 风格）
 *
 * 管理登录态和用户信息，token 持久化到 localStorage，
 * 页面刷新后自动恢复登录状态。
 */
export const useUserStore = defineStore('user', () => {
  // ==================== State ====================

  /** JWT 令牌（从 localStorage 恢复） */
  const token = ref<string | null>(localStorage.getItem('token'))

  /** 用户信息 */
  const userInfo = ref<{
    id: number
    username: string
    email?: string
    avatar?: string
  } | null>(null)

  // ==================== Getters ====================

  /** 是否已登录（基于 token 是否有效） */
  const isLoggedIn = computed(() => !!token.value)

  // ==================== Actions ====================

  /**
   * 设置 token 并持久化到 localStorage
   */
  function setToken(newToken: string | null) {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  /**
   * 设置用户信息
   */
  function setUserInfo(info: typeof userInfo.value) {
    userInfo.value = info
  }

  /**
   * 清除所有登录态（退出登录）
   */
  function logout() {
    token.value = null
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return {
    // state
    token,
    userInfo,
    // getters
    isLoggedIn,
    // actions
    setToken,
    setUserInfo,
    logout,
  }
})
