<template>
  <transition name="navbar-switch" mode="out-in">
    <nav
      v-if="!hideNav && !cityMode?.active"
      key="global-navbar"
      class="navbar"
      :class="{ 'scrolled': isScrolled }"
    >
      <div class="nav-container">
        <!-- 左区：Logo + 导航 -->
        <div class="nav-left">
          <router-link to="/" class="logo">
            <span class="logo-icon">🌊</span>
            <span class="logo-text">广西旅游</span>
          </router-link>
          <div class="nav-links">
            <router-link to="/" class="nav-link" exact-active-class="active">首页</router-link>
            <router-link to="/cities" class="nav-link" active-class="active">城市</router-link>
            <router-link to="/foods" class="nav-link" active-class="active">美食</router-link>
            <router-link to="/hotels" class="nav-link" active-class="active">酒店</router-link>
            <router-link to="/forum" class="nav-link" active-class="active">社区</router-link>
            <router-link to="/ai-tools" class="nav-link" active-class="active">AI工具</router-link>
          </div>
        </div>

        <!-- 右区：搜索 + 铃铛 + 用户 -->
        <div class="nav-right">
          <div class="search-wrapper" v-click-outside="closeDropdown">
            <el-input
              v-model="searchQuery"
              placeholder="搜索景点、城市..."
              class="search-input"
              :prefix-icon="Search"
              @input="handleInput"
              @keyup.enter="handleSearch"
              @focus="showDropdown = true"
              clearable
            />
            <div v-if="showDropdown && searchQuery && searchResults.length > 0" class="search-dropdown">
              <div class="dropdown-header">
                <span>搜索结果</span>
                <span class="result-count">共 {{ searchResults.length }} 条</span>
              </div>
              <div class="dropdown-content">
                <div v-if="spotResults.length > 0" class="result-section">
                  <div class="section-title">
                    <el-icon><Picture /></el-icon>
                    <span>景点</span>
                  </div>
                  <div v-for="spot in spotResults.slice(0, 3)" :key="'spot-' + spot.id" class="result-item" @click="selectResult('spot', spot)">
                    <div class="result-image"><img :src="getSpotImage(spot)" :alt="spot.name" /></div>
                    <div class="result-info">
                      <div class="result-name">{{ spot.name }}</div>
                      <div class="result-desc">{{ getCityName(spot.cityId) }}</div>
                    </div>
                  </div>
                </div>
                <div v-if="cityResults.length > 0" class="result-section">
                  <div class="section-title">
                    <el-icon><Location /></el-icon>
                    <span>城市</span>
                  </div>
                  <div v-for="city in cityResults.slice(0, 2)" :key="'city-' + city.id" class="result-item" @click="selectResult('city', city)">
                    <div class="result-icon">{{ getCityIcon(city.id) }}</div>
                    <div class="result-info">
                      <div class="result-name">{{ city.name }}</div>
                      <div class="result-desc">{{ city.spotCount || 0 }} 个景点</div>
                    </div>
                  </div>
                </div>
                <div v-if="tagResults.length > 0" class="result-section">
                  <div class="section-title">
                    <el-icon><Tickets /></el-icon>
                    <span>标签</span>
                  </div>
                  <div v-for="tag in tagResults.slice(0, 3)" :key="'tag-' + tag" class="result-item" @click="selectResult('tag', { name: tag })">
                    <div class="result-icon">#</div>
                    <div class="result-info">
                      <div class="result-name">{{ tag }}</div>
                      <div class="result-desc">{{ getTagCount(tag) }} 个景点</div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="dropdown-footer" @click="handleSearch">
                <el-icon><Search /></el-icon>
                <span>搜索 "{{ searchQuery }}" 的更多内容</span>
              </div>
            </div>
          </div>

          <div class="notification-wrap" v-click-outside="closeNotifications">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="bell-badge">
              <button class="icon-btn" @click="toggleNotifications" title="消息">
                <el-icon :size="20"><Bell /></el-icon>
              </button>
            </el-badge>
            <transition name="notify-fade">
              <div v-if="showNotifications" class="notification-dropdown">
                <div class="notify-header">
                  <span class="notify-title">消息中心</span>
                  <button class="mark-read-btn" @click="markAllRead">全部已读</button>
                </div>
                <div class="notify-tabs">
                  <button :class="['notify-tab', { active: notifyTab === 'system' }]" @click="notifyTab = 'system'">
                    系统通知
                    <span v-if="systemUnreadCount > 0" class="tab-badge">{{ systemUnreadCount }}</span>
                  </button>
                  <button :class="['notify-tab', { active: notifyTab === 'interactive' }]" @click="notifyTab = 'interactive'">
                    互动消息
                    <span v-if="interactiveUnreadCount > 0" class="tab-badge">{{ interactiveUnreadCount }}</span>
                  </button>
                </div>
                <div class="notify-list">
                  <div v-if="filteredNotifications.length === 0" class="notify-empty">
                    <el-icon :size="36"><Bell /></el-icon>
                    <p>{{ notifyTab === 'system' ? '暂无系统通知' : '暂无互动消息' }}</p>
                  </div>
                  <div v-for="item in filteredNotifications" :key="item.type + '-' + item.id" class="notify-item" :class="{ unread: !item.isRead }" @click="handleNotifyClick(item)">
                    <span class="notify-icon">{{ item.icon }}</span>
                    <div class="notify-body">
                      <div class="notify-item-title">
                        {{ item.title }}
                        <span v-if="item.triggerUser" class="trigger-user">{{ item.triggerUser }}</span>
                      </div>
                      <div class="notify-item-content">{{ item.content }}</div>
                      <div class="notify-item-time">{{ formatRelativeTime(item.time) }}</div>
                    </div>
                    <span v-if="!item.isRead" class="unread-dot"></span>
                  </div>
                </div>
                <div class="notify-footer" @click="viewAll">
                  查看全部消息
                  <el-icon :size="14"><ArrowRight /></el-icon>
                </div>
              </div>
            </transition>
          </div>

          <div v-if="isLoggedIn" class="user-menu">
            <el-dropdown trigger="click">
              <span class="user-trigger">
                <el-avatar :size="34" class="user-avatar">{{ username?.charAt(0)?.toUpperCase() }}</el-avatar>
                <span class="username">{{ username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="isAdmin" @click="router.push('/admin')">管理后台</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          <el-button v-else type="primary" @click="$router.push('/login')" class="login-btn glass-btn glass-btn-primary glass-btn-round">
            登录
          </el-button>
        </div>
      </div>
    </nav>

    <nav
      v-else-if="!hideNav"
      key="city-navbar"
      class="navbar city-navbar"
      :class="{ 'scrolled': isScrolled }"
    >
      <div class="nav-container city-nav">
        <button class="city-back-btn" @click="cityMode.onBack?.()">
          <span class="city-back-icon">←</span>
          <span>返回{{ cityMode.isDistrict ? '市级' : '全省' }}地图</span>
        </button>

        <button class="city-location-btn" @click="cityMode.onToggleSpots?.()">
          <span class="city-location-icon">📍</span>
          <span class="city-location-name">{{ cityMode.cityName }}</span>
          <span class="city-spot-count">{{ cityMode.spotCount }} 个景点</span>
          <span class="city-dropdown-icon" :class="{ open: cityMode.spotsOpen }">▼</span>
        </button>
      </div>
    </nav>
  </transition>
</template>

<script setup>
const props = defineProps({
  hideNav: { type: Boolean, default: false },
  cityMode: { type: Object, default: null }
})

import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Location, Picture, Tickets, Bell, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { isLoggedIn, username, currentUser, isAdmin, clearAuth } from '../utils/auth'

const router = useRouter()
const isScrolled = ref(false)
let notificationTimer = null
const searchQuery = ref('')
const showDropdown = ref(false)

const showNotifications = ref(false)
const notifyTab = ref('system')
const notifications = ref([])
const unreadCount = ref(0)

const systemUnreadCount = computed(() => notifications.value.filter(n => n.type === 'system' && !n.isRead).length)
const interactiveUnreadCount = computed(() => notifications.value.filter(n => n.type === 'interactive' && !n.isRead).length)
const filteredNotifications = computed(() => notifications.value.filter(n => n.type === notifyTab.value).slice(0, 10))

const allSpots = ref([])
const allCities = ref([])
const allTags = ref([])

const searchResults = computed(() => {
  if (!searchQuery.value) return []
  const q = searchQuery.value.toLowerCase()
  const r = []
  allSpots.value.forEach(s => { if (s.name.toLowerCase().includes(q)) r.push({ type: 'spot', data: s }) })
  allCities.value.forEach(c => { if (c.name.toLowerCase().includes(q)) r.push({ type: 'city', data: c }) })
  allTags.value.forEach(t => { if (t.toLowerCase().includes(q)) r.push({ type: 'tag', data: t }) })
  return r
})

const spotResults = computed(() => searchResults.value.filter(r => r.type === 'spot').map(r => r.data))
const cityResults = computed(() => searchResults.value.filter(r => r.type === 'city').map(r => r.data))
const tagResults = computed(() => searchResults.value.filter(r => r.type === 'tag').map(r => r.data))

const handleScroll = () => { isScrolled.value = window.scrollY > 50 }

const loadSearchData = async () => {
  try {
    const [spotsRes, citiesRes] = await Promise.all([axios.get('/api/spots'), axios.get('/api/cities')])
    allSpots.value = spotsRes.data
    allCities.value = citiesRes.data
    const tagSet = new Set()
    spotsRes.data.forEach(s => {
      if (s.tags) (typeof s.tags === 'string' ? JSON.parse(s.tags) : s.tags).forEach(t => tagSet.add(t))
    })
    allTags.value = Array.from(tagSet)
  } catch (e) { console.error('加载搜索数据失败', e) }
}

const handleInput = () => { showDropdown.value = true }
const closeDropdown = () => { showDropdown.value = false }

const getSpotImage = (spot) => {
  if (!spot.images) return ''
  const images = typeof spot.images === 'string' ? JSON.parse(spot.images) : spot.images
  return images[0] || ''
}

const getCityIcon = (id) => ({ 1:'🏔️',2:'🌳',3:'🌊',4:'🏖️',5:'🏛️',6:'⛰️',7:'🎨',8:'🌸',9:'🦐',10:'🏝️',11:'🌺',12:'💧',13:'🌾',14:'🏞️' }[id] || '🌟')

const getCityName = (cityId) => { const c = allCities.value.find(c => c.id === cityId); return c ? c.name : '' }

const getTagCount = (tagName) => allSpots.value.filter(s => {
  if (!s.tags) return false
  return (typeof s.tags === 'string' ? JSON.parse(s.tags) : s.tags).includes(tagName)
}).length

const logSearch = async (keyword) => {
  if (!keyword || !keyword.trim()) return
  try {
    const userId = currentUser.value?.id || currentUser.value?.userId || null
    await axios.post('/api/posts/search-log', { keyword: keyword.trim(), userId })
  } catch (e) { /* 静默 */ }
}

const selectResult = (type, item) => {
  const keyword = item?.name || ''
  if (keyword) logSearch(keyword)
  if (type === 'spot') router.push(`/spot/${item.id}`)
  else if (type === 'city') router.push(`/city/${item.id}`)
  else if (type === 'tag') router.push({ path: '/cities', query: { tag: item.name } })
  searchQuery.value = ''
  showDropdown.value = false
}

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    logSearch(searchQuery.value)
    router.push({ path: '/cities', query: { search: searchQuery.value } })
    searchQuery.value = ''
    showDropdown.value = false
  }
}

