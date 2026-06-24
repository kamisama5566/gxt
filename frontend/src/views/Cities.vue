<template>
  <div class="map-page" ref="mapBoxRef">
    <AmapGuangxiMap
      ref="mapRef"
      :level="currentLevel"
      :current-city="currentCity"
      :spots="spots"
      @city-click="handleCityClick"
      @back-to-province="handleBack"
      @back-to-city="handleBackToCity"
      @district-click="handleDistrictClick"
    />

    <!-- 景点列表弹出层 - 透明导航栏样式 -->
    <transition name="spots-dropdown">
      <div class="spots-dropdown" v-if="showSpotsList && spots.length > 0">
        <div class="spots-header">
          <h3>{{ currentCity }} - 景点列表</h3>
          <button class="close-btn" @click="toggleSpotsList">✕</button>
        </div>
        <div class="spots-list">
          <div
            v-for="spot in spots"
            :key="spot.id"
            class="spot-item"
            :class="{ 'active': hoveredSpot?.id === spot.id }"
            @click="goToSpotDetail(spot.id)"
            @mouseenter="hoveredSpot = spot"
            @mouseleave="hoveredSpot = null"
          >
            <div class="spot-info">
              <h4>{{ spot.name }}</h4>
              <p v-if="spot.description">{{ spot.description.substring(0, 50) }}...</p>
            </div>
            <span class="spot-arrow">→</span>
          </div>
        </div>
      </div>
    </transition>

    <!-- 左侧浮动图片预览卡片 -->
    <transition name="preview-fade">
      <div
        class="spot-preview-card"
        v-if="hoveredSpot && getSpotImage(hoveredSpot)"
        @mouseenter="keepPreview = true"
        @mouseleave="keepPreview = false"
      >
        <div class="preview-image-wrapper">
          <img
            :src="getSpotImage(hoveredSpot)"
            :alt="hoveredSpot.name"
            class="preview-image"
          />
          <div class="preview-overlay">
            <h3>{{ hoveredSpot.name }}</h3>
            <p v-if="hoveredSpot.description">{{ hoveredSpot.description.substring(0, 100) }}...</p>
            <div class="preview-tags" v-if="hoveredSpot.tags">
              <span
                v-for="(tag, index) in parseTags(hoveredSpot.tags)"
                :key="index"
                class="preview-tag"
              >
                {{ tag }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </transition>

  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onUnmounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import AmapGuangxiMap from '../components/AmapGuangxiMap.vue'
import axios from 'axios'

const router = useRouter()
const navbarControl = inject('navbarControl')

const mapRef = ref(null)
const mapBoxRef = ref(null)
const currentLevel = ref('province')
const currentCity = ref('')
const spots = ref([])
const hasInteracted = ref(false)
const showSpotsList = ref(false)
const hoveredSpot = ref(null)
const keepPreview = ref(false)
const currentDistrict = ref('')

const cityIdMap = {
  '南宁市': 2, '柳州市': 3, '桂林市': 1, '梧州市': 8,
  '北海市': 7, '防城港市': 13, '钦州市': 12, '贵港市': 14,
  '玉林市': 9, '百色市': 10, '贺州市': 17, '河池市': 11,
  '来宾市': 16, '崇左市': 15
}

onMounted(async () => {
  await nextTick()
  if (mapBoxRef.value) {
    mapBoxRef.value.style.height = `${window.innerHeight}px`
  }
  setTimeout(() => mapRef.value?.resize(), 100)

  document.addEventListener('click', () => {
    hasInteracted.value = true
  }, { once: true })
})

onUnmounted(() => {
  navbarControl?.exitCityMode()
})

const parseTags = (tags) => {
  if (!tags) return []
  return typeof tags === 'string' ? JSON.parse(tags) : tags
}

const getSpotImage = (spot) => {
  if (!spot.images) return ''
  const images = typeof spot.images === 'string' ? JSON.parse(spot.images) : spot.images
  return images[0] || ''
}

const toggleSpotsList = () => {
  showSpotsList.value = !showSpotsList.value
  if (!showSpotsList.value) {
    hoveredSpot.value = null
    keepPreview.value = false
  }
  syncNavbarCityMode()
}

const goToSpotDetail = (spotId) => {
  router.push(`/spot/${spotId}`)
  showSpotsList.value = false
}

const handleCityClick = async (cityName) => {
  hasInteracted.value = true
  currentCity.value = cityName
  currentLevel.value = 'city'
  showSpotsList.value = false
  hoveredSpot.value = null
  syncNavbarCityMode()

  const cityId = cityIdMap[cityName]
  if (cityId) {
    try {
      const res = await axios.get('/api/spots', { params: { cityId } })
      spots.value = res.data || []
    } catch (e) {
      spots.value = []
    }
    syncNavbarCityMode()
  }
}

const handleDistrictClick = (cityName, districtName) => {
  currentDistrict.value = districtName
  syncNavbarCityMode()
}

const handleBackToCity = () => {
  currentLevel.value = 'city'
  currentDistrict.value = ''
  syncNavbarCityMode()
}

const handleBack = () => {
  currentLevel.value = 'province'
  currentCity.value = ''
  currentDistrict.value = ''
  spots.value = []
  showSpotsList.value = false
  hoveredSpot.value = null
  keepPreview.value = false
  navbarControl?.exitCityMode()
}

const syncNavbarCityMode = () => {
  if (currentLevel.value === 'province') {
    navbarControl?.exitCityMode()
    return
  }

  navbarControl?.enterCityMode({
    cityName: currentCity.value,
    spotCount: spots.value.length,
    isDistrict: Boolean(currentDistrict.value),
    spotsOpen: showSpotsList.value,
    onBack: currentDistrict.value ? handleBackToCity : handleBack,
    onToggleSpots: toggleSpotsList
  })
}
</script>

<style scoped>
.map-page {
  --city-card-edge: max(16px, calc((100vw - 1680px) / 2));
  --city-panel-top: 98px;
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* 淡入淡出动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 城市浮层共享同一套卡片表面 */
.spots-dropdown,
.spot-preview-card {
  background: rgba(15, 23, 42, 0.48);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 16px;
  box-shadow: 0 14px 40px rgba(15, 23, 42, 0.22), inset 0 1px 0 rgba(255, 255, 255, 0.14);
  overflow: hidden;
}

/* 景点列表弹出层 */
.spots-dropdown {
  position: fixed;
  top: var(--city-panel-top);
  right: var(--city-card-edge);
  z-index: 1001;
  width: 380px;
  max-height: calc(100vh - var(--city-panel-top) - 16px);
}

.spots-dropdown-enter-active,
.spots-dropdown-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.spots-dropdown-enter-from {
  opacity: 0;
  transform: translateY(-20px) scale(0.95);
}

.spots-dropdown-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.95);
}

