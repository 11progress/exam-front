import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearAuth, getToken } from '../utils/auth'
import type { ApiResult } from '../types/models'

export const http = axios.create({
  baseURL: '',
  timeout: 60000,
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const payload = response.data as ApiResult<unknown> | undefined
    if (payload && typeof payload.code === 'number') {
      if (payload.code === 400) {
        ElMessage.error(payload.message || '请求失败')
        return Promise.reject(new Error(payload.message || '请求失败'))
      }
    }
    return response
  },
  (error) => {
    const msg =
      error?.response?.data?.message ||
      error?.message ||
      '网络错误，请检查后端是否启动'
    ElMessage.error(typeof msg === 'string' ? msg : '网络错误')
    if (error?.response?.status === 401) {
      clearAuth()
    }
    return Promise.reject(error)
  },
)

export function unwrap<T>(response: { data: ApiResult<T> }): T {
  return response.data.data
}