const handleLogout = () => {
  clearAuth()
  delete axios.defaults.headers.common['Authorization']
  ElMessage.success('已退出登录')
  router.push('/')
}

// ========== 通知 ==========
const READ_IDS_KEY = 'notify_read_ids'
const loadReadIds = () => { try { return new Set(JSON.parse(localStorage.getItem(READ_IDS_KEY) || '[]')) } catch { return new Set() } }
const readIds = ref(loadReadIds())
const saveReadIds = () => { localStorage.setItem(READ_IDS_KEY, JSON.stringify([...readIds.value])) }
const notifyKey = (n) => `${n.type}-${n.id}`
const applyReadStatus = (list) => { list.forEach(n => { n.isRead = readIds.value.has(notifyKey(n)) }) }

const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value
  if (showNotifications.value && notifications.value.length === 0) fetchNotifications()
}
const closeNotifications = () => { showNotifications.value = false }

const fetchNotifications = async () => {
  try {
    const userId = currentUser.value?.id || currentUser.value?.userId || null
    const res = await axios.get('/api/notifications', { params: userId ? { userId } : {} })
    notifications.value = res.data.notifications || []
    applyReadStatus(notifications.value)
    unreadCount.value = notifications.value.filter(n => !n.isRead).length
  } catch (e) { console.error('获取通知失败', e) }
}

