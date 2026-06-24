<template>
  <div class="home">
    <!-- 主页内容 -->
    <div class="main-content">
      <!-- Hero Section with Video Background -->
      <section class="hero">
        <!-- 视频轮播 -->
        <div class="hero-video-container">
          <video
              v-for="(video, index) in videos"
              :key="index"
              :ref="el => { if (el) videoRefs[index] = el }"
              :class="['hero-video', { active: currentVideo === index }]"
              :src="video.url"
              muted
              loop
              playsinline
              preload="metadata"
          ></video>
        </div>

        <!-- 视频切换指示器 -->
        <div class="video-indicators">
          <div
              v-for="(video, index) in videos"
              :key="index"
              :class="['indicator', { active: currentVideo === index }]"
              @click="switchVideo(index)"
          >
            <div class="indicator-progress"></div>
          </div>
        </div>

        <div class="hero-overlay"></div>
        <div class="hero-content">
          <h1 class="hero-title">发现广西之美</h1>
          <p class="hero-subtitle">探索壮美山水，感受民族风情</p>
          <el-button type="primary" size="large" class="cta-button glass-btn glass-btn-primary glass-btn-round" @click="scrollToIntro">
            开始探索
            <el-icon style="margin-left: 8px"><ArrowRight /></el-icon>
          </el-button>
        </div>
      </section>

      <!-- 走进广西 Section -->
      <section class="intro-section-new" ref="introSection">
        <div class="intro-decoration">
          <div class="deco-circle circle-1"></div>
          <div class="deco-circle circle-2"></div>
          <div class="deco-circle circle-3"></div>
        </div>

        <div class="intro-container-new">
          <div class="section-header-block">
            <div class="section-eyebrow-block">
              <span class="eyebrow-line-block"></span>
              <span class="eyebrow-text-block">GUANGXI INTRO</span>
              <span class="eyebrow-line-block"></span>
            </div>
            <h2 class="section-main-title-block intro-title-gradient">走进广西</h2>
            <p class="section-main-subtitle-block">Discover the Beauty of Guangxi</p>
          </div>

          <div class="intro-content-new">
            <div class="intro-text-new" ref="introText">
              <div class="text-highlight-new">
                <div class="highlight-icon-new">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <path d="M12 2L2 7L12 12L22 7L12 2Z" fill="#059669"/>
                    <path d="M2 17L12 22L22 17" stroke="#059669" stroke-width="2" stroke-linecap="round"/>
                    <path d="M2 12L12 17L22 12" stroke="#059669" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </div>
                <p>
                  广西，简称"桂"，地处中国华南地区，是中国唯一沿海的少数民族自治区。全区总面积约23.76万平方千米，下辖14个地级市，常住人口超5000万，首府为南宁市。
                </p>
              </div>
              <div class="text-content-new">
                <p>
                  广西是世界级的旅游资源宝库与多民族文化大观园，承载着千年壮乡古韵、喀斯特地貌奇观与现代都市风貌，以"山水甲天下、民族风情浓、海滨风光美、边关风光奇"四大特色闻名，被誉为"中国绿城""民歌之乡"。
                </p>
              </div>

              <div class="quick-stats-new">
                <div class="stat-item-new">
                  <div class="stat-number-new">14</div>
                  <div class="stat-label-new">地级市</div>
                </div>
                <div class="stat-divider-new"></div>
                <div class="stat-item-new">
                  <div class="stat-number-new">5000<span class="stat-plus">+</span></div>
                  <div class="stat-label-new">万人口</div>
                </div>
                <div class="stat-divider-new"></div>
                <div class="stat-item-new">
                  <div class="stat-number-new">23.76</div>
                  <div class="stat-label-new">万km²</div>
                </div>
              </div>
            </div>

            <div class="intro-media-new">
              <div class="media-wrapper-new">
                <video
                  ref="introVideo"
                  src="/video/3850448-hd_1920_1080_24fps.mp4"
                  alt="广西风光"
                  class="intro-video-new"
                  autoplay
                  muted
                  loop
                  playsinline
                ></video>
                <div class="media-badge-new">
                  <span class="badge-dot-new"></span>
                  热门推荐
                </div>
              </div>
            </div>
          </div>

          <!-- 特色标签 -->
          <div class="intro-features-new">
            <div class="feature-item-new" v-for="(feature, index) in features" :key="index">
              <div class="feature-icon-wrap-new">
                <span class="feature-emoji-new">{{ feature.icon }}</span>
              </div>
              <div class="feature-text-new">
                <h3 class="feature-title-new">{{ feature.title }}</h3>
                <p class="feature-desc-new">{{ feature.desc }}</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Feature Accordion: 地理区位 / 经济农业 / 民族风情 -->
      <FeatureAccordion :ethnicGroups="ethnicGroups" :festivals="festivals" />

      <!-- Weather Recommendation Section -->
      <section class="weather-section">
        <WeatherRecommendation />
      </section>

      <!-- City Recommendation Section -->
      <section class="city-recommendation-section">
        <CityRecommendation />
      </section>

      <!-- Hot Spots Section -->
      <section class="hot-spots-new">
        <div class="hot-spots-container">
          <div class="section-header-block">
            <div class="section-eyebrow-block">
              <span class="eyebrow-line-block"></span>
              <span class="eyebrow-text-block">HOT SPOTS</span>
              <span class="eyebrow-line-block"></span>
            </div>
            <h2 class="section-main-title-block spots-title-gradient">热门推荐</h2>
            <p class="section-main-subtitle-block">探索广西最具魅力的旅游胜地</p>
          </div>

          <div v-loading="loading" class="spots-grid-new">
            <SpotCard
                v-for="(spot, index) in hotSpots"
                :key="spot.id"
                :spot="spot"
                :style="{ animationDelay: `${index * 0.1}s` }"
            />
          </div>

          <div class="view-more-new">
            <button class="explore-more-btn-new" @click="scrollToIntro">
              <span>探索更多景点</span>
              <svg width="18" height="18" viewBox="0 0 18 18" fill="none">
                <path d="M3 9H15M15 9L10 4M15 9L10 14" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, onBeforeUnmount, nextTick } from 'vue'
