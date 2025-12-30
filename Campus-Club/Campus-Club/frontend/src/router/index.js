import { createRouter, createWebHashHistory } from 'vue-router'
import store from '../store'

// 公共路由
const publicRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  }
]

// 私有路由
const privateRoutes = [
  {
    path: '/',
    name: 'HomePage',
    component: () => import('../views/HomePage.vue'),
    meta: { title: '首页', requiresAuth: true }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { title: '仪表盘', requiresAuth: true }
  },
  {
    path: '/clubs',
    name: 'Clubs',
    component: () => import('../views/clubs/ClubList.vue'),
    meta: { title: '社团管理', requiresAuth: true }
  },
  {
    path: '/clubs/create',
    name: 'CreateClub',
    component: () => import('../views/clubs/ClubForm.vue'),
    meta: { title: '创建社团', requiresAuth: true }
  },
  {
    path: '/clubs/:id',
    name: 'ClubDetail',
    component: () => import('../views/clubs/ClubDetail.vue'),
    meta: { title: '社团详情', requiresAuth: true }
  },
  {
    path: '/members',
    name: 'Members',
    component: () => import('../views/members/MemberList.vue'),
    meta: { title: '成员管理', requiresAuth: true }
  },
  {
    path: '/members/create',
    name: 'CreateMember',
    component: () => import('../views/members/MemberForm.vue'),
    meta: { title: '添加成员', requiresAuth: true }
  },
  {
    path: '/members/list',
    name: 'MembersList',
    component: () => import('../views/members/MemberList.vue'),
    meta: { title: '成员列表', requiresAuth: true }
  },
  {
    path: '/activities',
    name: 'Activities',
    component: () => import('../views/events/EventList.vue'),
    meta: { title: '活动管理', requiresAuth: true }
  },
  {
    path: '/events/list',
    name: 'EventsList',
    component: () => import('../views/events/EventList.vue'),
    meta: { title: '活动列表', requiresAuth: true }
  },
  {
    path: '/activities/create',
    name: 'CreateActivity',
    component: () => import('../views/events/EventForm.vue'),
    meta: { title: '创建活动', requiresAuth: true }
  },
  {
    path: '/activities/:id',
    name: 'ActivityDetail',
    component: () => import('../views/events/EventDetail.vue'),
    meta: { title: '活动详情', requiresAuth: true }
  },
  {    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/ai-assistant',
    name: 'AiAssistant',
    component: () => import('../views/AiAssistant.vue'),
    meta: { title: 'AI助手', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes: [...publicRoutes, ...privateRoutes]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 校园社团信息管理系统`
  } else {
    document.title = '校园社团信息管理系统'
  }

  // 检查是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!store.getters.isLoggedIn) {
      // 未登录，重定向到登录页
      next({ name: 'Login' })
    } else {
      // 已登录，继续访问
      next()
    }
  } else {
    // 公共路由，直接访问
    next()
  }
})

export default router