const markAllRead = () => {
  notifications.value.forEach(n => { readIds.value.add(notifyKey(n)); n.isRead = true })
  unreadCount.value = 0
  saveReadIds()
}

const handleNotifyClick = (item) => {
  readIds.value.add(notifyKey(item))
  item.isRead = true
  unreadCount.value = notifications.value.filter(n => !n.isRead).length
  saveReadIds()
  if (item.link) router.push(item.link)
  showNotifications.value = false
}

const viewAll = () => {
  showNotifications.value = false
  router.push(notifyTab.value === 'system' ? '/announcements' : '/forum')
}

const formatRelativeTime = (dateStr) => {
  if (!dateStr) return ''
  const diff = Math.floor((new Date() - new Date(dateStr)) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  if (diff < 604800) return Math.floor(diff / 86400) + '天前'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

const vClickOutside = {
  mounted(el, binding) {
    el.clickOutsideEvent = (event) => { if (!(el === event.target || el.contains(event.target))) binding.value() }
    document.addEventListener('click', el.clickOutsideEvent)
  },
  unmounted(el) { document.removeEventListener('click', el.clickOutsideEvent) }
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
  loadSearchData()
  if (isLoggedIn.value) fetchNotifications()
  notificationTimer = setInterval(() => { if (isLoggedIn.value) fetchNotifications() }, 60000)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
  if (notificationTimer) { clearInterval(notificationTimer); notificationTimer = null }
})
</script>

<style scoped>
/* ========== 导航栏容器 ========== */
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: rgba(15, 23, 42, 0.35);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  transition: all 0.35s ease;
  padding: 18px 0;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.2);
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
  will-change: background, padding;
  transform: translateZ(0);
}

