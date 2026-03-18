/**
 * axios 请求封装
 */
import axios from 'axios'
import { Message } from 'element-ui'
import router from '@/router'

const service = axios.create({
  // 生产环境使用相对路径（通过 Nginx 代理），开发环境使用 localhost
  baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080',
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
service.interceptors.response.use(
  response => response,
  error => {
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/login')
        Message.error('登录已过期，请重新登录')
      } else if (status === 403) {
        // 权限不足提示
        const data = error.response.data
        if (data && data.msg) {
          Message.warning(data.msg)
        } else {
          Message.warning('权限不足，无法访问该功能')
        }
      }
    }
    return Promise.reject(error)
  }
)

export default service
