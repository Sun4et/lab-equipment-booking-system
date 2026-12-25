import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

function notifyUnauthorized(message) {
  window.dispatchEvent(new CustomEvent('auth-expired', { detail: message }))
}

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res === 'object' && 'code' in res && res.code !== 200) {
      if (res.code === 401) {
        notifyUnauthorized(res.message)
      } else {
        ElMessage.error(res.message || '请求失败')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    if (error.code === 'ERR_CANCELED') {
      return Promise.reject(error)
    }
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络异常，请稍后重试'
    if (status === 401) {
      notifyUnauthorized(message)
    } else if (status === 403) {
      ElMessage.error(message || '权限不足')
    } else if (error.response) {
      ElMessage.error(message)
    } else {
      ElMessage.error('无法连接服务器，请确认后端服务已启动')
    }
    return Promise.reject(error)
  }
)

export default service