.navbar.scrolled {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  box-shadow: 0 2px 24px rgba(0, 0, 0, 0.08);
  padding: 10px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.city-navbar {
  top: 12px;
  left: 16px;
  right: 16px;
  width: auto;
  max-width: 1680px;
  margin: 0 auto;
  padding: 14px 0;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 16px;
  box-shadow: 0 14px 40px rgba(15, 23, 42, 0.22), inset 0 1px 0 rgba(255, 255, 255, 0.14);
  overflow: visible;
}

.city-navbar.scrolled {
  padding: 10px 0;
  border: 1px solid rgba(255, 255, 255, 0.55);
  border-radius: 16px;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 48px;
}

.city-nav {
  max-width: none;
  min-height: 44px;
}

.city-back-btn,
.city-location-btn {
  display: flex;
  align-items: center;
  min-height: 44px;
  color: rgba(255, 255, 255, 0.93);
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 50px;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.18);
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.15);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.city-back-btn {
  gap: 10px;
  padding: 8px 18px;
  font-size: 15px;
  font-weight: 600;
}

.city-location-btn {
  gap: 10px;
  padding: 7px 16px;
  font-size: 14px;
  font-weight: 600;
}

.city-back-btn:hover,
.city-location-btn:hover {
  color: white;
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.35);
  transform: translateY(-1px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15), inset 0 1px 0 rgba(255, 255, 255, 0.28);
}

.city-back-icon {
  font-size: 18px;
  transition: transform 0.3s ease;
}

.city-back-btn:hover .city-back-icon {
  transform: translateX(-2px);
}

.city-location-icon {
  font-size: 16px;
}

.city-location-name {
  color: white;
}

.city-spot-count {
  padding: 3px 10px;
  color: rgba(255, 255, 255, 0.82);
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 16px;
  font-size: 12px;
}

.city-dropdown-icon {
  color: rgba(255, 255, 255, 0.72);
  font-size: 10px;
  transition: transform 0.3s ease;
}

.city-dropdown-icon.open {
  transform: rotate(180deg);
}

/* ========== 左区：Logo + 导航链接 ========== */
.nav-left {
  display: flex;
  align-items: center;
  gap: 24px;
  flex-shrink: 0;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  color: white;
  transition: transform 0.3s;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.logo:hover { transform: scale(1.04); }

.navbar.scrolled .logo { color: #1e3a8a; text-shadow: none; }

.logo-icon {
  font-size: 32px;
  filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.3));
  transition: filter 0.3s;
}

