
<template>
  <div class="city-recommendation-new">
    <div class="city-container">
      <div class="section-header-block">
        <div class="section-eyebrow-block">
          <span class="eyebrow-line-block"></span>
          <span class="eyebrow-text-block">CITIES</span>
          <span class="eyebrow-line-block"></span>
        </div>
        <h2 class="section-main-title-block city-title-gradient">市州推荐</h2>
        <p class="section-main-subtitle-block">探索广西14个地级市的独特魅力</p>
      </div>

    <div class="city-content-new">
      <!-- 左侧：景点图片展示区 -->
      <div class="city-showcase-new">
        <transition name="fade" mode="out-in">
          <div :key="selectedCity.id" class="showcase-wrapper">
            <div class="showcase-image">
              <img 
                :src="getCityImage(selectedCity)" 
                :alt="selectedCity.name"
                :class="{ loading: !loadedImages.has(getCityImage(selectedCity)) }"
                @load="handleImageLoad(getCityImage(selectedCity))"
                @error="handleImageError"
              />
              <div v-if="!loadedImages.has(getCityImage(selectedCity))" class="image-loading">
                <div class="loading-spinner"></div>
              </div>
              <div class="image-overlay"></div>
              <div class="city-name-badge">
                <h3>{{ selectedCity.name }}</h3>
              </div>
            </div>
          </div>
        </transition>
      </div>

      <!-- 右侧：城市选择网格 -->
      <div class="city-selection-new">
        <div class="city-grid-new">
          <button
              v-for="city in cities"
              :key="city.id"
              class="city-btn"
              :class="{ active: selectedCity.id === city.id }"
              @mouseenter="handleCityHover(city)"
              @click="handleCityClick(city)"
          >
            <span class="city-name">{{ city.name }}</span>
          </button>
        </div>

        <!-- 城市介绍卡片 -->
        <transition name="slide-up" mode="out-in">
          <div :key="selectedCity.id" class="city-description-card">
            <div class="card-header">
              <h4>{{ selectedCity.name }}简介</h4>
            </div>
            <p class="card-text">{{ selectedCity.description || getDefaultDescription(selectedCity.name) }}</p>
          </div>
        </transition>
      </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const cities = ref([])
const selectedCity = ref({})
const isImageLoading = ref(false)
const loadedImages = ref(new Set())

// 城市图片映射 - 使用本地图片（同时支持带"市"和不带"市"的名称）
const cityImageMap = {
  '南宁市': '/image/nanning.jpg',
  '柳州': '/image/liuzhou.jpg',
  '柳州市': '/image/liuzhou.jpg',
  '桂林': '/image/guilin.jpg',
  '桂林市': '/image/guilin.jpg',
  '梧州': '/image/wuzhou.jpg',
  '梧州市': '/image/wuzhou.jpg',
  '北海': '/image/beihai.jpg',
  '北海市': '/image/beihai.jpg',
  '防城港': '/image/fangchenggang.jpg',
  '防城港市': '/image/fangchenggang.jpg',
  '钦州': '/image/qinzhou.jpg',
  '钦州市': '/image/qinzhou.jpg',
  '贵港': '/image/guigang.jpg',
  '贵港市': '/image/guigang.jpg',
  '玉林': '/image/yulin.jpg',
  '玉林市': '/image/yulin.jpg',
  '百色': '/image/baise.jpg',
  '百色市': '/image/baise.jpg',
  '贺州': '/image/hezhou.jpg',
  '贺州市': '/image/hezhou.jpg',
  '河池': '/image/hechi.jpg',
  '河池市': '/image/hechi.jpg',
  '来宾': '/image/laibin.jpg',
  '来宾市': '/image/laibin.jpg',
  '崇左': '/image/chongzuo.jpg',
  '崇左市': '/image/chongzuo.jpg',
  '南宁': '/image/nanning.jpg',
  '南宁市': '/image/nanning.jpg'
}