import { ArrowRight } from '@element-plus/icons-vue'
import gsap from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'
import axios from 'axios'
import WeatherRecommendation from '../components/WeatherRecommendation.vue'
import CityRecommendation from '../components/CityRecommendation.vue'
import SpotCard from '../components/SpotCard.vue'
import FeatureAccordion from '../components/FeatureAccordion.vue'

gsap.registerPlugin(ScrollTrigger)

const hotSpots = ref([])
const loading = ref(false)
const introText = ref(null)
const introSection = ref(null)
const currentVideo = ref(0)
const videoRefs = ref({})
let videoInterval = null
let scrollTriggers = []
let preloadTimer = null

const scrollToIntro = () => {
  introSection.value?.scrollIntoView({ behavior: 'smooth' })
}

// 视频列表 - 从 public/video 目录获取
const videos = [
  {
    url: '/video/11933989_1920_1080_50fps.mp4',
    name: '桂林山水'
  },
  {
    url: '/video/13055739_3840_2160_60fps.mp4',
    name: '德天瀑布'
  },
  {
    url: '/video/14966803_3840_2160_60fps.mp4',
    name: '北海银滩'
  },
  {
    url: '/video/18029101-uhd_3840_2160_30fps.mp4',
    name: '龙脊梯田'
  }
]

const features = [
  {
    icon: '🏔️',
    title: '山水甲天下',
    desc: '桂林山水甲天下，阳朔山水甲桂林'
  },
  {
    icon: '🎭',
    title: '民族风情',
    desc: '壮、瑶、苗、等多民族文化交融'
  },
  {
    icon: '🏖️',
    title: '海滨风光',
    desc: '北海银滩、涠洲岛等绝美海景'
  },
  {
    icon: '🏯',
    title: '边关奇观',
    desc: '德天瀑布、友谊关等边关胜景'
  }
]

