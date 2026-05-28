import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo, login as loginApi, register as registerApi } from '../api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('home_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('home_userInfo') || 'null'))
  const isLogin = ref(!!token.value)

  // 登录
  const login = async (loginData) => {
    const { data } = await loginApi(loginData)
    token.value = data.accessToken
    localStorage.setItem('home_token', data.accessToken)
    if (data.refreshToken) {
      localStorage.setItem('home_refreshToken', data.refreshToken)
    }
    // 登录时返回了userInfo，直接使用
    if (data.userInfo) {
      userInfo.value = data.userInfo
      localStorage.setItem('home_userInfo', JSON.stringify(data.userInfo))
    }
    isLogin.value = true
    return data
  }

  // 注册
  const register = async (registerData) => {
    await registerApi(registerData)
  }

  // 加载用户信息
  const loadUserInfo = async () => {
    try {
      const { data } = await getUserInfo()
      userInfo.value = data
      localStorage.setItem('home_userInfo', JSON.stringify(data))
    } catch (error) {
      console.error('加载用户信息失败:', error)
    }
  }

  // 登出
  const logout = () => {
    token.value = ''
    userInfo.value = null
    isLogin.value = false
    localStorage.removeItem('home_token')
    localStorage.removeItem('home_refreshToken')
    localStorage.removeItem('home_userInfo')
  }

  // 更新用户信息
  const updateUserInfoLocal = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('home_userInfo', JSON.stringify(userInfo.value))
  }
  
  // 设置用户信息
  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('home_userInfo', JSON.stringify(info))
  }

  return {
    token,
    userInfo,
    isLogin,
    login,
    register,
    loadUserInfo,
    logout,
    updateUserInfoLocal,
    setUserInfo
  }
})