// 城市描述映射
const cityDescriptionMap = {
  '南宁市': '广西壮族自治区首府，中国绿城，拥有青秀山、大明山等著名景点，是政治、经济、文化中心。',
  '柳州市': '广西工业重镇，以螺蛳粉闻名天下，拥有鱼峰山、柳侯公园等景点，山水与工业完美融合。',
  '桂林市': '桂林山水甲天下，漓江、象鼻山、阳朔西街享誉世界，是中国最具代表性的旅游城市之一。',
  '梧州市': '千年古城，岭南文化发源地，骑楼城保存完整，六堡茶飘香四海。',
  '北海市': '北部湾畔的明珠，银滩绵延十里，洲岛火山地质奇观，海鲜美食天堂。',
  '防城港市': '中国唯一与东盟海陆河相连的城市，金滩、白浪滩、十万大山，边关风情浓郁。',
  '钦州市': '中华白海豚之乡，三娘湾看海豚，刘冯故居缅怀历史，坭兴陶非遗文化。',
  '贵港市': '荷城美誉，西山风景名胜区，大藤峡峡谷奇观，太平天国金田起义地。',
  '玉林市': '岭南都会，云天文化城，大容山国家森林公园，玉林牛巴等传统美食文化。',
  '百色市': '红色革命圣地，百色起义纪念馆，通灵大峡谷，乐业天坑群世界奇观。',
  '贺州市': '世界长寿市，黄姚古镇千年古韵，姑婆山国家森林公园，客家文化浓厚。',
  '河池市': '世界长寿之乡，巴马长寿村，七百弄国家地质公园，刘三姐故乡。',
  '来宾市': '桂中腹地，金秀大瑶山，圣堂山云海，壮族文化发源地之一。',
  '崇左市': '中国糖都，德天跨国瀑布，花山岩画世界遗产，中越边境风情。'
}

const getDefaultDescription = (cityName) => {
  return cityDescriptionMap[cityName] || '探索这座城市的独特魅力'
}

const getCityImage = (city) => {
  if (!city || !city.name) {
    return 'https://picsum.photos/seed/guangxi/800/600'
  }
  
  // 定义城市图片映射
  const imageMap = {
    '南宁': '/image/nanning.jpg',
    '柳州': '/image/liuzhou.jpg',
    '桂林': '/image/guilin.jpg',
    '梧州': '/image/wuzhou.jpg',
    '北海': '/image/beihai.jpg',
    '防城港': '/image/fangchenggang.jpg',
    '钦州': '/image/qinzhou.jpg',
    '贵港': '/image/guigang.jpg',
    '玉林': '/image/yulin.jpg',
    '百色': '/image/baise.jpg',
    '贺州': '/image/hezhou.jpg',
    '河池': '/image/hechi.jpg',
    '来宾': '/image/laibin.jpg',
    '崇左': '/image/chongzuo.jpg'
  }
  
  // 获取城市名称（去除"市"字）
  const cityName = city.name.replace('市', '')
  
  // 返回本地图片路径，或者使用默认占位图
  return imageMap[cityName] || city.image || 'https://picsum.photos/seed/guangxi/800/600'
}

const handleImageLoad = (imageUrl) => {
  loadedImages.value.add(imageUrl)
  isImageLoading.value = false
}

const handleImageError = () => {
  isImageLoading.value = false
}

const handleCityHover = (city) => {
  selectedCity.value = city
}

const handleCityClick = (city) => {
  router.push(`/city/${city.id}`)
}

// 预加载所有城市图片
const preloadImages = () => {
  const imagePaths = [
    '/image/nanning.jpg',
    '/image/liuzhou.jpg',
    '/image/guilin.jpg',
    '/image/wuzhou.jpg',
    '/image/beihai.jpg',
    '/image/fangchenggang.jpg',
    '/image/qinzhou.jpg',
    '/image/guigang.jpg',
    '/image/yulin.jpg',
    '/image/baise.jpg',
    '/image/hezhou.jpg',
    '/image/hechi.jpg',
    '/image/laibin.jpg',
    '/image/chongzuo.jpg'
  ]
  
  imagePaths.forEach(path => {
    const img = new Image()
    img.src = path
  })
}

const loadCities = async () => {
  try {
    const res = await axios.get('/api/cities')
    cities.value = res.data || []
    if (cities.value.length > 0) {
      selectedCity.value = cities.value[0]
    }
  } catch (e) {
    console.error('加载城市数据失败', e)
    cities.value = [
      { id: 1, name: '桂林市', description: cityDescriptionMap['桂林市'] },
      { id: 2, name: '南宁市', description: cityDescriptionMap['南宁市'] },
      { id: 3, name: '柳州市', description: cityDescriptionMap['柳州市'] },
      { id: 4, name: '北海市', description: cityDescriptionMap['北海市'] },
      { id: 5, name: '梧州市', description: cityDescriptionMap['梧州市'] },
      { id: 6, name: '玉林市', description: cityDescriptionMap['玉林市'] },
      { id: 7, name: '百色市', description: cityDescriptionMap['百色市'] },
      { id: 8, name: '河池市', description: cityDescriptionMap['河池市'] },
      { id: 9, name: '钦州市', description: cityDescriptionMap['钦州市'] },
      { id: 10, name: '防城港市', description: cityDescriptionMap['防城港市'] },
      { id: 11, name: '贵港市', description: cityDescriptionMap['贵港市'] },
      { id: 12, name: '崇左市', description: cityDescriptionMap['崇左市'] },
      { id: 13, name: '来宾市', description: cityDescriptionMap['来宾市'] },
      { id: 14, name: '贺州市', description: cityDescriptionMap['贺州市'] }
    ]
    selectedCity.value = cities.value[0]
  }
}

