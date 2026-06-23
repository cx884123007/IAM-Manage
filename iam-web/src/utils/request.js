import axios from 'axios'
import { getToken, setToken, getRefreshToken, removeToken, removeRefreshToken } from './auth'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api/v1',
  timeout: 15000
})

// Request interceptor
service.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// Response interceptor
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  async error => {
    if (error.response) {
      const { status } = error.response
      
      if (status === 401) {
        // Try to refresh token
        const refreshToken = getRefreshToken()
        if (refreshToken) {
          try {
            const res = await axios.post('/api/v1/auth/refresh', {}, {
              headers: { 'Authorization': `Bearer ${refreshToken}` }
            })
            if (res.data.code === 200) {
              const { accessToken, refreshToken: newRefreshToken } = res.data.data
              setToken(accessToken)
              setRefreshToken(newRefreshToken)
              // Retry original request
              error.config.headers['Authorization'] = `Bearer ${accessToken}`
              return service(error.config)
            }
          } catch (e) {
            // Refresh failed, redirect to login
          }
        }
        
        removeToken()
        removeRefreshToken()
        ElMessage.error('登录已过期，请重新登录')
        router.push('/login')
      } else if (status === 403) {
        ElMessage.error('没有操作权限')
      } else if (status === 500) {
        ElMessage.error('服务器异常')
      }
    } else {
      ElMessage.error('网络异常，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default service