const ethnicGroups = [
  {
    name: '壮族',
    icon: '🎭',
    desc: '中国人口最多的少数民族，主要聚居在广西。拥有铜鼓文化、壮锦织绣、山歌对唱等璀璨文化遗产。',
    tags: ['壮锦', '铜鼓', '歌圩', '三月三'],
    color: '#dc2626'
  },
  {
    name: '瑶族',
    icon: '💎',
    desc: '以精美银饰和刺绣闻名，盘王节是瑶族最盛大的传统节日，长鼓舞被列为非物质文化遗产。',
    tags: ['盘王节', '银饰', '长鼓舞', '刺绣'],
    color: '#7c3aed'
  },
  {
    name: '苗族',
    icon: '🌸',
    desc: '苗族服饰被誉为"穿在身上的史书"，芦笙节热闹非凡，苗年是最重要的传统节日。',
    tags: ['苗绣', '芦笙节', '银饰', '苗年'],
    color: '#db2777'
  },
  {
    name: '侗族',
    icon: '🏛️',
    desc: '侗族大歌是世界非物质文化遗产，风雨桥和鼓楼是侗族建筑的杰出代表。',
    tags: ['侗族大歌', '风雨桥', '鼓楼', '百家宴'],
    color: '#0891b2'
  },
  {
    name: '仫佬族',
    icon: '🎋',
    desc: '广西独有的少数民族，依饭节是仫佬族最隆重的传统节日，感恩还愿、庆贺丰收。',
    tags: ['依饭节', '竹编', '刺绣'],
    color: '#059669'
  },
  {
    name: '京族',
    icon: '🌊',
    desc: '中国唯一的海洋民族，聚居在防城港。哈节是京族最盛大的传统节日，唱哈祭祖。',
    tags: ['哈节', '独弦琴', '渔业', '海鲜'],
    color: '#2563eb'
  }
]

const festivals = [
  { name: '壮族三月三', ethnic: '壮族', date: '农历三月三', color: '#dc2626' },
  { name: '瑶族盘王节', ethnic: '瑶族', date: '农历十月十六', color: '#7c3aed' },
  { name: '苗族苗年', ethnic: '苗族', date: '农历十月', color: '#db2777' },
  { name: '侗族大歌节', ethnic: '侗族', date: '农历十一月', color: '#0891b2' },
  { name: '京族哈节', ethnic: '京族', date: '农历正月', color: '#2563eb' },
  { name: '仫佬族依饭节', ethnic: '仫佬族', date: '农历冬至前后', color: '#059669' }
]

const playVideo = (index) => {
  const el = videoRefs.value[index]
  if (el && el.paused) {
    el.play().catch(() => {})
  }
}

const pauseVideo = (index) => {
  const el = videoRefs.value[index]
  if (el && !el.paused) {
    el.pause()
  }
}

const preloadNextVideo = (index) => {
  const nextIndex = (index + 1) % videos.length
  const el = videoRefs.value[nextIndex]
  if (el && el.preload === 'none') {
    el.preload = 'metadata'
    el.load()
  }
}

const switchVideo = (index) => {
  const prev = currentVideo.value
  pauseVideo(prev)
  currentVideo.value = index
  playVideo(index)
  preloadNextVideo(index)
  resetVideoTimer()
}

const nextVideo = () => {
  const prev = currentVideo.value
  const next = (prev + 1) % videos.length
  pauseVideo(prev)
  currentVideo.value = next
  playVideo(next)
  preloadNextVideo(next)
}

const resetVideoTimer = () => {
  if (videoInterval) clearInterval(videoInterval)
  if (preloadTimer) clearTimeout(preloadTimer)
  videoInterval = setInterval(nextVideo, 8000)
  // 在切换前2秒预加载下一个视频
  preloadTimer = setTimeout(() => {
    preloadNextVideo(currentVideo.value)
  }, 6000)
}

const fetchHotSpots = async () => {
  try {
    loading.value = true
    const res = await axios.get('/api/spots')
    hotSpots.value = res.data.slice(0, 8)
  } catch (e) {
    console.error('获取热门景点失败', e)
  } finally {
    loading.value = false
  }
}