onMounted(() => {
  // 同时加载城市数据和预加载图片
  preloadImages()
  loadCities()
})
</script>

<style scoped>
/* ========== Container ========== */
.city-recommendation-new {
  position: relative;
  padding: 100px 0;
  overflow: hidden;
}

.city-container {
  width: min(1300px, calc(100% - 48px));
  margin: 0 auto;
}

/* -- 区域标题 -- */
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

.city-title-gradient {
  background: linear-gradient(135deg, #92400e 0%, #d97706 40%, #f59e0b 100%);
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

/* -- 左右内容布局 -- */
.city-content-new {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 32px;
  align-items: start;
}

/* -- 左侧展示 -- */
.city-showcase-new {
  position: sticky;
  top: 100px;
}

.showcase-wrapper {
  border-radius: 20px;
  overflow: hidden;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow:
    0 1px 3px rgba(0,0,0,0.05),
    0 12px 36px rgba(0,0,0,0.08);
}

.showcase-image {
  position: relative;
  width: 100%;
  height: 460px;
  overflow: hidden;
}

.showcase-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94), opacity 0.3s ease;
}

.showcase-image img.loading { opacity: 0.3; }

.showcase-wrapper:hover .showcase-image img {
  transform: scale(1.06);
}

.image-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.loading-spinner {
  width: 44px;
  height: 44px;
  border: 3px solid rgba(255,255,255,0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

.image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg,
    transparent 40%,
    rgba(15,23,42,0.35) 70%,
    rgba(15,23,42,0.8) 100%);
}

.city-name-badge {
  position: absolute;
  bottom: 28px;
  left: 28px;
  color: #fff;
}

.city-name-badge h3 {
  font-size: 34px;
  font-weight: 700;
  margin: 0;
  text-shadow: 0 2px 12px rgba(0,0,0,0.4);
}

/* -- 右侧选择 -- */
.city-selection-new {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.city-grid-new {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  padding: 18px;
  background: #fafbfc;
  border-radius: 20px;
  border: 1.5px solid rgba(0,0,0,0.08);
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.city-btn {
  padding: 16px 12px;
  background: #fff;
  border: 1.5px solid rgba(0,0,0,0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4b5563;
  box-shadow: 0 1px 2px rgba(0,0,0,0.03);
}

.city-btn:hover {
  transform: translateY(-2px);
  border-color: rgba(245,158,11,0.4);
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  box-shadow: 0 6px 20px rgba(245,158,11,0.15);
  color: #92400e;
}

.city-btn.active {
  background: linear-gradient(135deg, #f59e0b 0%, #ea580c 100%);
  border-color: #ea580c;
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 6px 22px rgba(234,88,12,0.3);
}

.city-name {
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

/* -- 城市描述卡片 -- */
.city-description-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.card-header { margin-bottom: 12px; }

.card-header h4 {
  font-size: 19px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.card-text {
  font-size: 14px;
  line-height: 1.7;
  color: #4b5563;
  margin: 0;
}

/* -- Transitions -- */
.fade-enter-active,
.fade-leave-active { transition: opacity 0.35s ease; }
.fade-enter-from,
.fade-leave-to { opacity: 0; }

.slide-up-enter-active,
.slide-up-leave-active { transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1); }
.slide-up-enter-from,
.slide-up-leave-to { opacity: 0; transform: translateY(16px); }

/* -- Responsive -- */
@media (max-width: 1024px) {
  .city-content-new {
    grid-template-columns: 1fr;
    gap: 28px;
  }
  .city-showcase-new {
    position: relative;
    top: 0;
  }
  .showcase-image { height: 380px; }
  .city-grid-new { grid-template-columns: repeat(3, 1fr); }
  .section-main-title-block { font-size: 40px; }
}

@media (max-width: 768px) {
  .city-recommendation-new { padding: 60px 0; }
  .section-main-title-block { font-size: 34px; }
  .showcase-image { height: 280px; }
  .city-name-badge h3 { font-size: 28px; }
  .city-grid-new { grid-template-columns: repeat(2, 1fr); }
}
</style>
