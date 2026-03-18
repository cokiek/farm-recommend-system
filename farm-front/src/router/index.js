import Vue from 'vue'
import Router from 'vue-router'

// 导入页面组件
import UserLogin from '@/views/Login'
import UserRegister from '@/views/Register'
import SystemHome from '@/views/Home'
import DataDashboard from '@/views/Dashboard'
import FarmLandManage from '@/views/FarmLand'
import CropManage from '@/views/Crop'

// 导入布局组件
import MainLayout from '@/components/Layout'
import AdminLayout from '@/components/AdminLayout'

Vue.use(Router)

// 用户端路由（使用 MainLayout）
const userRoutes = [
  {
    path: '/',
    name: 'SystemHome',
    component: SystemHome,
    meta: { requiresAuth: true }
  },
  {
    path: '/recommend',
    name: 'Recommend',
    component: () => import('@/views/Recommend'),
    meta: { requiresAuth: true }
  },
  {
    path: '/dashboard',
    name: 'DataDashboard',
    component: DataDashboard,
    meta: { requiresAuth: true }
  },
  {
    path: '/farmland',
    name: 'FarmLandManage',
    component: FarmLandManage,
    meta: { requiresAuth: true }
  },
  {
    path: '/crop',
    name: 'CropManage',
    component: CropManage,
    meta: { requiresAuth: true }
  },
  {
    path: '/favorite',
    name: 'Favorite',
    component: () => import('@/views/Favorite'),
    meta: { requiresAuth: true }
  },
  {
    path: '/feedback',
    name: 'Feedback',
    component: () => import('@/views/Feedback'),
    meta: { requiresAuth: true }
  },
  {
    path: '/planting',
    name: 'Planting',
    component: () => import('@/views/Planting'),
    meta: { requiresAuth: true }
  },
  {
    path: '/cluster',
    name: 'Cluster',
    component: () => import('@/views/Cluster'),
    meta: { requiresAuth: true }
  },
  {
    path: '/ai-assistant',
    name: 'AIAssistant',
    component: () => import('@/views/AIAssistant'),
    meta: { requiresAuth: true, requiresVip: true, title: 'AI助手' }
  },
  {
    path: '/advanced-analysis',
    name: 'AdvancedAnalysis',
    component: () => import('@/views/AdvancedAnalysis'),
    meta: { requiresAuth: true, requiresAdvanced: true, title: '高级数据分析' }
  },
  {
    path: '/feature-engineering',
    name: 'FeatureEngineering',
    component: () => import('@/views/FeatureEngineering'),
    meta: { requiresAuth: true, requiresAdvanced: true, title: '特征工程' }
  }
]

// 管理员端路由（使用 AdminLayout）
const adminRoutes = [
  {
    path: '',
    name: 'AdminDashboard',
    component: () => import('@/views/AdminDashboard'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'users',
    name: 'AdminUsers',
    component: () => import('@/views/UserManage'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'activity',
    name: 'AdminActivity',
    component: () => import('@/views/AdminActivity'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'farmland',
    name: 'AdminFarmland',
    component: FarmLandManage,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'crop',
    name: 'AdminCrop',
    component: CropManage,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'planting',
    name: 'AdminPlanting',
    component: () => import('@/views/Planting'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'feedback',
    name: 'AdminFeedback',
    component: () => import('@/views/Feedback'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'statistics',
    name: 'AdminStatistics',
    component: DataDashboard,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'cluster',
    name: 'AdminCluster',
    component: () => import('@/views/Cluster'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'data-analysis',
    name: 'DataAnalysisAdmin',
    component: () => import('@/views/admin/DataAnalysisAdmin'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '数据分析后台' }
  },
  {
    path: 'logs',
    name: 'AdminLogs',
    component: () => import('@/views/admin/AdminLogs'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '系统日志' }
  }
]

const router = new Router({
  routes: [
    // 用户端（带用户侧边栏布局）
    {
      path: '/',
      component: MainLayout,
      children: userRoutes
    },
    // 管理员端（带管理员侧边栏布局）
    {
      path: '/admin',
      component: AdminLayout,
      children: adminRoutes
    },
    // 登录注册页面（无布局）
    {
      path: '/login',
      name: 'UserLogin',
      component: UserLogin
    },
    {
      path: '/register',
      name: 'UserRegister',
      component: UserRegister
    },
    {
      path: '/admin-login',
      name: 'AdminLogin',
      component: () => import('@/views/AdminLogin')
    },
    // 404重定向
    {
      path: '*',
      redirect: '/login'
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  const role = userInfo.role
  const vipStatus = userInfo.vipStatus

  // 需要登录的页面
  if (to.meta.requiresAuth) {
    if (!token) {
      next('/login')
      return
    }

    // 需要管理员权限
    if (to.meta.requiresAdmin) {
      if (role !== 'ADMIN') {
        Vue.prototype.$message.warning('仅管理员可访问')
        next('/')
        return
      }
    }

    // 需要VIP权限
    if (to.meta.requiresVip) {
      if (role !== 'ADMIN' && !vipStatus) {
        Vue.prototype.$message.warning('AI助手需要VIP权限，请联系管理员升级')
        next('/')
        return
      }
    }

    // 需要高级功能权限（管理员或工厂农场）
    if (to.meta.requiresAdvanced) {
      if (role !== 'ADMIN' && role !== 'FACTORY') {
        Vue.prototype.$message.warning('该功能需要工厂农场账号才能访问')
        next('/')
        return
      }
    }
  }

  next()
})

export default router
