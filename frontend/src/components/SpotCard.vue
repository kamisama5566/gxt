<template>
  <div
    class="spot-card"
    @click="handleClick"
    @mousemove="handleMouseMove"
    @mouseleave="handleMouseLeave"
  >
    <!-- 动态光泽层 -->
    <div class="card-shine" :style="shineStyle"></div>

    <div class="spot-image-wrapper">
      <el-image
        :src="image"
        fit="cover"
        class="spot-image"
      >
        <template #error>
          <div class="image-placeholder">
            <span>🏞️</span>
          </div>
        </template>
      </el-image>
      <div class="image-gradient"></div>

      <div class="spot-rating" v-if="spot.rating">
        <span class="star">⭐</span>
        <span class="rating-text">{{ spot.rating }}</span>
      </div>

      <div class="image-overlay">
        <div class="overlay-content">
          <span class="view-btn">探索详情</span>
          <span class="view-arrow">→</span>
        </div>
      </div>
    </div>

    <div class="spot-info">
      <div class="info-header">
        <h3 class="spot-name">{{ spot.name }}</h3>
        <div class="location-badge" v-if="spot.cityId">
          <span class="location-icon">📍</span>
          <span>{{ spot.cityName || '广西' }}</span>
        </div>
      </div>

      <p class="spot-desc">{{ truncatedDesc }}</p>

      <div class="spot-tags">
        <span
          v-for="(tag, index) in parsedTags.slice(0, 3)"
          :key="index"
          class="tag"
          :style="{ background: getTagColor(index) }"
        >
          {{ tag }}
        </span>
        <span v-if="parsedTags.length > 3" class="tag more-tag">
          +{{ parsedTags.length - 3 }}
        </span>
      </div>

      <div class="card-footer">
        <div class="footer-stats">
          <span class="stat-item">
            <span class="stat-icon">👁</span>
            <span>{{ spot.viewCount || 0 }}</span>
          </span>
          <span class="stat-divider"></span>
          <span class="stat-item">
            <span class="stat-icon">❤️</span>
            <span>{{ spot.likeCount || 0 }}</span>
          </span>
        </div>
        <span class="arrow-icon">
          <svg width="18" height="18" viewBox="0 0 20 20" fill="none">
            <path d="M5 10H15M15 10L10 5M15 10L10 15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  spot: { type: Object, required: true }
})

const router = useRouter()
const mouseX = ref(50)
const mouseY = ref(50)
const isHovering = ref(false)

const image = computed(() => {
  if (props.spot.images) {
    const images = typeof props.spot.images === 'string'
      ? JSON.parse(props.spot.images)
      : props.spot.images
    return images[0] || ''
  }
  return ''
})

const parsedTags = computed(() => {
  if (props.spot.tags) {
    return typeof props.spot.tags === 'string'
      ? JSON.parse(props.spot.tags)
      : props.spot.tags
  }
  return []
})

const truncatedDesc = computed(() => {
  const desc = props.spot.description || ''
  return desc.length > 80 ? desc.substring(0, 80) + '...' : desc
})

const shineStyle = computed(() => ({
  background: `radial-gradient(circle at ${mouseX.value}% ${mouseY.value}%, rgba(255,255,255,0.35) 0%, transparent 55%)`,
  opacity: isHovering.value ? 1 : 0,
  transition: 'opacity 0.3s ease'
}))

const handleMouseMove = (e) => {
  const rect = e.currentTarget.getBoundingClientRect()
  mouseX.value = ((e.clientX - rect.left) / rect.width) * 100
  mouseY.value = ((e.clientY - rect.top) / rect.height) * 100
}

const handleMouseLeave = () => {
  mouseX.value = 50
  mouseY.value = 50
  isHovering.value = false
}

const getTagColor = (index) => {
  const colors = [
    'linear-gradient(135deg, #4338ca 0%, #6366f1 100%)',
    'linear-gradient(135deg, #db2777 0%, #f5576c 100%)',
    'linear-gradient(135deg, #0284c7 0%, #0ea5e9 100%)',
    'linear-gradient(135deg, #059669 0%, #10b981 100%)',
    'linear-gradient(135deg, #d97706 0%, #f59e0b 100%)'
  ]
  return colors[index % colors.length]
}

const handleClick = () => {
  router.push(`/spot/${props.spot.id}`)
}
</script>