const setupScrollAnimations = () => {
  scrollTriggers.push(
    gsap.from('.hot-spots-new .section-header-block', {
      scrollTrigger: {
        trigger: '.hot-spots-new',
        start: 'top 90%',
        toggleActions: 'play none none reverse'
      },
      y: 40,
      opacity: 0,
      duration: 0.8,
      ease: 'power3.out'
    })
  )
  scrollTriggers.push(
    gsap.from('.hot-spots-new .spots-grid-new > *', {
      scrollTrigger: {
        trigger: '.hot-spots-new .spots-grid-new',
        start: 'top 85%',
        toggleActions: 'play none none reverse'
      },
      y: 50,
      opacity: 0,
      duration: 0.6,
      stagger: 0.1,
      ease: 'power3.out'
    })
  )
}

onMounted(() => {
  resetVideoTimer()

  nextTick(() => {
    playVideo(0)
    setupScrollAnimations()
  })

  setTimeout(() => {
    fetchHotSpots()
  }, 1500)
})

onUnmounted(() => {
  if (videoInterval) clearInterval(videoInterval)
  if (preloadTimer) clearTimeout(preloadTimer)

  videos.forEach((_, i) => pauseVideo(i))

  scrollTriggers.forEach(trigger => {
    if (trigger.kill) trigger.kill()
  })
  ScrollTrigger.getAll().forEach(trigger => trigger.kill())
})

onBeforeUnmount(() => {
  scrollTriggers.forEach(trigger => trigger.kill())
})
</script>

<style scoped>
/* Hero Section */
.hero {
  position: relative;
  height: 100vh;
  min-height: 600px;
  overflow: hidden;
}

/* Hero 底部渐变过渡 - 无缝衔接浅色主题 */
.hero::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 160px;
  background: linear-gradient(to bottom,
    transparent 0%,
    transparent 20%,
    rgba(248, 250, 252, 0.2) 60%,
    #f8fafc 100%
  );
  pointer-events: none;
  z-index: 2;
}

/* 视频轮播容器 */
.hero-video-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
}

.hero-video {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0;
  transition: opacity 1.5s ease-in-out;
}

.hero-video.active {
  opacity: 0.7;
}

/* 视频切换指示器 */
.video-indicators {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 12px;
  z-index: 3;
}

.indicator {
  width: 40px;
  height: 4px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 2px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
}

.indicator:hover {
  background: rgba(255, 255, 255, 0.5);
}

.indicator.active {
  background: rgba(255, 255, 255, 0.3);
}

.indicator-progress {
  height: 100%;
  background: white;
  border-radius: 2px;
  width: 0%;
  animation: progress 8s linear infinite;
}

.indicator.active .indicator-progress {
  animation: progress 8s linear;
}

@keyframes progress {
  from {
    width: 0%;
  }
  to {
    width: 100%;
  }
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(ellipse at center, transparent 40%, rgba(15, 23, 42, 0.25) 80%, rgba(15, 23, 42, 0.45) 100%);
  z-index: 1;
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  color: #f1f5f9;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.hero-title {
  font-size: 72px;
  font-weight: 700;
  margin-bottom: 20px;
  animation: fadeInUp 1s ease;
  color: rgba(255, 255, 255, 0.85);
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
}

.hero-subtitle {
  font-size: 24px;
  margin-bottom: 40px;
  opacity: 0.85;
  animation: fadeInUp 1s ease 0.2s both;
  color: rgba(255, 255, 255, 0.8);
}

.cta-button {
  padding: 16px 40px;
  font-size: 18px;
  border-radius: 30px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.15) 0%, rgba(255, 255, 255, 0.08) 100%);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  animation: fadeInUp 1s ease 0.4s both;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.cta-button:hover {
  transform: translateY(-3px);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.25) 0%, rgba(255, 255, 255, 0.15) 100%);
  border-color: rgba(255, 255, 255, 0.5);
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ========== 走进广西 Section ========== */
.intro-section-new {
  position: relative;
  padding: 100px 0 80px;
  overflow: hidden;
}

