<template>
  <el-container class="main-container">
    <!-- 左侧导航栏 -->
    <el-aside width="240px" class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <span class="logo-icon">
            <el-icon :size="22"><Picture /></el-icon>
          </span>
          <div class="logo-text">
            <h1>广西旅游</h1>
            <p>管理系统</p>
          </div>
        </div>
      </div>

      <el-menu
        :default-active="activeTab"
        class="sidebar-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="spots" class="menu-item">
          <el-icon><Picture /></el-icon>
          <span>景色管理</span>
        </el-menu-item>
        <el-menu-item index="foods" class="menu-item">
          <el-icon><Food /></el-icon>
          <span>美食管理</span>
        </el-menu-item>
        <el-menu-item index="cities-mgr" class="menu-item">
          <el-icon><Location /></el-icon>
          <span>城市管理</span>
        </el-menu-item>
        <el-menu-item index="categories" class="menu-item">
          <el-icon><Collection /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="announcements" class="menu-item">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="virtual-items" class="menu-item">
          <el-icon><Wallet /></el-icon>
          <span>打赏管理</span>
        </el-menu-item>
        <el-menu-item index="forum" class="menu-item">
          <el-icon><ChatDotRound /></el-icon>
          <span>社区审核</span>
        </el-menu-item>
        <el-menu-item index="users" class="menu-item">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <div class="user-info" v-if="username">
          <el-avatar :size="36" class="user-avatar">{{ username.charAt(0) }}</el-avatar>
          <div class="user-details">
            <div class="user-name">{{ username }}</div>
            <div class="user-role">管理员</div>
          </div>
        </div>
      </div>
    </el-aside>

    <!-- 主内容区 -->
    <el-container class="main-wrapper">
      <el-header class="top-header" height="64px">
        <div class="header-left">
          <el-button class="back-btn" @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回首页</span>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentMenuName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
        </div>
      </el-header>

      <el-main class="main-content">
        <div class="content-layout">
          <!-- 城市侧边栏（景色管理和分类管理时显示） -->
          <div v-if="showCityPanel" class="city-panel">
            <div class="panel-title">
              <el-icon><Location /></el-icon>
              <span>城市列表</span>
            </div>
            <div class="city-list">
              <div
                v-if="activeTab === 'foods'"
                :class="['city-item', 'city-item-all', { active: selectedCityId === null }]"
                @click="selectCity(null)"
              >
                <span class="city-name">全部城市</span>
                <el-icon v-if="selectedCityId === null" class="city-check"><Check /></el-icon>
              </div>
              <div
                v-for="city in cities"
                :key="city.id"
                :class="['city-item', { active: selectedCityId === city.id }]"
                @click="selectCity(city.id)"
              >
                <span class="city-name">{{ city.name }}</span>
                <el-icon v-if="selectedCityId === city.id" class="city-check"><Check /></el-icon>
              </div>
            </div>
          </div>

          <!-- 动态组件区域 -->
          <div class="component-area">
            <keep-alive>
              <component
                :is="currentComponent"
                :key="activeTab"
                v-bind="currentProps"
                :ref="setComponentRef"
              />
            </keep-alive>
          </div>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import {
  Picture, Collection, Bell, Wallet, ChatDotRound,
  ArrowLeft, Location, Check, User, Food
} from '@element-plus/icons-vue'
import { getCache, setCache } from '../../utils/cache'

import Spots from '../views/Spots.vue'
import CityManagement from '../views/CityManagement.vue'
import Categories from '../views/Categories.vue'
import Announcements from '../views/Announcements.vue'
import VirtualItems from '../views/VirtualItems.vue'
import Forum from '../views/Forum.vue'
import UserManagement from '../views/UserManagement.vue'
import FoodManagement from '../views/FoodManagement.vue'

const router = useRouter()

const username = ref(localStorage.getItem('username') || '管理员')
const activeTab = ref('spots')
const cities = ref([])
const selectedCityId = ref(null)
const componentRefs = ref({})

const componentMap = {
  spots: Spots,
  foods: FoodManagement,
  'cities-mgr': CityManagement,
  categories: Categories,
  announcements: Announcements,
  'virtual-items': VirtualItems,
  forum: Forum,
  users: UserManagement
}