<style scoped>
.spot-card {
  position: relative;
  background: #fff;
  border-radius: 18px;
  overflow: hidden;
  cursor: pointer;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow:
    0 1px 3px rgba(0,0,0,0.04),
    0 6px 20px rgba(0,0,0,0.06);
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.spot-card:hover {
  transform: translateY(-4px);
  box-shadow:
    0 1px 3px rgba(0,0,0,0.06),
    0 14px 40px rgba(0,0,0,0.1);
  border-color: rgba(99,102,241,0.3);
}

.spot-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 18px;
  padding: 1px;
  background: linear-gradient(135deg, rgba(255,255,255,0.4), rgba(255,255,255,0));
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
  pointer-events: none;
  z-index: 100;
  mix-blend-mode: overlay;
  border-radius: 18px;
}

/* -- Image -- */
.spot-image-wrapper {
  position: relative;
  height: 240px;
  overflow: hidden;
}

.spot-image {
  width: 100%;
  height: 100%;
  transition: transform 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.spot-card:hover .spot-image {
  transform: scale(1.08);
}

.image-gradient {
  position: absolute;
  bottom: 0; left: 0; right: 0;
  height: 55%;
  background: linear-gradient(to top,
    rgba(0,0,0,0.6) 0%,
    rgba(0,0,0,0.2) 50%,
    transparent 100%);
  pointer-events: none;
  z-index: 2;
}

.spot-rating {
  position: absolute;
  top: 16px; right: 16px;
  background: rgba(15,23,42,0.8);
  padding: 6px 14px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 5px;
  box-shadow: 0 4px 14px rgba(0,0,0,0.25);
  z-index: 10;
  border: 1px solid rgba(255,255,255,0.12);
}

.star { font-size: 14px; }

.rating-text {
  font-size: 14px;
  font-weight: 700;
  color: #fbbf24;
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: rgba(99,102,241,0.75);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.35s ease;
  z-index: 5;
}

.spot-card:hover .image-overlay {
  opacity: 1;
}

.overlay-content {
  display: flex;
  align-items: center;
  gap: 12px;
  transform: translateY(20px);
  transition: transform 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.spot-card:hover .overlay-content {
  transform: translateY(0);
}

.view-btn {
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  padding: 12px 28px;
  border: 1px solid rgba(255,255,255,0.25);
  border-radius: 28px;
  background: rgba(255,255,255,0.15);
  transition: all 0.3s ease;
}

.view-btn:hover {
  background: rgba(255,255,255,0.25);
  border-color: rgba(255,255,255,0.4);
}

.view-arrow {
  color: #fff;
  font-size: 24px;
  font-weight: 600;
}

/* -- Placeholder -- */
.image-placeholder {
  width: 100%;
  height: 100%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64px;
}

/* -- Info Content -- */
.spot-info {
  padding: 22px 24px 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  background: #fafbfc;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
}

.spot-name {
  font-size: 20px;
  font-weight: 800;
  color: #1e293b;
  margin: 0;
  flex: 1;
  letter-spacing: -0.3px;
  transition: color 0.3s ease;
}

.spot-card:hover .spot-name {
  color: #4f46e5;
}

.location-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: #f1f5f9;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  font-size: 12px;
  color: #64748b;
  font-weight: 600;
  white-space: nowrap;
}

.location-icon { font-size: 12px; }

.spot-desc {
  font-size: 14px;
  color: #64748b;
  line-height: 1.7;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* -- Tags -- */
.spot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  padding: 5px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 6px rgba(0,0,0,0.1);
}

.tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.18);
}

.more-tag {
  background: #e2e8f0 !important;
  color: #64748b;
}

/* -- Footer -- */
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid #e5e7eb;
}

.footer-stats {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #94a3b8;
  font-weight: 500;
}

.stat-icon { font-size: 15px; }

.stat-divider {
  width: 1px;
  height: 16px;
  background: #e2e8f0;
}

.arrow-icon {
  color: #94a3b8;
  transition: all 0.35s ease;
}

.spot-card:hover .arrow-icon {
  color: #6366f1;
  transform: translateX(4px);
}

@media (max-width: 768px) {
  .spot-image-wrapper { height: 200px; }
  .spot-info { padding: 18px; }
  .spot-name { font-size: 18px; }
  .location-badge { display: none; }
}
</style>
