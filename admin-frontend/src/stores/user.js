import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as apiLogin, getUserInfo } from '../api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('admin_user_info') || 'null'))

  const login = async (loginForm) => {
    const { data } = await apiLogin(loginForm)
    token.value = data.accessToken
    localStorage.setItem('admin_token', data.accessToken)
    await loadUserInfo()
  }

  const loadUserInfo = async () => {
    try {
      const { data } = await getUserInfo()
      userInfo.value = data
      // 缓存用户信息到 localStorage
      localStorage.setItem('admin_user_info', JSON.stringify(data))
    } catch (error) {
      console.error('加载用户信息失败:', error)
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_user_info')
  }

  return {
    token,
    userInfo,
    login,
    loadUserInfo,
    logout
  }
})
