// 导入Vue核心库
import Vue from 'vue'
// 导入根组件
import App from './App.vue'
// 导入Element UI组件库和样式
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
// 导入axios网络请求库
import axios from 'axios'
// 导入路由
import router from './router'

// 关闭Vue生产提示
Vue.config.productionTip = false
// 注册Element UI
Vue.use(ElementUI)

// 创建axios实例
// 生产环境使用相对路径（通过 Nginx 代理），开发环境使用 localhost
const isProduction = process.env.VUE_APP_API_BASE_URL === '/api';
const http = axios.create({
  baseURL: isProduction ? '/api' : (process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080'),
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器：自动携带JWT Token
http.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器：统一处理401和错误
http.interceptors.response.use(
  response => response,
  error => {
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        // 防止重复导航到当前路由
        if (router.currentRoute.path !== '/login') {
          router.push('/login')
        }
        Vue.prototype.$message.error('登录已过期，请重新登录')
      }
    }
    return Promise.reject(error)
  }
)

Vue.prototype.$axios = http

// 路由守卫：验证登录状态
router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (token) {
      // 管理员页面权限检查
      if (to.meta.requiresAdmin) {
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
        if (userInfo.role === 'ADMIN') {
          next()
        } else {
          Vue.prototype.$message.warning('需要管理员权限')
          // 防止重复导航
          if (router.currentRoute.path !== '/admin-login') {
            next('/admin-login')
          } else {
            next(false)
          }
        }
      } else {
        next()
      }
    } else {
      // 根据目标路径跳转到对应登录页，防止重复导航
      if (to.path.startsWith('/admin')) {
        if (router.currentRoute.path !== '/admin-login') {
          next({ path: '/admin-login' })
        } else {
          next(false)
        }
      } else {
        if (router.currentRoute.path !== '/login') {
          next({ path: '/login' })
        } else {
          next(false)
        }
      }
      Vue.prototype.$message.warning('请先登录')
    }
  } else {
    next()
  }
})

// 创建Vue实例
new Vue({
  el: '#app',
  router,
  render: h => h(App)
})