.navbar.scrolled .logo-icon { filter: drop-shadow(0 1px 3px rgba(0, 0, 0, 0.1)); }

.logo-text {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 1px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 6px;
  position: relative;
  z-index: 1;
}

.nav-link {
  text-decoration: none;
  color: rgba(255, 255, 255, 0.93);
  font-size: 14px;
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 50px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.15);
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.18);
  white-space: nowrap;
}

.navbar.scrolled .nav-link {
  color: #475569;
  text-shadow: none;
  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03), inset 0 1px 0 rgba(255, 255, 255, 0.5);
}

.nav-link:hover,
.nav-link.active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border-color: rgba(255, 255, 255, 0.35);
  transform: translateY(-1px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15), inset 0 1px 0 rgba(255, 255, 255, 0.28);
}

.navbar.scrolled .nav-link:hover,
.navbar.scrolled .nav-link.active {
  background: rgba(255, 255, 255, 0.85);
  color: #1e40af;
  border-color: rgba(59, 130, 246, 0.25);
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.15), inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

/* ========== 右区：搜索 + 铃铛 + 用户 ========== */
.nav-right {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}

.search-wrapper {
  position: relative;
  width: 260px;
}

.search-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.1);
  border: 1.5px solid rgba(255, 255, 255, 0.18);
  border-radius: 50px;
  backdrop-filter: blur(12px) saturate(180%);
  -webkit-backdrop-filter: blur(12px) saturate(180%);
  padding: 6px 18px;
  height: 44px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.12);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.search-input :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 0.16);
  border-color: rgba(255, 255, 255, 0.38);
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.14), inset 0 1px 0 rgba(255, 255, 255, 0.22);
  transform: translateY(-1px);
}

.search-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.24);
  border-color: rgba(255, 255, 255, 0.55);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.1), 0 12px 40px rgba(0, 0, 0, 0.2), inset 0 1px 0 rgba(255, 255, 255, 0.25);
  transform: translateY(-1px);
}

.search-input :deep(.el-input__inner) { color: white; font-size: 14px; }
.search-input :deep(.el-input__inner::placeholder) { color: rgba(255, 255, 255, 0.5); }
.search-input :deep(.el-input__prefix) { color: rgba(255, 255, 255, 0.6); transition: color 0.3s; }
.search-input :deep(.el-input__wrapper.is-focus .el-input__prefix) { color: rgba(255, 255, 255, 0.95); }
.search-input :deep(.el-input__suffix) { color: rgba(255, 255, 255, 0.4); }
.search-input :deep(.el-input__suffix:hover) { color: rgba(255, 255, 255, 0.8); }

.navbar.scrolled .search-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.7);
  border: 1.5px solid rgba(0, 0, 0, 0.08);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04), inset 0 1px 0 rgba(255, 255, 255, 0.6);
}

