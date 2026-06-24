<template>
  <div class="app-container" :class="{ 'map-mode': isMapMode }">
    <Navbar v-if="!isAdminRoute" :hide-nav="hideNavbar" :city-mode="navbarCityMode" />
    <main class="main-content" :class="{ 'map-content': isMapMode }">
      <router-view :key="$route.fullPath" />
    </main>
    <Footer v-if="!isAdminRoute && !isMapMode" />
    <FloatingAiAssistant v-if="!isAdminRoute" />
  </div>
</template>

<script setup>
import { computed, reactive, ref, provide, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from './components/Navbar.vue'
import Footer from './components/Footer.vue'
import FloatingAiAssistant from './components/FloatingAiAssistant.vue'
import { initAuth } from './utils/auth'
import axios from 'axios'

const route = useRoute()
const hideNavbar = ref(false)
const navbarCityMode = reactive({
  active: false,
  cityName: '',
  spotCount: 0,
  isDistrict: false,
  spotsOpen: false,
  onBack: null,
  onToggleSpots: null
})

onMounted(() => {
  initAuth()
  
  const token = localStorage.getItem('token')
  if (token) {
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
  }
})

const isMapMode = computed(() => {
  return route.path === '/cities'
})

const isAdminRoute = computed(() => {
  return route.path.startsWith('/admin')
})

provide('navbarControl', {
  hide: () => { hideNavbar.value = true },
  show: () => { hideNavbar.value = false },
  enterCityMode: (state) => {
    Object.assign(navbarCityMode, state, { active: true })
  },
  exitCityMode: () => {
    Object.assign(navbarCityMode, {
      active: false,
      cityName: '',
      spotCount: 0,
      isDistrict: false,
      spotsOpen: false,
      onBack: null,
      onToggleSpots: null
    })
  }
})

watch(() => route.path, (newPath) => {
  if (newPath !== '/cities') {
    hideNavbar.value = false
    navbarCityMode.active = false
  }
})
</script>

<style>
@import './assets/glass-buttons.css';

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', sans-serif;
  -webkit-font-smoothing: antialiased;
}

.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-container.map-mode {
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #0f172a 100%);
}

.main-content {
  flex: 1;
}

.main-content.map-content {
  height: 100vh;
  overflow: hidden;
}
</style>