.spots-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.04);
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.spots-header h3 {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  margin: 0;
}

.close-btn {
  background: rgba(255, 255, 255, 0.1);
  border: none;
  color: #fff;
  width: 28px;
  height: 28px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: rotate(90deg);
}

.spots-list {
  max-height: calc(100vh - 160px);
  overflow-y: auto;
  padding: 12px;
}

.spots-list::-webkit-scrollbar {
  width: 6px;
}

.spots-list::-webkit-scrollbar-track {
  background: transparent;
}

.spots-list::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

.spots-list::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

.spot-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  margin-bottom: 8px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.spot-item:hover {
  background: rgba(255, 255, 255, 0.13);
  border-color: rgba(255, 255, 255, 0.24);
  transform: translateX(4px);
}

.spot-item.active {
  background: rgba(255, 255, 255, 0.16);
  border-color: rgba(255, 255, 255, 0.3);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.12);
}

.spot-info h4 {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 4px 0;
}

.spot-info p {
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
  margin: 0;
  line-height: 1.4;
}

.spot-arrow {
  color: #667eea;
  font-size: 18px;
  font-weight: bold;
}

/* 左侧图片预览，在桌面端垂直居中 */
.spot-preview-card {
  position: fixed;
  left: var(--city-card-edge);
  top: 50%;
  transform: translateY(-50%);
  z-index: 1001;
  width: 450px;
  max-height: calc(100vh - var(--city-panel-top) - 16px);
  min-height: 300px;
}

.preview-fade-enter-active,
.preview-fade-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.preview-fade-enter-from {
  opacity: 0;
  transform: translate(-20px, -50%) scale(0.96);
}

.preview-fade-leave-to {
  opacity: 0;
  transform: translate(-20px, -50%) scale(0.96);
}

.preview-image-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 300px;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.preview-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 28px;
  background: linear-gradient(to top, rgba(15, 23, 42, 0.95) 0%, rgba(15, 23, 42, 0.7) 60%, transparent 100%);
  color: #fff;
}

.preview-overlay h3 {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 12px 0;
  background: linear-gradient(135deg, #fff 0%, #cbd5e1 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.preview-overlay p {
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 16px 0;
  color: rgba(255, 255, 255, 0.85);
}

.preview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.preview-tag {
  padding: 6px 14px;
  background: rgba(102, 126, 234, 0.3);
  border: 1px solid rgba(102, 126, 234, 0.5);
  border-radius: 14px;
  color: #a5b4fc;
  font-size: 12px;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .map-page {
    --city-card-edge: 8px;
    --city-panel-top: 90px;
  }

  .spots-dropdown {
    right: var(--city-card-edge);
    left: var(--city-card-edge);
    width: auto;
    top: var(--city-panel-top);
  }

  .spot-preview-card {
    left: 50%;
    top: auto;
    bottom: 16px;
    transform: translateX(-50%);
    width: calc(100% - 32px);
    max-height: 50vh;
    min-height: 250px;
  }

  .preview-fade-enter-from,
  .preview-fade-leave-to {
    opacity: 0;
    transform: translateX(-50%) translateY(20px);
  }

}
</style>
