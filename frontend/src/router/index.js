import { createRouter, createWebHistory } from 'vue-router'
import axios from 'axios'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/cities', name: 'Cities', component: () => import('../views/Cities.vue') },
  { path: '/cities/:id', name: 'CityDetail', component: () => import('../views/CityDetail.vue') },
  { path: '/spot/:id', name: 'SpotDetail', component: () => import('../views/SpotDetail.vue') },
  { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { requiresAuth: true } },
  { path: '/announcements', name: 'Announcements', component: () => import('../views/Announcements.vue') },
  { path: '/foods', name: 'Foods', component: () => import('../views/Foods.vue') },
  { path: '/hotels', name: 'Hotels', component: () => import('../views/Hotels.vue') },
  { path: '/tip', name: 'Tip', component: () => import('../views/TipPage.vue') },
  { path: '/forum', name: 'Forum', component: () => import('../views/Forum.vue') },
  { path: '/ai-tools', name: 'AiTools', component: () => import('../views/AiTools.vue') },
  { path: '/trip-planner', redirect: { path: '/ai-tools', query: { tab: 'trip' } } },
  { path: '/composite', redirect: { path: '/ai-tools', query: { tab: 'composite' } } },
  { path: '/user/:id', name: 'UserProfile', component: () => import('../views/UserProfile.vue') },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('../admin/views/Login.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../admin/components/Layout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to, from) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('userInfo') || 'null')
  
  if (token) {
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
  } else {
    delete axios.defaults.headers.common['Authorization']
  }
  
  if (to.meta.requiresAuth && !token) {
    return '/login'
  }
  
  if (to.meta.requiresAdmin) {
    const userRole = user?.role?.toLowerCase() || ''
    if (!user || (userRole !== '管理员' && userRole !== 'admin')) {
      return '/'
    }
  }
  
  return true
})

export default router