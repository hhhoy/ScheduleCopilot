import axios from 'axios'
import type { AxiosInstance, AxiosError, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/stores/user'

const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  withCredentials: false,
  headers: { 'Content-Type': 'application/json;charset=utf-8' },
})

// ===== Request interceptor: attach Bearer token =====
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const userStore = useUserStore()
    const token = userStore.token || localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error: AxiosError) => {
    console.error('Request failed:', error)
    return Promise.reject(error)
  },
)

// ===== Response interceptor: handle business errors and HTTP errors =====
service.interceptors.response.use(
  (response) => {
    const res = response.data as ResultData
    if (res.code !== 200) {
      if (res.code === 401) {
        ElMessage.error('Session expired, please login again')
        const userStore = useUserStore()
        userStore.logout()
        router.push('/login')
      } else {
        ElMessage.error(res.message || 'Request failed')
      }
      return Promise.reject(new Error(res.message))
    }
    return res.data as unknown
  },
  (error: AxiosError) => {
    if (error.response) {
      const status = error.response.status
      switch (status) {
        case 401:
          ElMessage.error('Session expired, please login again')
          { const us = useUserStore(); us.logout() }
          router.push('/login')
          break
        case 403:
          ElMessage.error('No permission to perform this action')
          break
        case 404:
          ElMessage.error('Requested resource not found')
          break
        case 500:
          ElMessage.error('Internal server error')
          break
        default:
          ElMessage.error(error.message || 'Network error')
      }
    } else {
      ElMessage.error('Network error, please check your connection')
    }
    return Promise.reject(error)
  },
)

export interface ResultData<T = unknown> {
  code: number
  message: string
  data: T
  timestamp: string
}

export default service