.intro-container-new {
  width: min(1100px, calc(100% - 48px));
  margin: 0 auto;
}

/* -- 区域标题块 -- */
.section-header-block {
  text-align: center;
  margin-bottom: 52px;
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

.intro-title-gradient {
  background: linear-gradient(135deg, #065f46 0%, #059669 40%, #34d399 100%);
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

/* -- 左右两栏布局 -- */
.intro-content-new {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 28px;
  align-items: start;
  margin-bottom: 42px;
}

/* -- 左侧文字卡片 -- */
.intro-text-new {
  display: flex;
  flex-direction: column;
  gap: 24px;
  background: #fafbfc;
  border-radius: 20px;
  padding: 32px;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.text-highlight-new {
  display: flex;
  gap: 16px;
  padding: 22px;
  background: linear-gradient(135deg, #ecfdf5 0%, #f0fdf4 100%);
  border-radius: 14px;
  border: 1px solid rgba(16, 185, 129, 0.2);
  border-left: 4px solid #10b981;
}

.highlight-icon-new {
  flex-shrink: 0;
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #d1fae5, #a7f3d0);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(16, 185, 129, 0.25);
  box-shadow: 0 2px 8px rgba(5, 150, 105, 0.1);
}

.text-highlight-new p {
  font-size: 17px;
  line-height: 1.8;
  color: #065f46;
  font-weight: 500;
}

.text-content-new p {
  font-size: 16px;
  line-height: 2;
  color: #4b5563;
  text-align: justify;
}

/* -- 三列数据统计 -- */
.quick-stats-new {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 0 4px;
  margin-top: 4px;
}

.stat-item-new {
  text-align: center;
  flex: 1;
  background: #fff;
  border: 1.5px solid rgba(0,0,0,0.08);
  border-radius: 16px;
  padding: 20px 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  transition: all 0.35s cubic-bezier(0.25,0.46,0.45,0.94);
}

.stat-item-new:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 28px rgba(5, 150, 105, 0.12);
  border-color: rgba(16, 185, 129, 0.3);
}

.stat-number-new {
  font-size: 34px;
  font-weight: 800;
  background: linear-gradient(135deg, #059669, #34d399);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
  margin-bottom: 6px;
}

.stat-plus {
  font-size: 24px;
}

.stat-label-new {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.stat-divider-new {
  display: none;
}

/* -- 右侧视频卡片 -- */
.intro-media-new {
  position: relative;
}

.media-wrapper-new {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow:
    0 4px 16px rgba(0,0,0,0.06),
    0 1px 3px rgba(0,0,0,0.04);
  transition: all 0.4s cubic-bezier(0.4,0,0.2,1);
  background: #fafbfc;
}

.media-wrapper-new:hover {
  transform: translateY(-4px);
  box-shadow:
    0 14px 40px rgba(5, 150, 105, 0.12),
    0 1px 3px rgba(0,0,0,0.06);
  border-color: rgba(16, 185, 129, 0.35);
}

.intro-video-new {
  width: 100%;
  height: 100%;
  aspect-ratio: 4/3;
  object-fit: cover;
  display: block;
  transition: transform 0.6s ease;
}

.media-wrapper-new:hover .intro-video-new {
  transform: scale(1.05);
}

.media-badge-new {
  position: absolute;
  top: 18px;
  left: 18px;
  padding: 8px 16px;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border: 1px solid rgba(16, 185, 129, 0.2);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: #059669;
  display: flex;
  align-items: center;
  gap: 6px;
}

.badge-dot-new {
  width: 8px;
  height: 8px;
  background: #ef4444;
  border-radius: 50%;
  animation: badge-blink 1.5s infinite;
}

@keyframes badge-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

/* -- 四大特色卡片 -- */
.intro-features-new {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.feature-item-new {
  position: relative;
  padding: 24px 18px 20px;
  background: #fafbfc;
  border-radius: 16px;
  border: 1.5px solid rgba(0,0,0,0.1);
  transition: all 0.35s cubic-bezier(0.25,0.46,0.45,0.94);
  cursor: pointer;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-item-new:nth-child(1) { --feat: #16a34a; --feat-bg: #f0fdf4; }
.feature-item-new:nth-child(2) { --feat: #dc2626; --feat-bg: #fef2f2; }
.feature-item-new:nth-child(3) { --feat: #0891b2; --feat-bg: #ecfeff; }
.feature-item-new:nth-child(4) { --feat: #d97706; --feat-bg: #fffbeb; }

.feature-item-new:nth-child(1) { border-top: 3px solid var(--feat); }
.feature-item-new:nth-child(2) { border-top: 3px solid var(--feat); }
.feature-item-new:nth-child(3) { border-top: 3px solid var(--feat); }
.feature-item-new:nth-child(4) { border-top: 3px solid var(--feat); }

.feature-item-new:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 32px rgba(0,0,0,0.1);
  border-color: var(--feat);
  background: var(--feat-bg);
}

.feature-icon-wrap-new {
  width: 44px;
  height: 44px;
  background: var(--feat-bg);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid color-mix(in srgb, var(--feat) 20%, transparent);
  transition: all 0.35s ease;
}

.feature-item-new:hover .feature-icon-wrap-new {
  transform: scale(1.1);
  box-shadow: 0 3px 12px color-mix(in srgb, var(--feat) 25%, transparent);
}

.feature-emoji-new {
  font-size: 22px;
  line-height: 1;
  transition: transform 0.35s ease;
}

.feature-item-new:hover .feature-emoji-new { transform: scale(1.15); }

.feature-text-new h3 {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px 0;
  transition: color 0.3s ease;
}

.feature-item-new:hover .feature-text-new h3 { color: var(--feat); }

.feature-text-new p {
  font-size: 13px;
  color: #78716c;
  margin: 0;
  line-height: 1.5;
}

@media (max-width: 900px) {
  .intro-features-new {
    grid-template-columns: repeat(2, 1fr);
  }
  .intro-content-new {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 520px) {
  .intro-features-new {
    grid-template-columns: 1fr;
  }
}

/* -- 装饰光圈 -- */
.intro-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.06;
}

.circle-1 {
  width: 500px; height: 500px;
  background: radial-gradient(circle, #10b981 0%, transparent 70%);
  top: -100px; right: -100px;
}

.circle-2 {
  width: 350px; height: 350px;
  background: radial-gradient(circle, #059669 0%, transparent 70%);
  bottom: 80px; left: -80px;
}

.circle-3 {
  width: 250px; height: 250px;
  background: radial-gradient(circle, #34d399 0%, transparent 70%);
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
}

/* -- 以下为共用的 section 样式 -- */
.weather-section {
  position: relative;
}


/* ========== Hot Spots Section ========== */
.hot-spots-new {
  position: relative;
  padding: 100px 0;
  overflow: hidden;
}

.hot-spots-container {
  width: min(1300px, calc(100% - 48px));
  margin: 0 auto;
}

.spots-title-gradient {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #a78bfa 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.spots-grid-new {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 32px;
  padding: 20px 0;
}

.spots-grid-new > * {
  animation: fadeInUp3D 0.8s cubic-bezier(0.34, 1.56, 0.64, 1) both;
}

@keyframes fadeInUp3D {
  from {
    opacity: 0;
    transform: translateY(40px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.view-more-new {
  text-align: center;
  margin-top: 56px;
}

.explore-more-btn-new {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 14px 36px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 28px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: 1px solid rgba(129, 140, 248, 0.4);
  color: #fff;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.25);
}

.explore-more-btn-new:hover {
  transform: translateY(-3px);
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  border-color: rgba(165, 180, 252, 0.6);
  box-shadow: 0 8px 32px rgba(99, 102, 241, 0.4);
}

.explore-more-btn-new svg {
  transition: transform 0.3s ease;
}

.explore-more-btn-new:hover svg {
  transform: translateX(4px);
}
</style>