const tabNames = {
  spots: '景色管理',
  foods: '美食管理',
  'cities-mgr': '城市管理',
  categories: '分类管理',
  announcements: '公告管理',
  'virtual-items': '打赏管理',
  forum: '社区审核',
  users: '用户管理'
}

const showCityPanel = computed(() => ['spots', 'foods'].includes(activeTab.value))
const currentMenuName = computed(() => tabNames[activeTab.value] || '景色管理')
const currentComponent = computed(() => componentMap[activeTab.value])

const currentProps = computed(() => {
  if (['spots', 'foods'].includes(activeTab.value)) {
    return { cities: cities.value, selectedCityId: selectedCityId.value }
  }
  return {}
})

function setComponentRef(el) {
  if (el) {
    componentRefs.value[activeTab.value] = el
  }
}

function handleMenuSelect(index) {
  if (index === activeTab.value) return
  activeTab.value = index
}

function selectCity(id) {
  selectedCityId.value = id
}

async function fetchCities() {
  const cached = getCache('admin:cities')
  if (cached) {
    cities.value = cached
    if (cached.length > 0 && selectedCityId.value == null && activeTab.value === 'spots') {
      selectedCityId.value = cached[0].id
    }
    return
  }
  try {
    const res = await axios.get('/api/cities')
    cities.value = res.data
    setCache('admin:cities', res.data)
    if (res.data.length > 0 && !selectedCityId.value) {
      selectedCityId.value = res.data[0].id
    }
  } catch (e) {
    console.error('获取城市失败', e)
  }
}

function handleBack() {
  router.push('/')
}

onMounted(() => {
  fetchCities()
})
</script>

<style scoped>
.main-container {
  height: 100vh;
  background: #f0f2f5;
}

/* ====== 侧边栏 ====== */
.sidebar {
  background: linear-gradient(180deg, #1e3a8a 0%, #1e40af 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 20px rgba(0, 0, 0, 0.12);
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.18);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.logo-text h1 {
  color: white;
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  letter-spacing: 1px;
}

.logo-text p {
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  margin: 2px 0 0 0;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  background: transparent;
  padding: 12px 0;
}

.sidebar-menu .menu-item {
  height: 48px;
  line-height: 48px;
  margin: 4px 12px;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.8);
  transition: all 0.25s;
}

.sidebar-menu .menu-item:hover {
  background: rgba(255, 255, 255, 0.12);
  color: white;
}

.sidebar-menu .menu-item.is-active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  font-weight: 600;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  background: rgba(255, 255, 255, 0.25);
  color: white;
  font-weight: 600;
}

.user-name {
  color: white;
  font-size: 14px;
  font-weight: 600;
}

.user-role {
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
}

/* ====== 顶部栏 ====== */
.main-wrapper {
  display: flex;
  flex-direction: column;
}

.top-header {
  background: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border: 1px solid #e2e8f0;
  color: #64748b;
  transition: all 0.2s;
}

.back-btn:hover {
  color: #3b82f6;
  border-color: #3b82f6;
  background: #eff6ff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* ====== 主内容 ====== */
.main-content {
  padding: 20px 24px;
  background: #f0f2f5;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.content-layout {
  display: flex;
  gap: 20px;
  flex: 1;
  min-height: 0;
}

/* ====== 城市面板 ====== */
.city-panel {
  width: 200px;
  flex-shrink: 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  padding: 20px;
  overflow-y: auto;
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 15px;
  color: #1e3a8a;
  margin-bottom: 16px;
  padding-bottom: 14px;
  border-bottom: 2px solid #e2e8f0;
}

.city-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.city-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  color: #475569;
  font-size: 14px;
  transition: all 0.2s;
}

.city-item:hover {
  background: #f1f5f9;
  color: #1e40af;
}

.city-item.active {
  background: linear-gradient(90deg, #dbeafe 0%, #eff6ff 100%);
  color: #1e40af;
  font-weight: 600;
}

.city-check {
  color: #3b82f6;
  font-size: 16px;
}

/* ====== 组件区域 ====== */
.component-area {
  flex: 1;
  overflow-y: auto;
  min-width: 0;
}
</style>
