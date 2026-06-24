import { ref, computed } from 'vue'

// 响应式的认证状态
const token = ref(localStorage.getItem('token'))
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

// 导出computed用于组件使用
export const isLoggedIn = computed(() => !!token.value)
export const currentUser = computed(() => userInfo.value)
export const username = computed(() => userInfo.value?.username || '用户')
export const userRole = computed(() => userInfo.value?.role?.toLowerCase() || '')
export const isAdmin = computed(() => userRole.value === 'admin' || userRole.value === '管理员')

export function getAuthHeaders() {
  const savedToken = localStorage.getItem('token')
  return savedToken ? { Authorization: `Bearer ${savedToken}` } : {}
}

// 设置登录状态
export function setAuth(newToken, newUserInfo) {
  token.value = newToken
  userInfo.value = newUserInfo
  
  if (newToken) {
    localStorage.setItem('token', newToken)
  } else {
    localStorage.removeItem('token')
  }
  
  if (newUserInfo) {
    localStorage.setItem('userInfo', JSON.stringify(newUserInfo))
    // 同时保存兼容旧代码的单独字段
    localStorage.setItem('username', newUserInfo.username || '')
    localStorage.setItem('role', newUserInfo.role || '')
    if (newUserInfo.userId) localStorage.setItem('userId', newUserInfo.userId)
    if (newUserInfo.nickname) localStorage.setItem('nickname', newUserInfo.nickname)
  } else {
    localStorage.removeItem('userInfo')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('userId')
    localStorage.removeItem('nickname')
  }
}

// 清除登录状态（退出登录）
export function clearAuth() {
  token.value = null
  userInfo.value = null
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
  localStorage.removeItem('userId')
  localStorage.removeItem('nickname')
}

// 初始化（页面加载时检查）
export function initAuth() {
  const savedToken = localStorage.getItem('token')
  const savedUserInfoStr = localStorage.getItem('userInfo')
  
  if (savedToken) {
    token.value = savedToken
  }
  
  if (savedUserInfoStr) {
    try {
      userInfo.value = JSON.parse(savedUserInfoStr)
    } catch (e) {
      console.error('解析userInfo失败', e)
    }
  }
}