.navbar.scrolled .search-input :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 0.85);
  border-color: rgba(59, 130, 246, 0.25);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.navbar.scrolled .search-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.95);
  border-color: rgba(59, 130, 246, 0.45);
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.08), 0 12px 40px rgba(59, 130, 246, 0.18), inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.navbar.scrolled .search-input :deep(.el-input__inner) { color: #1e293b; }
.navbar.scrolled .search-input :deep(.el-input__inner::placeholder) { color: #94a3b8; }
.navbar.scrolled .search-input :deep(.el-input__prefix) { color: #94a3b8; }
.navbar.scrolled .search-input :deep(.el-input__wrapper.is-focus .el-input__prefix) { color: #3b82f6; }
.navbar.scrolled .search-input :deep(.el-input__suffix) { color: #94a3b8; }

/* ========== 搜索下拉 ========== */
.search-dropdown {
  position: absolute;
  top: calc(100% + 10px);
  left: 0;
  right: 0;
  background: radial-gradient(ellipse 80% 60% at 50% 0%, rgba(255,255,255,0.08) 0%, transparent 100%), rgba(255,255,255,0.16);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  border: 1px solid rgba(255,255,255,0.25);
  border-radius: 22px;
  box-shadow: 0 24px 64px rgba(0,0,0,0.12), inset 0 1px 0 rgba(255,255,255,0.3);
  overflow: hidden;
  z-index: 1001;
  animation: dropdownIn 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes dropdownIn { from { opacity: 0; transform: translateY(-6px) scale(0.98); } to { opacity: 1; transform: translateY(0) scale(1); } }

.dropdown-header { display: flex; justify-content: space-between; align-items: center; padding: 13px 18px; border-bottom: 1px solid rgba(255,255,255,0.12); background: rgba(255,255,255,0.05); font-size: 13px; color: #64748b; font-weight: 500; }
.result-count { color: #6366f1; font-weight: 600; font-size: 12px; }
.dropdown-content { max-height: 360px; overflow-y: auto; }
.result-section { border-bottom: 1px solid rgba(255,255,255,0.06); }
.result-section:last-child { border-bottom: none; }

.section-title { display: flex; align-items: center; gap: 6px; padding: 10px 18px 4px; font-size: 12px; color: #94a3b8; font-weight: 600; }
.section-title .el-icon { font-size: 14px; color: #6366f1; }

.result-item { display: flex; align-items: center; gap: 10px; padding: 9px 18px; cursor: pointer; transition: background 0.2s; }
.result-item:hover { background: rgba(255,255,255,0.1); }

.result-image { width: 48px; height: 36px; border-radius: 8px; overflow: hidden; flex-shrink: 0; background: rgba(255,255,255,0.1); }
.result-image img { width: 100%; height: 100%; object-fit: cover; }

.result-icon { width: 36px; height: 36px; border-radius: 8px; background: rgba(255,255,255,0.12); border: 1px solid rgba(255,255,255,0.15); display: flex; align-items: center; justify-content: center; font-size: 16px; flex-shrink: 0; }

.result-info { flex: 1; min-width: 0; }
.result-name { font-size: 13px; color: #1e293b; font-weight: 600; margin-bottom: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.result-desc { font-size: 12px; color: #94a3b8; }

.dropdown-footer { display: flex; align-items: center; justify-content: center; gap: 6px; padding: 12px 18px; border-top: 1px solid rgba(255,255,255,0.1); background: rgba(255,255,255,0.05); cursor: pointer; transition: all 0.2s; color: #64748b; font-size: 13px; font-weight: 500; }
.dropdown-footer:hover { background: rgba(255,255,255,0.15); color: #4f46e5; gap: 10px; }

.dropdown-content::-webkit-scrollbar { width: 4px; }
.dropdown-content::-webkit-scrollbar-track { background: transparent; margin: 6px 0; }
.dropdown-content::-webkit-scrollbar-thumb { background: rgba(255,255,255,0.2); border-radius: 2px; }
.dropdown-content { scrollbar-width: thin; scrollbar-color: rgba(255,255,255,0.2) transparent; }

/* ========== 工具按钮 ========== */
.icon-btn {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  color: rgba(255, 255, 255, 0.92);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.2);
}

.icon-btn:hover {
  background: rgba(255, 255, 255, 0.22);
  border-color: rgba(255, 255, 255, 0.45);
  transform: scale(1.06);
  box-shadow: 0 6px 22px rgba(0, 0, 0, 0.12), inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.navbar.scrolled .icon-btn { color: #475569; border-color: rgba(148,163,184,0.25); background: rgba(255,255,255,0.55); box-shadow: 0 2px 8px rgba(0,0,0,0.03), inset 0 1px 0 rgba(255,255,255,0.5); }
.navbar.scrolled .icon-btn:hover { background: rgba(255,255,255,0.75); color: #4f46e5; border-color: rgba(99,102,241,0.35); box-shadow: 0 6px 22px rgba(99,102,241,0.12), inset 0 1px 0 rgba(255,255,255,0.7); }

.notification-wrap { position: relative; }

.bell-badge :deep(.el-badge__content) {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  border: 2px solid #fff;
  font-weight: 700;
  font-size: 10px;
  height: 18px; min-width: 18px; line-height: 14px; padding: 0 4px;
  border-radius: 9px;
  box-shadow: 0 2px 8px rgba(239,68,68,0.45);
  right: -3px; top: -3px;
}

.navbar.scrolled .bell-badge :deep(.el-badge__content) { border-color: rgba(255,255,255,0.9); }

/* ========== 用户菜单 ========== */
.user-menu { display: flex; align-items: center; }

.user-trigger {
  display: flex; align-items: center; gap: 8px; cursor: pointer;
  padding: 5px 12px 5px 5px;
  border-radius: 22px;
  transition: all 0.3s;
  color: white;
  text-shadow: 0 1px 4px rgba(0,0,0,0.2);
}

.navbar.scrolled .user-trigger { color: #1e3a8a; text-shadow: none; }
.user-trigger:hover { background: rgba(255,255,255,0.22); }
.navbar.scrolled .user-trigger:hover { background: rgba(59,130,246,0.08); }

.user-avatar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-weight: 600; }
.username { font-size: 14px; font-weight: 500; }

/* ========== 登录按钮 ========== */
.login-btn {
  background: rgba(255,255,255,0.1); color: white;
  border: 1px solid rgba(255,255,255,0.28);
  font-weight: 600; font-size: 14px;
  backdrop-filter: blur(10px); -webkit-backdrop-filter: blur(10px);
  padding: 10px 26px; border-radius: 50px;
  transition: all 0.3s cubic-bezier(0.4,0,0.2,1);
  box-shadow: 0 4px 16px rgba(0,0,0,0.1), inset 0 1px 0 rgba(255,255,255,0.22);
  position: relative; overflow: hidden;
}

.login-btn::before { content: ''; position: absolute; top: 0; left: -100%; width: 100%; height: 100%; background: linear-gradient(90deg, transparent, rgba(255,255,255,0.25), transparent); transition: left 0.5s ease; }
.login-btn:hover::before { left: 100%; }

.login-btn:hover { background: rgba(255,255,255,0.2); border-color: rgba(255,255,255,0.5); transform: translateY(-1px); box-shadow: 0 8px 28px rgba(0,0,0,0.15), inset 0 1px 0 rgba(255,255,255,0.32); }

.navbar.scrolled .login-btn { background: linear-gradient(135deg, rgba(102,126,234,0.5) 0%, rgba(118,75,162,0.5) 100%); color: white; border-color: rgba(255,255,255,0.4); box-shadow: 0 6px 24px rgba(102,126,234,0.3), inset 0 1px 0 rgba(255,255,255,0.28); }
.navbar.scrolled .login-btn:hover { background: linear-gradient(135deg, rgba(102,126,234,0.7) 0%, rgba(118,75,162,0.7) 100%); box-shadow: 0 10px 32px rgba(102,126,234,0.4), inset 0 1px 0 rgba(255,255,255,0.38); }

/* ========== 通知面板 ========== */
.notification-dropdown {
  position: absolute; top: calc(100% + 10px); right: -16px;
  width: 400px; max-height: 520px;
  background: radial-gradient(ellipse 80% 60% at 50% 0%, rgba(255,255,255,0.08) 0%, transparent 100%), rgba(255,255,255,0.16);
  backdrop-filter: blur(14px); -webkit-backdrop-filter: blur(14px);
  border: 1px solid rgba(255,255,255,0.25); border-radius: 22px;
  box-shadow: 0 24px 64px rgba(0,0,0,0.12), inset 0 1px 0 rgba(255,255,255,0.3);
  overflow: hidden; display: flex; flex-direction: column; z-index: 1002;
}

.notify-header { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px 13px; border-bottom: 1px solid rgba(255,255,255,0.12); background: rgba(255,255,255,0.05); }
.notify-title { font-size: 15px; font-weight: 700; color: #1e293b; }
.mark-read-btn { font-size: 12px; color: #64748b; background: rgba(255,255,255,0.12); border: 1px solid rgba(255,255,255,0.18); cursor: pointer; font-weight: 500; padding: 4px 13px; border-radius: 14px; transition: all 0.2s; }
.mark-read-btn:hover { background: rgba(255,255,255,0.25); color: #4f46e5; }

.notify-tabs { display: flex; padding: 0 20px; border-bottom: 1px solid rgba(255,255,255,0.1); background: rgba(255,255,255,0.03); }
.notify-tab { flex: 1; padding: 12px 0; font-size: 13px; font-weight: 500; color: #94a3b8; background: none; border: none; cursor: pointer; position: relative; transition: color 0.2s; display: flex; align-items: center; justify-content: center; gap: 5px; }
.notify-tab:hover { color: #64748b; }
.notify-tab.active { color: #1e293b; font-weight: 600; }
.notify-tab.active::after { content: ''; position: absolute; bottom: -1px; left: 50%; transform: translateX(-50%); width: 28px; height: 2px; border-radius: 2px; background: #6366f1; }
.tab-badge { display: inline-flex; align-items: center; justify-content: center; min-width: 16px; height: 16px; padding: 0 4px; border-radius: 8px; font-size: 10px; font-weight: 600; color: white; background: #ef4444; }

.notify-list { flex: 1; overflow-y: auto; max-height: 340px; }
.notify-empty { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 42px 20px; color: #94a3b8; }
.notify-empty p { font-size: 13px; margin: 0; }

.notify-item { display: flex; align-items: flex-start; gap: 10px; padding: 12px 20px; cursor: pointer; transition: background 0.15s; border-bottom: 1px solid rgba(255,255,255,0.06); }
.notify-item:hover { background: rgba(255,255,255,0.08); }
.notify-item.unread { background: rgba(255,255,255,0.04); }
.notify-item.unread:hover { background: rgba(255,255,255,0.14); }
.notify-icon { font-size: 16px; flex-shrink: 0; width: 34px; height: 34px; display: flex; align-items: center; justify-content: center; border-radius: 10px; background: rgba(255,255,255,0.1); border: 1px solid rgba(255,255,255,0.15); }
.notify-body { flex: 1; min-width: 0; }
.notify-item-title { font-size: 13px; font-weight: 600; color: #1e293b; margin-bottom: 2px; display: flex; align-items: center; gap: 4px; }
.trigger-user { font-weight: 500; font-size: 11px; color: #94a3b8; }
.notify-item-content { font-size: 12px; color: #64748b; line-height: 1.4; margin-bottom: 3px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 260px; }
.notify-item-time { font-size: 11px; color: #94a3b8; }
.unread-dot { width: 6px; height: 6px; border-radius: 50%; background: #ef4444; flex-shrink: 0; margin-top: 6px; box-shadow: 0 0 4px rgba(239,68,68,0.35); }

.notify-footer { display: flex; align-items: center; justify-content: center; gap: 5px; padding: 12px 20px; border-top: 1px solid rgba(255,255,255,0.1); font-size: 12px; font-weight: 500; color: #64748b; cursor: pointer; transition: all 0.2s; background: rgba(255,255,255,0.05); }
.notify-footer:hover { background: rgba(255,255,255,0.14); color: #4f46e5; gap: 8px; }

.notify-list::-webkit-scrollbar { width: 4px; }
.notify-list::-webkit-scrollbar-track { background: transparent; margin: 6px 0; }
.notify-list::-webkit-scrollbar-thumb { background: rgba(255,255,255,0.2); border-radius: 2px; }
.notify-list { scrollbar-width: thin; scrollbar-color: rgba(255,255,255,0.2) transparent; }

/* ========== 动画 ========== */
.navbar-switch-enter-active {
  transition: opacity 0.38s cubic-bezier(0.22, 1, 0.36, 1),
              transform 0.38s cubic-bezier(0.22, 1, 0.36, 1);
}

.navbar-switch-leave-active {
  transition: opacity 0.28s ease,
              transform 0.28s cubic-bezier(0.4, 0, 1, 1);
}

.navbar-switch-enter-from {
  opacity: 0;
  transform: translateY(-18px);
}

.navbar-switch-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}

.notify-fade-enter-active { transition: all 0.2s cubic-bezier(0.4,0,0.2,1); }
.notify-fade-leave-active { transition: all 0.1s ease-in; }
.notify-fade-enter-from { opacity: 0; transform: translateY(-6px) scale(0.98); }
.notify-fade-leave-to { opacity: 0; transform: translateY(-3px); }

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .nav-container { padding: 0 16px; gap: 16px; }
  .nav-links { display: none; }
  .logo-text { display: none; }
  .search-wrapper { width: 160px; }
  .nav-right { gap: 6px; }
  .username { display: none; }
  .notification-dropdown { width: calc(100vw - 32px); right: -60px; max-height: 440px; }
  .city-nav { gap: 10px; }
  .city-back-btn,
  .city-location-btn { min-height: 40px; padding: 7px 12px; }
  .city-back-btn { font-size: 13px; }
  .city-location-btn { gap: 6px; }
  .city-location-icon,
  .city-dropdown-icon { display: none; }
  .city-navbar {
    top: 8px;
    left: 8px;
    right: 8px;
    padding: 12px 0;
    border-radius: 14px;
  }
}
</style>
