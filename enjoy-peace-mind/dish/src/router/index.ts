import { createRouter ,createWebHashHistory} from 'vue-router'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    // 登录页面
    { 
      path: '/login',
      component: () => import('../views/Login.vue'),
      meta: { requiresAuth: false }
    },
    // 主布局（包含侧边栏和顶部）
    { 
      path: '/',
      component: () => import('../views/MainLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        // 设备管理
        { 
          path: 'device',
          component: () => import('../views/DeviceManagement.vue')
        },
        // 用户管理
        { 
          path: 'user',
          component: () => import('../views/UserManagement.vue')
        },
        // 轨迹查询
        { 
          path: 'track',
          component: () => import('../views/TrackQuery.vue')
        },
        // 百度地图
        { 
          path: 'map',
          component: () => import('../views/MapView.vue')
        },
        // 数据可视化
        {
          path: 'visualization',
          component: () => import('../views/DataVisualization.vue')
        },
        // 支持库管理
        {
          path: 'library',
          component: () => import('../views/LibraryManagement.vue')
        },
        // 默认重定向到设备管理
        { 
          path: '',
          redirect: '/device'
        }
      ]
    },
    // 404页面
    { 
      path: '/:pathMatch(.*)*',
      redirect: '/device'
    }
  ]
})

// 路由守卫，处理登录验证
router.beforeEach((to, _from, next) => {
  const isLoggedIn = localStorage.getItem('token')
  
  // 如果页面需要认证且用户未登录，重定向到登录页
  if (to.matched.some(record => record.meta.requiresAuth) && !isLoggedIn) {
    next('/login')
  } 
  // 如果用户已登录且访问登录页，重定向到设备管理
  else if (to.path === '/login' && isLoggedIn) {
    next('/device')
  } 
  // 其他情况正常跳转
  else {
    next()
  }
})

export default router