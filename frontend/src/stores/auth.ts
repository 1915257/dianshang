import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import apiClient from '../utils/api'

export interface User {
  id: number
  username: string
  nickname?: string
  email?: string
  phone?: string
  role?: string
}

export interface LoginVO {
  token: string
  userId: number
  username: string
  nickname?: string
  role?: string
  expireTime: number
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const user = ref<User | null>(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => user.value?.username || '')

  function login(loginData: { username: string; password: string }) {
    return apiClient.post<any, any>('/auth/login', loginData)
      .then((res: any) => {
        if (res.code === 200) {
          const loginVO: LoginVO = res.data
          token.value = loginVO.token
          user.value = {
            id: loginVO.userId,
            username: loginVO.username,
            nickname: loginVO.nickname,
            role: loginVO.role
          }
          localStorage.setItem('token', loginVO.token)
          localStorage.setItem('user', JSON.stringify(user.value))
          return res.data
        } else {
          throw new Error(res.message || '登录失败')
        }
      })
  }

  function register(registerData: {
    username: string
    password: string
    email?: string
    phone?: string
    nickname?: string
  }) {
    return apiClient.post<any, any>('/auth/register', registerData)
      .then((res: any) => {
        if (res.code === 200) {
          return res.data
        } else {
          throw new Error(res.message || '注册失败')
        }
      })
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function checkAuth() {
    if (!token.value) {
      return false
    }
    
    try {
      const res: any = await apiClient.get('/auth/validate')
      return res.code === 200 && res.data === true
    } catch (error) {
      logout()
      return false
    }
  }

  async function getCurrentUser() {
    if (!token.value) {
      return null
    }
    
    try {
      const res: any = await apiClient.get('/auth/current')
      if (res.code === 200) {
        user.value = res.data
        localStorage.setItem('user', JSON.stringify(user.value))
        return res.data
      }
      return null
    } catch (error) {
      logout()
      return null
    }
  }

  return {
    token,
    user,
    isLoggedIn,
    username,
    login,
    register,
    logout,
    checkAuth,
    getCurrentUser
  }
})