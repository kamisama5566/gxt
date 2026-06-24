<template>
  <div class="weather-recommendation">
    <!-- 装饰光圈 -->
    <div class="ambient-glow glow-1"></div>
    <div class="ambient-glow glow-2"></div>

    <div class="weather-container">
      <!-- Section Header -->
      <div class="section-header-block">
        <div class="section-eyebrow-block">
          <span class="eyebrow-line-block"></span>
          <span class="eyebrow-text-block">WEATHER AI</span>
          <span class="eyebrow-line-block"></span>
        </div>
        <h2 class="section-main-title-block weather-title-gradient">智能天气推荐</h2>
        <p class="section-main-subtitle-block">基于未来7天天气预报，AI为您甄选最佳旅游胜地</p>
      </div>

      <!-- Carousel -->
      <div v-loading="loading" class="carousel-container"
        @touchstart="handleTouchStart"
        @touchmove="handleTouchMove"
        @touchend="handleTouchEnd"
      >
        <button class="nav-btn prev-btn" @click="prevSlide" :disabled="currentIndex === 0">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <path d="M15 18L9 12L15 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </button>

        <div class="cards-wrapper">
          <div
            v-for="(spot, index) in recommendedSpots"
            :key="spot.id"
            class="spot-card"
            :class="getCardClass(index)"
            @click="handleCardClick(spot)"
          >
            <div class="card-shine"></div>

            <div class="card-image">
              <img :src="getSpotImage(spot)" :alt="spot.name" />
              <div class="image-overlay"></div>

              <div class="weather-status-badge" :class="getWeatherClass(spot)">
                <span class="weather-icon">{{ getWeatherIcon(spot) }}</span>
                <span class="weather-text">{{ spot.recommendReason }}</span>
              </div>

              <div class="score-ring">
                <svg width="72" height="72" viewBox="0 0 72 72">
                  <circle cx="36" cy="36" r="31" stroke="rgba(255,255,255,0.18)" stroke-width="5" fill="none" />
                  <circle
                    cx="36" cy="36" r="31"
                    :stroke="getScoreColor(spot.score)"
                    stroke-width="5"
                    fill="none"
                    :stroke-dasharray="195"
                    :stroke-dashoffset="195 - (195 * spot.score / 100)"
                    stroke-linecap="round"
                    transform="rotate(-90 36 36)"
                    class="score-circle"
                  />
                  <text x="36" y="33" text-anchor="middle" fill="white" font-size="18" font-weight="700">
                    {{ spot.score }}
                  </text>
                  <text x="36" y="47" text-anchor="middle" fill="rgba(255,255,255,0.75)" font-size="9">
                    推荐指数
                  </text>
                </svg>
              </div>
            </div>

            <div class="card-content">
              <div class="content-header">
                <h3 class="card-title">{{ spot.name }}</h3>
                <p class="card-location">
                  <svg width="14" height="14" viewBox="0 0 16 16" fill="none">
                    <path d="M8 1C5.24 1 3 3.24 3 6C3 10 8 15 8 15C8 15 13 10 13 6C13 3.24 10.76 1 8 1Z" fill="currentColor" />
                    <circle cx="8" cy="6" r="2" fill="white" />
                  </svg>
                  {{ spot.cityName }}
                </p>
              </div>

              <p class="card-description">{{ spot.description }}</p>

              <div class="card-tags">
                <span
                  v-for="(tag, idx) in getSpotTags(spot).slice(0, 3)"
                  :key="tag"
                  class="tag"
                  :style="{ background: getTagGradient(idx) }"
                >
                  {{ tag }}
                </span>
              </div>

              <div class="week-forecast">
                <div class="forecast-header">
                  <svg width="16" height="16" viewBox="0 0 18 18" fill="none">
                    <rect x="2" y="3" width="14" height="13" rx="2" stroke="currentColor" stroke-width="1.5" />
                    <path d="M2 7H16M6 1V4M12 1V4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
                  </svg>
                  <span>未来7天天气</span>
                </div>
                <div class="forecast-days">
                  <div v-for="(day, idx) in spot.weekForecast.slice(0, 5)" :key="idx" class="forecast-day">
                    <div class="day-date">{{ formatDay(day.date, idx) }}</div>
                    <div class="day-weather-icon">{{ getDayWeatherIcon(day.weatherDay) }}</div>
                    <div class="day-weather">{{ day.weatherDay }}</div>
                    <div class="day-temp">
                      <span class="temp-max">{{ day.tempMax }}°</span>
                      <span class="temp-divider">/</span>
                      <span class="temp-min">{{ day.tempMin }}°</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <button class="nav-btn next-btn" @click="nextSlide" :disabled="currentIndex === recommendedSpots.length - 1">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <path d="M9 18L15 12L9 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </button>
      </div>

      <!-- Dots -->
      <div class="carousel-dots">
        <span
          v-for="(spot, index) in recommendedSpots"
          :key="spot.id"
          class="dot"
          :class="{ active: index === currentIndex }"
          @click="goToSlide(index)"
        ></span>
      </div>

      <!-- Auto-play toggle -->
      <div class="auto-play-row">
        <button
          class="play-toggle-btn"
          :class="{ playing: isAutoPlaying }"
          @click="toggleAutoPlay"
        >
          <svg v-if="isAutoPlaying" width="18" height="18" viewBox="0 0 20 20" fill="none">
            <rect x="5" y="4" width="3" height="12" rx="1" fill="currentColor" />
            <rect x="12" y="4" width="3" height="12" rx="1" fill="currentColor" />
          </svg>
          <svg v-else width="18" height="18" viewBox="0 0 20 20" fill="none">
            <path d="M6 4L16 10L6 16V4Z" fill="currentColor" />
          </svg>
          <span>{{ isAutoPlaying ? '暂停轮播' : '开始轮播' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const currentIndex = ref(0)
const recommendedSpots = ref([])
const loading = ref(false)
const isAutoPlaying = ref(true)
let autoPlayTimer = null

const touchStartX = ref(0)
const touchEndX = ref(0)
const minSwipeDistance = 50

const CACHE_KEY = 'weather_recommendation_cache'
const CACHE_DURATION = 30 * 60 * 1000

const getSpotImage = (spot) => {
  if (spot.images) {
    const images = typeof spot.images === 'string' ? JSON.parse(spot.images) : spot.images
    return images[0] || ''
  }
  return ''
}

const getSpotTags = (spot) => {
  if (spot.tags) {
    return typeof spot.tags === 'string' ? JSON.parse(spot.tags) : spot.tags
  }
  return []
}

const formatDay = (dateStr, index) => {
  if (!dateStr) return ''
  if (index === 0) return '今天'
  if (index === 1) return '明天'
  if (index === 2) return '后天'
  const date = new Date(dateStr)
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[date.getDay()]
}

const getCardClass = (index) => {
  const diff = index - currentIndex.value
  if (diff === 0) return 'active'
  if (diff === 1) return 'next'
  if (diff === -1) return 'prev'
  if (diff > 1) return 'hidden-right'
  return 'hidden-left'
}

const getWeatherIcon = (spot) => {
  if (!spot.weekForecast || spot.weekForecast.length === 0) return '☀️'
  const today = spot.weekForecast[0]
  if (today.weatherDay.includes('雨')) return '🌧️'
  if (today.weatherDay.includes('雪')) return '❄️'
  if (today.weatherDay.includes('云')) return '️'
  return '☀️'
}

const getWeatherClass = (spot) => {
  if (!spot.weekForecast || spot.weekForecast.length === 0) return 'weather-sunny'
  const today = spot.weekForecast[0]
  if (today.weatherDay.includes('雨')) return 'weather-rainy'
  if (today.weatherDay.includes('雪')) return 'weather-snowy'
  if (today.weatherDay.includes('云')) return 'weather-cloudy'
  return 'weather-sunny'
}

const getDayWeatherIcon = (weather) => {
  if (weather.includes('晴')) return '☀️'
  if (weather.includes('雨')) return '️'
  if (weather.includes('雪')) return '❄️'
  if (weather.includes('云')) return '☁️'
  if (weather.includes('雷')) return '️'
  return '️'
}

const getScoreColor = (score) => {
  if (score >= 80) return '#10b981'
  if (score >= 60) return '#f59e0b'
  return '#ef4444'
}

const getTagGradient = (index) => {
  const gradients = [
    'linear-gradient(135deg, #4338ca 0%, #6366f1 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  ]
  return gradients[index % gradients.length]
}

const prevSlide = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  } else {
    currentIndex.value = recommendedSpots.value.length - 1
  }
}

const nextSlide = () => {
  if (currentIndex.value < recommendedSpots.value.length - 1) {
    currentIndex.value++
  } else {
    currentIndex.value = 0
  }
}

const goToSlide = (index) => {
  currentIndex.value = index
  resetAutoPlay()
}

const handleCardClick = (spot) => {
  pauseAutoPlay()
  router.push(`/spot/${spot.id}`)
}

const handleTouchStart = (e) => {
  touchStartX.value = e.touches[0].clientX
  pauseAutoPlay()
}

const handleTouchMove = (e) => {
  touchEndX.value = e.touches[0].clientX
}

const handleTouchEnd = () => {
  const distance = touchStartX.value - touchEndX.value
  if (Math.abs(distance) > minSwipeDistance) {
    if (distance > 0) {
      nextSlide()
    } else {
      prevSlide()
    }
  }
  if (isAutoPlaying.value) {
    startAutoPlay()
  }
}

const startAutoPlay = () => {
  if (autoPlayTimer) clearInterval(autoPlayTimer)
  autoPlayTimer = setInterval(() => { nextSlide() }, 5000)
  isAutoPlaying.value = true
}

const pauseAutoPlay = () => {
  if (autoPlayTimer) { clearInterval(autoPlayTimer); autoPlayTimer = null }
  isAutoPlaying.value = false
}

const toggleAutoPlay = () => {
  if (isAutoPlaying.value) { pauseAutoPlay() } else { startAutoPlay() }
}

const resetAutoPlay = () => {
  if (isAutoPlaying.value) { startAutoPlay() }
}

const loadFromCache = () => {
  try {
    const cached = localStorage.getItem(CACHE_KEY)
    if (cached) {
      const { data, timestamp } = JSON.parse(cached)
      if (Date.now() - timestamp < CACHE_DURATION) {
        recommendedSpots.value = data
        return true
      }
      localStorage.removeItem(CACHE_KEY)
    }
  } catch (e) { /* ignore */ }
  return false
}

const saveToCache = (data) => {
  try {
    localStorage.setItem(CACHE_KEY, JSON.stringify({ data, timestamp: Date.now() }))
  } catch (e) { /* ignore */ }
}

const fetchRecommendations = async () => {
  if (loadFromCache()) return
  try {
    loading.value = true
    const res = await axios.get('/api/recommendation/spots')
    recommendedSpots.value = res.data
    saveToCache(res.data)
  } catch (e) {
    console.error('获取推荐失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRecommendations()
  startAutoPlay()
})

onUnmounted(() => {
  pauseAutoPlay()
})
</script>

<style scoped>
/* ========== Container ========== */
.weather-recommendation {
  position: relative;
  padding: 100px 0;
  overflow: hidden;
}

.weather-container {
  width: min(1200px, calc(100% - 48px));
  margin: 0 auto;
}

/* ========== Ambient Glows ========== */
.ambient-glow {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  opacity: 0.05;
}

.glow-1 {
  width: 600px; height: 600px;
  background: radial-gradient(circle, #f59e0b 0%, transparent 70%);
  top: -100px; right: -120px;
}

.glow-2 {
  width: 450px; height: 450px;
  background: radial-gradient(circle, #6366f1 0%, transparent 70%);
  bottom: 80px; left: -80px;
}

/* ========== Section Header ========== */
.section-header-block {
  text-align: center;
  margin-bottom: 56px;
}

.section-eyebrow-block {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-bottom: 20px;
}

.eyebrow-line-block {
  width: 40px;
  height: 1px;
  background: linear-gradient(90deg, transparent, #94a3b8, transparent);
}

.eyebrow-text-block {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 4px;
  color: #94a3b8;
}

.section-main-title-block {
  font-size: 52px;
  font-weight: 800;
  letter-spacing: 2px;
  margin: 0 0 12px 0;
}

.weather-title-gradient {
  background: linear-gradient(135deg, #1e3a5f 0%, #2563eb 40%, #7c3aed 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.section-main-subtitle-block {
  font-size: 17px;
  color: #94a3b8;
  font-weight: 400;
  letter-spacing: 1px;
}

/* ========== Carousel ========== */
.carousel-container {
  position: relative;
  padding: 0 80px;
  height: 580px;
  perspective: 1200px;
  user-select: none;
}

.cards-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

/* ========== Spot Card ========== */
.spot-card {
  position: absolute;
  width: 420px;
  height: 540px;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.5s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  background: #fff;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow:
    0 1px 3px rgba(0,0,0,0.05),
    0 8px 24px rgba(0,0,0,0.08);
}

.spot-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 20px;
  padding: 1px;
  background: linear-gradient(135deg, rgba(255,255,255,0.5), rgba(255,255,255,0));
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
  z-index: 10;
}

.card-shine {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: linear-gradient(105deg,
    transparent 20%, rgba(255,255,255,0.4) 40%,
    rgba(255,255,255,0.6) 50%, rgba(255,255,255,0.4) 60%,
    transparent 80%);
  transform: translateX(-100%);
  transition: transform 0.8s ease;
  pointer-events: none;
  z-index: 100;
  border-radius: 20px;
}

.spot-card:hover .card-shine {
  transform: translateX(100%);
}

.spot-card.active {
  z-index: 10;
  transform: translate(-50%, -50%) scale(1);
  opacity: 1;
  box-shadow:
    0 1px 3px rgba(0,0,0,0.06),
    0 20px 60px rgba(0,0,0,0.15);
  border-color: rgba(0,0,0,0.16);
}

.spot-card.prev {
  z-index: 5;
  transform: translate(-140%, -50%) scale(0.82) rotateY(18deg);
  opacity: 0.4;
}

.spot-card.next {
  z-index: 5;
  transform: translate(40%, -50%) scale(0.82) rotateY(-18deg);
  opacity: 0.4;
}

.spot-card.hidden-left {
  z-index: 1;
  transform: translate(-220%, -50%) scale(0.65);
  opacity: 0;
  pointer-events: none;
}

.spot-card.hidden-right {
  z-index: 1;
  transform: translate(120%, -50%) scale(0.65);
  opacity: 0;
  pointer-events: none;
}

/* ========== Card Image ========== */
.card-image {
  position: relative;
  height: 42%;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.spot-card:hover .card-image img {
  transform: scale(1.08);
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom,
    rgba(0,0,0,0.05) 0%,
    rgba(0,0,0,0.45) 100%);
}

/* ========== Weather Badge ========== */
.weather-status-badge {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 8px 16px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(0,0,0,0.2);
  border: 1px solid rgba(255,255,255,0.25);
}

.weather-sunny {
  background: linear-gradient(135deg, rgba(251,191,36,0.9), rgba(245,158,11,0.9));
  color: #fff;
}

.weather-rainy {
  background: linear-gradient(135deg, rgba(96,165,250,0.9), rgba(59,130,246,0.9));
  color: #fff;
}

.weather-cloudy {
  background: linear-gradient(135deg, rgba(148,163,184,0.9), rgba(100,116,139,0.9));
  color: #fff;
}

.weather-snowy {
  background: linear-gradient(135deg, rgba(226,232,240,0.95), rgba(203,213,225,0.95));
  color: #475569;
}

.weather-icon { font-size: 18px; }

/* ========== Score Ring ========== */
.score-ring {
  position: absolute;
  top: 16px;
  right: 16px;
}

.score-circle {
  transition: stroke-dashoffset 1s cubic-bezier(0.34, 1.56, 0.64, 1);
}

/* ========== Card Content ========== */
.card-content {
  padding: 24px;
  height: 58%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background: #fafbfc;
}

.card-title {
  font-size: 24px;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 6px 0;
  letter-spacing: -0.5px;
  transition: color 0.3s ease;
}

.spot-card:hover .card-title {
  color: #4f46e5;
}

.card-location {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #64748b;
  font-size: 14px;
  margin: 0;
  font-weight: 500;
}

.card-description {
  color: #475569;
  font-size: 13px;
  line-height: 1.65;
  margin: 10px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 14px;
}

.tag {
  padding: 5px 12px;
  border-radius: 14px;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  box-shadow: 0 2px 6px rgba(0,0,0,0.1);
  transition: all 0.3s ease;
}

.tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(0,0,0,0.18);
}

/* ========== Forecast ========== */
.week-forecast {
  background: #fff;
  border-radius: 14px;
  padding: 14px;
  border: 1.5px solid rgba(0,0,0,0.08);
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
}

.forecast-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #64748b;
  font-weight: 600;
  margin-bottom: 10px;
}

.forecast-days {
  display: flex;
  gap: 6px;
  justify-content: space-between;
}

.forecast-day {
  flex: 1;
  text-align: center;
  background: #fafbfc;
  padding: 8px 4px;
  border-radius: 10px;
  transition: all 0.3s ease;
  border: 1px solid rgba(0,0,0,0.05);
}

.forecast-day:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  border-color: rgba(0,0,0,0.12);
  background: #fff;
}

.day-date {
  font-size: 10px;
  color: #94a3b8;
  margin-bottom: 4px;
  font-weight: 600;
}

.day-weather-icon { font-size: 18px; margin-bottom: 3px; }

.day-weather {
  font-size: 10px;
  color: #475569;
  font-weight: 500;
  margin-bottom: 4px;
}

.day-temp {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 3px;
  font-size: 11px;
  font-weight: 700;
}

.temp-max { color: #f59e0b; }

.temp-divider { color: #cbd5e1; font-weight: 400; }

.temp-min { color: #64748b; }

/* ========== Navigation Buttons ========== */
.nav-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: #fff;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  z-index: 20;
  color: #6366f1;
}

.nav-btn:hover:not(:disabled) {
  background: #4f46e5;
  color: #fff;
  transform: translateY(-50%) scale(1.1);
  border-color: #4f46e5;
  box-shadow: 0 8px 28px rgba(79,70,229,0.3);
}

.nav-btn:disabled {
  opacity: 0.25;
  cursor: not-allowed;
}

.prev-btn { left: 10px; }
.next-btn { right: 10px; }

/* ========== Dots ========== */
.carousel-dots {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 40px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #cbd5e1;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.dot:hover {
  background: #94a3b8;
  transform: scale(1.3);
}

.dot.active {
  background: #6366f1;
  width: 36px;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(99,102,241,0.4);
}

/* ========== Auto Play ========== */
.auto-play-row {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

.play-toggle-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 22px;
  background: #fff;
  border: 1.5px solid rgba(0,0,0,0.1);
  border-radius: 24px;
  font-size: 13px;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.play-toggle-btn:hover {
  border-color: rgba(0,0,0,0.18);
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
}

.play-toggle-btn.playing {
  color: #dc2626;
  border-color: rgba(220,38,38,0.2);
  background: #fef2f2;
}

/* ========== Responsive ========== */
@media (max-width: 1024px) {
  .carousel-container {
    padding: 0 60px;
    height: 480px;
  }
  .spot-card {
    width: 340px;
    height: 450px;
  }
  .section-main-title-block { font-size: 40px; }
}

@media (max-width: 768px) {
  .weather-recommendation { padding: 60px 0; }
  .section-main-title-block { font-size: 34px; }
  .carousel-container {
    padding: 0 50px;
    height: 440px;
  }
  .spot-card {
    width: 280px;
    height: 400px;
  }
  .nav-btn {
    width: 42px; height: 42px;
  }
  .card-title { font-size: 20px; }
  .card-content { padding: 18px; }
}
</style>
