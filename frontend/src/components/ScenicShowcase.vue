<template>
  <div class="scenic-showcase">
    <div
        v-for="(spot, index) in spots"
        :key="spot.id"
        class="scenic-section"
        :class="{ 'active': activeIndex === index }"
    >
      <div class="scenic-background">
        <img :src="getSpotImage(spot)" :alt="spot.name" />
        <div class="scenic-overlay"></div>
      </div>

      <div class="scenic-content">
        <div class="content-wrapper">
          <div class="scenic-number">0{{ index + 1 }}</div>
          <h2 class="scenic-title">{{ spot.name }}</h2>
          <p class="scenic-location">
            <el-icon><Location /></el-icon>
            {{ getCityName(spot.cityId) }}
          </p>
          <p class="scenic-description">{{ spot.description }}</p>
          <div class="scenic-tags">
            <el-tag
                v-for="tag in getSpotTags(spot).slice(0, 4)"
                :key="tag"
                size="large"
                class="tag"
            >
              {{ tag }}
            </el-tag>
          </div>
          <el-button
              type="primary"
              size="large"
              class="explore-btn"
              @click="goToDetail(spot.id)"
          >
            查看详情
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>

      <div class="scroll-indicator" v-if="index === spots.length - 1">
        <el-icon class="arrow-down"><ArrowDown /></el-icon>
        <span>继续探索更多</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { Location, ArrowRight, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const spots = ref([])
const activeIndex = ref(0)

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

const getCityName = (cityId) => {
  const cityMap = {
    1: '南宁', 2: '柳州', 3: '桂林', 4: '梧州',
    5: '北海', 6: '防城港', 7: '钦州', 8: '贵港',
    9: '玉林', 10: '百色', 11: '贺州', 12: '河池',
    13: '来宾', 14: '崇左'
  }
  return cityMap[cityId] || '未知城市'
}

const goToDetail = (spotId) => {
  router.push(`/spot/${spotId}`)
}

const fetchSpots = async () => {
  try {
    const res = await axios.get('/api/spots/explore')
    spots.value = res.data.slice(0, 10)
  } catch (e) {
    console.error('获取景点数据失败', e)
  }
}

const handleScroll = () => {
  const windowHeight = window.innerHeight
  const scrollTop = window.pageYOffset || document.documentElement.scrollTop

  spots.value.forEach((_, index) => {
    const sectionTop = index * windowHeight
    const sectionBottom = sectionTop + windowHeight

    if (scrollTop >= sectionTop - windowHeight / 2 && scrollTop < sectionBottom - windowHeight / 2) {
      activeIndex.value = index
    }
  })
}

onMounted(() => {
  fetchSpots()
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.scenic-showcase {
  position: relative;
}

.scenic-section {
  position: relative;
  height: 100vh;
  width: 100%;
  overflow: hidden;
  scroll-snap-align: start;
}

.scenic-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
}

.scenic-background img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 1.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.scenic-section.active .scenic-background img {
  transform: scale(1.05);
}

.scenic-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(
      to right,
      rgba(15, 23, 42, 0.9) 0%,
      rgba(15, 23, 42, 0.6) 50%,
      rgba(15, 23, 42, 0.3) 100%
  );
}

.scenic-content {
  position: relative;
  z-index: 2;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 10%;
}

.content-wrapper {
  max-width: 700px;
  opacity: 0;
  transform: translateY(60px);
  transition: all 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.scenic-section.active .content-wrapper {
  opacity: 1;
  transform: translateY(0);
}

.scenic-number {
  font-size: 120px;
  font-weight: 900;
  color: rgba(255, 255, 255, 0.1);
  line-height: 1;
  margin-bottom: -20px;
  animation: fadeIn 1s ease 0.2s both;
}

.scenic-section.active .scenic-number {
  animation: fadeIn 1s ease 0.2s both;
}

.scenic-title {
  font-size: 64px;
  font-weight: 700;
  color: white;
  margin: 0 0 20px 0;
  text-shadow: 2px 4px 20px rgba(0, 0, 0, 0.5);
  line-height: 1.1;
}

.scenic-section.active .scenic-title {
  animation: slideInLeft 0.8s ease 0.3s both;
}

.scenic-location {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 18px;
  margin-bottom: 24px;
}

.scenic-section.active .scenic-location {
  animation: slideInLeft 0.8s ease 0.4s both;
}

.scenic-description {
  color: rgba(255, 255, 255, 0.9);
  font-size: 18px;
  line-height: 1.8;
  margin-bottom: 30px;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.scenic-section.active .scenic-description {
  animation: slideInLeft 0.8s ease 0.5s both;
}

.scenic-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 40px;
}

.scenic-section.active .scenic-tags {
  animation: slideInLeft 0.8s ease 0.6s both;
}

.tag {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  backdrop-filter: blur(10px);
  font-size: 14px;
  padding: 8px 16px;
}

.explore-btn {
  padding: 16px 40px;
  font-size: 18px;
  border-radius: 30px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 8px 30px rgba(59, 130, 246, 0.4);
  transition: all 0.3s ease;
}

.explore-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 40px rgba(59, 130, 246, 0.6);
}

.scenic-section.active .explore-btn {
  animation: slideInLeft 0.8s ease 0.7s both;
}

.scroll-indicator {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  animation: bounce 2s infinite;
}

.arrow-down {
  font-size: 32px;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-40px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateX(-50%) translateY(0);
  }
  40% {
    transform: translateX(-50%) translateY(-10px);
  }
  60% {
    transform: translateX(-50%) translateY(-5px);
  }
}

@media (max-width: 1024px) {
  .scenic-title {
    font-size: 48px;
  }

  .scenic-number {
    font-size: 80px;
  }

  .content-wrapper {
    max-width: 500px;
  }
}

@media (max-width: 768px) {
  .scenic-content {
    padding: 0 5%;
  }

  .scenic-title {
    font-size: 36px;
  }

  .scenic-number {
    font-size: 60px;
  }

  .scenic-description {
    font-size: 16px;
  }
}
</style>
