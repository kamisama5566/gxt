<template>
  <div class="map-page" ref="mapBoxRef">
    <!-- 动态背景 -->
    <div class="map-background">
      <div class="bg-gradient"></div>
      <div class="bg-particles">
        <div class="particle" v-for="i in 20" :key="i" :style="getParticleStyle(i)"></div>
      </div>
    </div>

    <!-- 顶部信息栏 -->
    <div class="map-header" v-if="currentLevel !== 'province'">
      <button class="back-btn glass-btn glass-btn-secondary glass-btn-round glass-btn-sm" @click="handleBack">
        <span class="back-icon">←</span>
        <span>{{ currentLevel === 'city' ? '返回全省地图' : '返回市级地图' }}</span>
      </button>

      <div class="location-info">
        <span class="location-icon">📍</span>
        <h2 class="location-title">{{ currentCity || '广西壮族自治区' }}</h2>
        <span class="spot-count">{{ spots.length }} 个景点</span>
      </div>
    </div>

    <!-- 省级地图标题 -->
    <div class="map-title-section" v-show="currentLevel === 'province'">
      <h1 class="map-main-title">探索广西</h1>
      <p class="map-subtitle">选择城市，发现精彩</p>
    </div>

    <div class="map-container">
      <AmapGuangxiMap
          ref="mapRef"
          :level="currentLevel"
          :current-city="currentCity"
          :spots="spots"
          @city-click="handleCityClick"
          @back-to-province="handleBack"
          @back-to-city="handleBackToCity"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import AmapGuangxiMap from '../components/AmapGuangxiMap.vue'
import axios from 'axios'

const mapRef = ref(null)
const mapBoxRef = ref(null)
const currentLevel = ref('province')
const currentCity = ref('')
const spots = ref([])

const cityIdMap = {
  '南宁市': 2, '柳州市': 3, '桂林市': 1, '梧州市': 8,
  '北海市': 7, '防城港市': 13, '钦州市': 12, '贵港市': 14,
  '玉林市': 9, '百色市': 10, '贺州市': 17, '河池市': 11,
  '来宾市': 16, '崇左市': 15
}

const getParticleStyle = (index) => {
  const randomX = Math.random() * 100
  const randomY = Math.random() * 100
  const randomDelay = Math.random() * 5
  const randomDuration = 15 + Math.random() * 10
  return {
    left: `${randomX}%`,
    top: `${randomY}%`,
    animationDelay: `${randomDelay}s`,
    animationDuration: `${randomDuration}s`
  }
}

onMounted(async () => {
  await nextTick()
  if (mapBoxRef.value) {
    mapBoxRef.value.style.height = `${window.innerHeight}px`
  }
  setTimeout(() => mapRef.value?.resize(), 100)
})

const handleCityClick = async (cityName) => {
  currentCity.value = cityName
  currentLevel.value = 'city'

  const cityId = cityIdMap[cityName]
  if (cityId) {
    try {
      const res = await axios.get('/api/spots', { params: { cityId } })
      spots.value = res.data || []
    } catch (e) {
      spots.value = []
    }
  }
}

const handleBackToCity = () => {
  currentLevel.value = 'city'
}

const handleBack = () => {
  currentLevel.value = 'province'
  currentCity.value = ''
  spots.value = []
}
</script>

<style scoped>
.map-page {
  position: relative;
  width: 100%;
  overflow: hidden;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #0f172a 100%);
}

/* 动态背景 */
.map-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  width: 100%;
  height: 100%;
  background:
      radial-gradient(circle at 20% 30%, rgba(102, 126, 234, 0.15) 0%, transparent 50%),
      radial-gradient(circle at 80% 70%, rgba(118, 75, 162, 0.15) 0%, transparent 50%),
      radial-gradient(circle at 50% 50%, rgba(59, 130, 246, 0.1) 0%, transparent 60%);
  animation: gradientShift 20s ease-in-out infinite;
}

@keyframes gradientShift {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.8;
    transform: scale(1.1);
  }
}

.bg-particles {
  position: absolute;
  width: 100%;
  height: 100%;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  animation: float 20s infinite ease-in-out;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) translateX(0);
    opacity: 0.3;
  }
  25% {
    transform: translateY(-100px) translateX(50px);
    opacity: 0.8;
  }
  50% {
    transform: translateY(-50px) translateX(-50px);
    opacity: 0.5;
  }
  75% {
    transform: translateY(-150px) translateX(30px);
    opacity: 0.7;
  }
}

/* 顶部信息栏 */
.map-header {
  position: fixed;
  top: 80px;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 40px;
  background: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.back-icon {
  font-size: 18px;
  transition: transform 0.3s ease;
}

.back-btn:hover .back-icon {
  transform: translateX(-4px);
}

.location-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.location-icon {
  font-size: 24px;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}

.location-title {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0;
}

.spot-count {
  padding: 6px 16px;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 20px;
  color: #667eea;
  font-size: 14px;
  font-weight: 600;
}

/* 地图容器 */
.map-container {
  position: relative;
  width: 100%;
  height: 100vh;
  z-index: 1;
}

/* 省级地图标题 */
.map-title-section {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -80%);
  text-align: center;
  z-index: 10;
  pointer-events: none;
}

.map-main-title {
  font-size: 72px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 16px 0;
  letter-spacing: -2px;
  text-shadow: 0 0 80px rgba(102, 126, 234, 0.5);
  animation: titleGlow 3s ease-in-out infinite;
}

@keyframes titleGlow {
  0%, 100% {
    filter: brightness(1);
  }
  50% {
    filter: brightness(1.2);
  }
}

.map-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
  font-weight: 400;
  letter-spacing: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .map-header {
    flex-direction: column;
    gap: 16px;
    padding: 16px 20px;
  }

  .location-title {
    font-size: 20px;
  }

  .map-main-title {
    font-size: 42px;
    letter-spacing: -1px;
  }

  .map-subtitle {
    font-size: 16px;
    letter-spacing: 2px;
  }
}
</style>
