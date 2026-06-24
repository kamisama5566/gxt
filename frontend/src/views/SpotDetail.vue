<template>
  <div class="spot-detail">
    <!-- ========== 初始加载骨架屏 ========== -->
    <template v-if="pageLoading">
      <div class="hero-banner hero-skeleton">
        <div class="hero-overlay">
          <div class="hero-content">
            <el-skeleton animated style="width:180px;--el-skeleton-color:rgba(255,255,255,0.15);--el-skeleton-to-color:rgba(255,255,255,0.25)" />
            <el-skeleton animated style="width:60%;height:48px;margin:20px 0;--el-skeleton-color:rgba(255,255,255,0.15);--el-skeleton-to-color:rgba(255,255,255,0.25)" />
            <el-skeleton animated style="width:40%;--el-skeleton-color:rgba(255,255,255,0.15);--el-skeleton-to-color:rgba(255,255,255,0.25)" />
            <div style="display:flex;gap:16px;margin-top:30px">
              <el-skeleton animated style="width:140px;height:48px;border-radius:28px;--el-skeleton-color:rgba(255,255,255,0.15);--el-skeleton-to-color:rgba(255,255,255,0.25)" />
              <el-skeleton animated style="width:100px;height:48px;border-radius:28px;--el-skeleton-color:rgba(255,255,255,0.15);--el-skeleton-to-color:rgba(255,255,255,0.25)" />
            </div>
          </div>
        </div>
      </div>
      <div class="main-content">
        <div class="content-left">
          <div class="glass-card skeleton-card"><div class="card-pad"><el-skeleton animated :rows="3" /></div></div>
          <div class="glass-card skeleton-card"><div class="card-pad"><el-skeleton animated :rows="4" /></div></div>
          <div class="glass-card skeleton-card"><div class="card-pad"><el-skeleton animated :rows="6" /></div></div>
        </div>
        <div class="content-right">
          <div class="glass-card skeleton-card"><div class="card-pad" style="text-align:center"><el-skeleton animated :rows="3" /></div></div>
          <div class="glass-card skeleton-card"><div class="card-pad"><el-skeleton animated :rows="2" /></div></div>
        </div>
      </div>
    </template>

    <!-- ========== 真实内容 ========== -->
    <template v-else>
    <!-- Hero Banner -->
    <div class="hero-banner">
      <div class="hero-carousel">
        <el-carousel :interval="5000" height="600px" arrow="always" indicator-position="outside">
          <el-carousel-item v-for="(img, index) in images" :key="index">
            <div class="carousel-image" :style="{ backgroundImage: `url(${img})` }"></div>
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- Hero Overlay Content -->
      <div class="hero-overlay">
        <div class="hero-content">
          <div class="breadcrumb">
            <router-link to="/">首页</router-link>
            <span>/</span>
            <router-link to="/cities">城市</router-link>
            <span>/</span>
            <span>{{ cityName }}</span>
          </div>

          <h1 class="spot-title">{{ spot.name }}</h1>

          <div class="spot-tags">
            <span v-for="(tag, index) in tags" :key="index" class="tag">{{ tag }}</span>
          </div>

          <div class="spot-meta">
            <div class="rating">
              <el-rate v-model="spotRating" disabled show-score text-color="#FFD700" score-template="{value}" />
              <span class="rating-count">({{ ratingCount }}条评价)</span>
            </div>

            <div class="price-info" v-if="spot.ticketPrice">
              <span class="price-label">门票</span>
              <span class="price-value">¥{{ spot.ticketPrice }}</span>
            </div>

            <div class="location">
              <el-icon><Location /></el-icon>
              <span>{{ spot.address || (cityName + ' · 广西') }}</span>
            </div>
          </div>

          <div class="action-buttons">
            <el-button type="primary" size="large" :icon="isFavorited ? StarFilled : Star" @click="toggleFavorite">
              {{ isFavorited ? '已收藏' : '收藏景点' }}
            </el-button>
            <el-button size="large" @click="handleShare">
              <el-icon><Share /></el-icon>
              分享
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="main-content">
      <div class="content-left">
        <!-- Weather Card -->
        <div class="weather-card" v-if="weather">
          <div class="card-header">
            <el-icon><Sunny /></el-icon>
            <span>实时天气</span>
          </div>
          <div class="weather-body">
            <div class="weather-main">
              <div class="weather-icon">
                <img :src="getWeatherIcon(weather.weather)" alt="weather" />
              </div>
              <div class="weather-temp">
                <span class="temp">{{ weather.temperature }}°</span>
                <span class="weather-text">{{ weather.weather }}</span>
              </div>
            </div>
            <div class="weather-details">
              <div class="detail-item">
                <span class="label">湿度</span>
                <span class="value">{{ weather.humidity }}%</span>
              </div>
              <div class="detail-item">
                <span class="label">风速</span>
                <span class="value">{{ weather.windScale }}级</span>
              </div>
              <div class="detail-item">
                <span class="label">风向</span>
                <span class="value">{{ weather.windDir }}</span>
              </div>
              <div class="detail-item">
                <span class="label">体感</span>
                <span class="value">{{ weather.feelsLike }}°</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Description Card -->
        <div class="description-card">
          <div class="card-header">
            <el-icon><Document /></el-icon>
            <span>景点介绍</span>
          </div>
          <div class="description-content">
            <p>{{ spot.description }}</p>
          </div>
        </div>

        <!-- AI Strategy Card -->
        <div class="strategy-card">
          <div class="card-header">
            <el-icon><MagicStick /></el-icon>
            <span>AI 智能攻略</span>
            <el-button size="small" @click="generateStrategy" :loading="strategyLoading">
              <el-icon><Refresh /></el-icon>
              重新生成
            </el-button>
          </div>

          <!-- AI 加载中骨架屏 -->
          <div class="strategy-content" v-if="strategyLoading && !strategyData.tourGuide && !strategyData.nearbyFood.length && !strategyData.nearbyFoodText">
            <div v-for="i in 3" :key="i" class="strategy-section">
              <el-skeleton animated :rows="1" style="width:30%;margin-bottom:12px" />
              <el-skeleton animated :rows="2" />
            </div>
          </div>

          <!-- AI 内容 -->
          <div class="strategy-content" v-else>
            <!-- Nearby Food -->
            <div class="strategy-section">
              <div class="section-title">
                <el-icon><Food /></el-icon>
                <span>附近美食</span>
              </div>
              <template v-if="strategyLoading && !strategyData.nearbyFood.length && !strategyData.nearbyFoodText">
                <el-skeleton animated :rows="2" />
              </template>
              <template v-else>
                <!-- Amap 结构化数据 → 卡片 -->
                <div class="food-list" v-if="strategyData.nearbyFood.length > 0">
                  <div v-for="(food, index) in strategyData.nearbyFood" :key="index" class="food-item">
                    <div class="food-rank"><span>{{ index + 1 }}</span></div>
                    <div class="food-body">
                      <div class="food-name">{{ food.name }}</div>
                      <div class="food-address">{{ food.address }}</div>
                    </div>
                    <div class="food-badge">{{ food.description }}</div>
                  </div>
                </div>
                <!-- AI 文本解析 → 卡片 -->
                <div class="food-list" v-else-if="parsedFoodItems">
                  <div v-for="(item, index) in parsedFoodItems" :key="index" class="food-item">
                    <div class="food-rank"><span>{{ index + 1 }}</span></div>
                    <div class="food-body">
                      <div class="food-name">{{ item.name }}</div>
                      <div class="food-address">{{ item.description }}</div>
                    </div>
                  </div>
                </div>
                <div class="ai-recommend-text" v-else-if="strategyData.nearbyFoodText" v-html="renderedFoodText"></div>
                <div class="empty-hint" v-else>暂无美食数据</div>
              </template>
            </div>

            <!-- Nearby Hotel -->
            <div class="strategy-section">
              <div class="section-title">
                <el-icon><OfficeBuilding /></el-icon>
                <span>附近住宿</span>
              </div>
              <template v-if="strategyLoading && !strategyData.nearbyHotel.length && !strategyData.nearbyHotelText">
                <el-skeleton animated :rows="2" />
              </template>
              <template v-else>
                <!-- Amap 结构化数据 → 卡片 -->
                <div class="hotel-list" v-if="strategyData.nearbyHotel.length > 0">
                  <div v-for="(hotel, index) in strategyData.nearbyHotel" :key="index" class="hotel-item">
                    <div class="hotel-rank"><span>{{ index + 1 }}</span></div>
                    <div class="hotel-body">
                      <div class="hotel-name">{{ hotel.name }}</div>
                      <div class="hotel-address">{{ hotel.address }}</div>
                    </div>
                    <div class="hotel-badge">{{ hotel.description }}</div>
                  </div>
                </div>
                <!-- AI 文本解析 → 卡片 -->
                <div class="hotel-list" v-else-if="parsedHotelItems">
                  <div v-for="(item, index) in parsedHotelItems" :key="index" class="hotel-item">
                    <div class="hotel-rank"><span>{{ index + 1 }}</span></div>
                    <div class="hotel-body">
                      <div class="hotel-name">{{ item.name }}</div>
                      <div class="hotel-address">{{ item.description }}</div>
                    </div>
                  </div>
                </div>
                <div class="ai-recommend-text" v-else-if="strategyData.nearbyHotelText" v-html="renderedHotelText"></div>
                <div class="empty-hint" v-else>暂无住宿数据</div>
              </template>
            </div>

            <!-- Tour Guide -->
            <div class="strategy-section" v-if="strategyData.tourGuide || strategyLoading">
              <div class="section-title">
                <el-icon><Guide /></el-icon>
                <span>游玩攻略</span>
              </div>
              <el-skeleton v-if="strategyLoading && !strategyData.tourGuide" animated :rows="5" />
              <div class="guide-content" v-else v-html="renderedTourGuide"></div>
            </div>

            <!-- Best Time -->
            <div class="strategy-section" v-if="strategyData.bestTime">
              <div class="section-title">
                <el-icon><Clock /></el-icon>
                <span>最佳时间</span>
              </div>
              <p>{{ strategyData.bestTime }}</p>
            </div>

          </div>
        </div>
      </div>

      <!-- Sidebar -->
      <div class="content-right">
        <!-- Rating Card -->
        <div class="rating-card">
          <div class="card-header">
            <span>口碑评分</span>
          </div>
          <div class="rating-body">
            <div class="rating-score">4.2</div>
            <div class="rating-stars">
              <el-rate v-model="spotRating" disabled />
            </div>
            <div class="rating-count">{{ ratingCount }} 位真实评价</div>
            <div class="rating-action">
              <el-button size="small">点击星星打分</el-button>
            </div>
          </div>
        </div>

        <!-- Image Gallery -->
        <div class="gallery-card">
          <div class="card-header">
            <span>风光掠影</span>
          </div>
          <div class="gallery-grid">
            <div v-for="(img, index) in images.slice(0, 4)" :key="index" class="gallery-item">
              <img :src="img" :alt="spot.name" />
            </div>
            <div v-if="images.length > 4" class="gallery-more">
              <span>+{{ images.length - 4 }}</span>
              <span>查看全部</span>
            </div>
          </div>
        </div>

        <!-- Facilities Card -->
        <div class="facilities-card" v-if="strategyData.facilities">
          <div class="card-header">
            <span>设施与位置</span>
          </div>
          <div class="facilities-list">
            <div v-for="(facility, index) in strategyData.facilities.slice(0, 4)" :key="index" class="facility-badge">
              <el-icon><Check /></el-icon>
              <span>{{ facility.name }}</span>
              <span class="status">{{ facility.status }}</span>
            </div>
          </div>
          <div class="map-container">
            <div id="amap-container" style="width: 100%; height: 100%;"></div>
          </div>
        </div>
      </div>
    </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { Location, Star, StarFilled, Share, Sunny, Document, MagicStick, Refresh, Food, OfficeBuilding, Guide, Clock, Setting, Check } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'

const route = useRoute()
const router = useRouter()
const spot = ref({})
const pageLoading = ref(true)
const cityName = ref('')
const isFavorited = ref(false)
const weather = ref(null)
const strategyLoading = ref(false)
const strategyData = ref({
  nearbyFood: [],
  nearbyHotel: [],
  nearbyFoodText: '',
  nearbyHotelText: '',
  tourGuide: '',
  bestTime: '',
  facilities: [
    { name: '停车场', status: '有' },
    { name: '卫生间', status: '有' },
    { name: '导览图', status: '有' },
    { name: '休息区', status: '有' }
  ]
})

const spotRating = ref(4.2)
const ratingCount = ref(128)

const images = computed(() => {
  if (spot.value.images) {
    return typeof spot.value.images === 'string'
        ? JSON.parse(spot.value.images)
        : spot.value.images
  }
  return []
})

const tags = computed(() => {
  if (spot.value.tags) {
    return typeof spot.value.tags === 'string'
        ? JSON.parse(spot.value.tags)
        : spot.value.tags
  }
  return []
})

const renderedTourGuide = computed(() => renderMarkdown(strategyData.value.tourGuide))
const renderedFoodText = computed(() => renderMarkdown(strategyData.value.nearbyFoodText))
const renderedHotelText = computed(() => renderMarkdown(strategyData.value.nearbyHotelText))

// 把 AI 返回的 markdown 文本拆成独立卡片条目
const parseAiRecommendItems = (text) => {
  if (!text) return null
  const items = []
  // 全局匹配 **名称**：描述 或 **名称**: 描述，支持编号前缀
  // 每条以 ** 开头，到下一个 ** 或文本结束为止
  const regex = /\*\*(.+?)\*\*\s*[：:]\s*([\s\S]*?)(?=\n*(?:\d+\.\s*)?\*\*|$)/g
  let match
  while ((match = regex.exec(text)) !== null) {
    const desc = match[2].trim().replace(/\n+/g, ' ').slice(0, 60)
    items.push({ name: match[1].trim(), description: desc })
  }
  return items.length ? items : null
}

const parsedFoodItems = computed(() => {
  if (strategyData.value.nearbyFood.length > 0) return null // 已有结构化数据
  return parseAiRecommendItems(strategyData.value.nearbyFoodText)
})

const parsedHotelItems = computed(() => {
  if (strategyData.value.nearbyHotel.length > 0) return null
  return parseAiRecommendItems(strategyData.value.nearbyHotelText)
})

const getUserId = () => {
  const userInfo = localStorage.getItem('userInfo')
  if (userInfo) {
    const userData = JSON.parse(userInfo)
    return userData.userId || userData.id
  }
  return null
}

const getWeatherIcon = (weatherText) => {
  const iconMap = {
    '晴': 'https://qweather-icons.oss-cn-beijing.aliyuncs.com/100.svg',
    '多云': 'https://qweather-icons.oss-cn-beijing.aliyuncs.com/101.svg',
    '阴': 'https://qweather-icons.oss-cn-beijing.aliyuncs.com/102.svg',
    '雨': 'https://qweather-icons.oss-cn-beijing.aliyuncs.com/305.svg',
    '雪': 'https://qweather-icons.oss-cn-beijing.aliyuncs.com/400.svg'
  }
  return iconMap[weatherText] || 'https://qweather-icons.oss-cn-beijing.aliyuncs.com/100.svg'
}

const checkFavoriteStatus = async () => {
  const userId = getUserId()
  if (!userId || !spot.value.id) return

  try {
    const res = await axios.get('/api/favorites/check', {
      params: { userId, spotId: spot.value.id }
    })
    isFavorited.value = res.data.favorited
  } catch (e) {
    console.error('检查收藏状态失败', e)
  }
}

const toggleFavorite = async () => {
  const userId = getUserId()

  if (!userId) {
    ElMessage.warning('请先登录后再收藏')
    router.push('/login')
    return
  }

  if (!spot.value.id) {
    ElMessage.error('景点信息加载失败')
    return
  }

  try {
    if (isFavorited.value) {
      await axios.delete('/api/favorites', {
        params: { userId, spotId: spot.value.id }
      })
      ElMessage.success('取消收藏成功')
    } else {
      await axios.post('/api/favorites', {
        userId,
        spotId: spot.value.id
      })
      ElMessage.success('收藏成功')
    }
    isFavorited.value = !isFavorited.value
  } catch (e) {
    console.error('收藏操作失败', e)
    ElMessage.error('操作失败，请重试')
  }
}

const handleShare = () => {
  ElMessage.success('分享功能开发中')
}

const fetchWeather = async () => {
  try {
    const res = await axios.get('/api/weather/current', {
      params: { city: cityName.value || '桂林' }
    })
    weather.value = res.data
  } catch (e) {
    console.error('获取天气失败', e)
  }
}

const generateStrategy = async () => {
  if (!spot.value.name || !cityName.value) return

  strategyLoading.value = true
  try {
    // 第一阶段：所有不依赖 geocode 的请求全部并行发出
    const [location, aiStrategyRes, aiFoodRes, aiHotelRes] = await Promise.all([
      getSpotLocation(),
      axios.post('/api/ai/strategy/spot', null, {
        params: {
          spotName: spot.value.name,
          cityName: cityName.value,
          description: spot.value.description || ''
        }
      }).catch(e => {
        console.error('AI攻略请求失败', e)
        return { data: { strategy: '' } }
      }),
      axios.post('/api/ai/recommendation/food', null, {
        params: { cityName: cityName.value }
      }).catch(e => {
        console.error('AI美食推荐失败', e)
        return { data: null }
      }),
      axios.post('/api/ai/recommendation/hotel', null, {
        params: { cityName: cityName.value }
      }).catch(e => {
        console.error('AI住宿推荐失败', e)
        return { data: null }
      })
    ])

    // 第二阶段：拿到 location 后请求高德附近数据
    const [foodRes, hotelRes] = await Promise.all([
      axios.get('/api/map/nearby/food', {
        params: { location, radius: 3000 }
      }).catch(e => {
        console.error('高德美食搜索失败', e)
        return { data: [] }
      }),
      axios.get('/api/map/nearby/hotel', {
        params: { location, radius: 3000 }
      }).catch(e => {
        console.error('高德酒店搜索失败', e)
        return { data: [] }
      })
    ])

    // 附近美食：高德 POI 优先 → AI 文本推荐 → 本地兜底
    let nearbyFood = []
    let nearbyFoodText = ''
    if (foodRes.data && foodRes.data.length > 0) {
      nearbyFood = foodRes.data.slice(0, 4).map(item => ({
        name: item.name,
        address: item.address,
        description: `${item.distance}米`,
        location: item.location
      }))
    } else if (aiFoodRes.data?.success && aiFoodRes.data?.recommendation) {
      nearbyFoodText = aiFoodRes.data.recommendation
    } else {
      nearbyFood = getMockFoodData()
    }

    // 附近住宿：高德 POI 优先 → AI 文本推荐 → 本地兜底
    let nearbyHotel = []
    let nearbyHotelText = ''
    if (hotelRes.data && hotelRes.data.length > 0) {
      nearbyHotel = hotelRes.data.slice(0, 4).map(item => ({
        name: item.name,
        address: item.address,
        description: `${item.distance}米`,
        location: item.location
      }))
    } else if (aiHotelRes.data?.success && aiHotelRes.data?.recommendation) {
      nearbyHotelText = aiHotelRes.data.recommendation
    } else {
      nearbyHotel = getMockHotelData()
    }

    strategyData.value = {
      nearbyFood,
      nearbyHotel,
      nearbyFoodText,
      nearbyHotelText,
      tourGuide: aiStrategyRes.data?.strategy || 'AI攻略生成中，请稍后重试',
      bestTime: '建议游玩时间：2-3小时',
      facilities: [
        { name: '停车场', status: '有' },
        { name: '卫生间', status: '有' },
        { name: '导览图', status: '有' },
        { name: '休息区', status: '有' }
      ]
    }
  } catch (e) {
    console.error('生成攻略失败', e)
    strategyData.value = {
      nearbyFood: getMockFoodData(),
      nearbyHotel: getMockHotelData(),
      nearbyFoodText: '',
      nearbyHotelText: '',
      tourGuide: 'AI攻略生成中，请稍后重试',
      bestTime: '建议游玩时间：2-3小时',
      facilities: [
        { name: '停车场', status: '有' },
        { name: '卫生间', status: '有' },
        { name: '导览图', status: '有' },
        { name: '休息区', status: '有' }
      ]
    }
  } finally {
    strategyLoading.value = false
  }
}

// 前端模拟数据（按城市）
const getMockFoodData = () => {
  const map = {
    '桂林': [
      { name: '桂林米粉', address: '正阳路步行街', description: '市区随处可见', location: '' },
      { name: '阳朔啤酒鱼', address: '阳朔西街', description: '阳朔特色美食', location: '' },
      { name: '荔浦芋扣肉', address: '桂林市区餐厅', description: '桂林名菜', location: '' },
      { name: '田螺酿', address: '桂林特色餐馆', description: '地方风味小吃', location: '' }
    ],
    '南宁': [
      { name: '老友粉', address: '中山路美食街', description: '南宁最具代表性的粉', location: '' },
      { name: '柠檬鸭', address: '中山路/农院路', description: '酸甜开胃特色菜', location: '' },
      { name: '酸野', address: '南宁各夜市', description: '广西特色腌渍小吃', location: '' },
      { name: '五色糯米饭', address: '南宁传统小吃店', description: '壮族传统美食', location: '' }
    ],
    '柳州': [
      { name: '螺蛳粉', address: '五星步行街', description: '柳州名片级美食', location: '' },
      { name: '柳州酸', address: '青云路夜市', description: '柳州特色腌渍', location: '' },
      { name: '炒田螺', address: '柳州各大排档', description: '地道夜市美食', location: '' },
      { name: '滤粉', address: '柳州传统粉店', description: '柳州特色米粉', location: '' }
    ],
    '北海': [
      { name: '沙虫', address: '侨港风情街', description: '北海特色海鲜', location: '' },
      { name: '虾饼', address: '银滩周边', description: '北海传统小吃', location: '' },
      { name: '猪脚粉', address: '北海中山路', description: '北海招牌美食', location: '' },
      { name: '花蟹粥', address: '外沙海鲜岛', description: '鲜美海鲜粥', location: '' }
    ]
  }
  return map[cityName.value] || [
    { name: '当地特色小吃', address: '周边美食街', description: '500米', location: '' },
    { name: '当地知名餐厅', address: '市中心区域', description: '800米', location: '' },
    { name: '特色美食店', address: '附近商圈', description: '1200米', location: '' },
    { name: '传统风味馆', address: '景区周边', description: '1500米', location: '' }
  ]
}

const getMockHotelData = () => {
  const map = {
    '桂林': [
      { name: '漓江大瀑布酒店', address: '桂林市中心', description: '临近漓江，景观优美', location: '' },
      { name: '阳朔悦榕庄', address: '阳朔十里画廊', description: '高端度假体验', location: '' },
      { name: '桂林香格里拉', address: '桂林市七星区', description: '五星级商务酒店', location: '' },
      { name: '西街精品民宿', address: '阳朔西街附近', description: '感受地道阳朔风情', location: '' }
    ],
    '南宁': [
      { name: '南宁鑫伟万豪', address: '青秀区民族大道', description: '南宁地标酒店', location: '' },
      { name: '南宁万达文华', address: '青秀万达商圈', description: '高端商务酒店', location: '' },
      { name: '中山路快捷酒店', address: '中山路附近', description: '交通便利经济实惠', location: '' },
      { name: '青秀山民宿', address: '青秀山风景区', description: '依山傍水环境优美', location: '' }
    ],
    '柳州': [
      { name: '柳州万达嘉华', address: '城中万达商圈', description: '柳州高端酒店', location: '' },
      { name: '柳州宾馆', address: '柳北区市中心', description: '老牌星级酒店', location: '' },
      { name: '窑埠古镇民宿', address: '窑埠古镇内', description: '风情古镇体验', location: '' },
      { name: '柳州城市便捷', address: '柳南区火车站', description: '交通便利', location: '' }
    ],
    '北海': [
      { name: '北海银滩皇冠', address: '银滩景区旁', description: '一线海景酒店', location: '' },
      { name: '北海香格里拉', address: '茶亭路', description: '面朝大海五星体验', location: '' },
      { name: '涠洲岛民宿', address: '涠洲岛滴水村', description: '海岛度假民宿', location: '' },
      { name: '北海海景公寓', address: '金海岸大道', description: '性价比海景住宿', location: '' }
    ]
  }
  return map[cityName.value] || [
    { name: '当地快捷酒店', address: '市中心商业区', description: '600米', location: '' },
    { name: '商务连锁酒店', address: '交通便利地段', description: '1000米', location: '' },
    { name: '精品民宿', address: '景区附近', description: '1300米', location: '' },
    { name: '经济型酒店', address: '周边安静区域', description: '1800米', location: '' }
  ]
}

const getSpotLocation = async () => {
  try {
    const res = await axios.get('/api/map/geocode', {
      params: {
        address: spot.value.name || spot.value.address,
        city: cityName.value
      }
    })
    if (res.data && res.data.longitude) {
      return `${res.data.longitude},${res.data.latitude}`
    }
    return getDefaultLocation()
  } catch (e) {
    console.error('获取坐标失败', e)
    return getDefaultLocation()
  }
}

function renderMarkdown(text) {
  if (!text) return ''
  return marked.parse(text, { breaks: true, gfm: true })
}

const getDefaultLocation = () => {
  const locationMap = {
    '桂林': '110.290389,25.274214',
    '阳朔': '110.493442,24.775311',
    '南宁': '108.366543,22.817002',
    '柳州': '109.415532,24.314597',
    '北海': '109.119254,21.473343'
  }
  return locationMap[cityName.value] || '110.290389,25.274214'
}

const initMap = async (location) => {
  await nextTick()

  try {
    const [lng, lat] = location.split(',').map(Number)

    if (window.AMap) {
      renderMap(lng, lat)
      return
    }

    // SDK 尚未加载完成（极端情况），轮询等待，最多等 3 秒
    let retries = 0
    const maxRetries = 30
    await new Promise((resolve) => {
      const check = () => {
        if (window.AMap) { resolve(); return }
        if (++retries >= maxRetries) { resolve(); return }
        setTimeout(check, 100)
      }
      check()
    })
    if (window.AMap) renderMap(lng, lat)
  } catch (e) {
    console.error('地图初始化失败', e)
  }
}

const renderMap = (lng, lat) => {
  try {
    const container = document.getElementById('amap-container')
    if (!container) return

    container.style.height = '300px'
    container.style.width = '100%'
    container.style.display = 'block'

    // SDK 已预加载，直接创建地图实例
    const map = new AMap.Map('amap-container', {
      zoom: 15,
      center: [lng, lat],
      resizeEnable: true,
      scrollWheel: true
    })

    const marker = new AMap.Marker({
      position: [lng, lat],
      title: spot.value.name || '景点'
    })
    map.add(marker)
    map.setFitView()

    // 下一帧刷新地图尺寸
    requestAnimationFrame(() => map.resize())
  } catch (e) {
    console.error('地图渲染失败', e)
  }
}

const generateMockStrategy = async () => {
  try {
    const res = await axios.get('/api/strategy/generate', {
      params: {
        spotName: spot.value.name,
        cityName: cityName.value
      }
    })
    strategyData.value = res.data
  } catch (e) {
    console.error('获取模拟数据失败', e)
  }
}

const fetchData = async () => {
  try {
    pageLoading.value = true
    const spotId = route.params.id

    // 第一步：快速加载景点基础数据（~1秒）
    const res = await axios.get('/api/spots')
    spot.value = res.data.find(s => s.id == spotId) || {}

    if (spot.value.cityId) {
      const cityRes = await axios.get('/api/cities')
      const city = cityRes.data.find(c => c.id == spot.value.cityId)
      cityName.value = city ? city.name : ''
    }

    // 基础数据就绪，立即渲染页面
    pageLoading.value = false

    // 第二步：地图 + 收藏 + 天气 + AI 攻略全部并行，不互相等待
    initMap(getDefaultLocation())
    checkFavoriteStatus()
    fetchWeather()
    generateStrategy()
  } catch (e) {
    console.error('获取数据失败', e)
    pageLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
/* ========== Page Background ========== */
.spot-detail {
  background: linear-gradient(180deg, #eef2ff 0%, #f8fafd 25%, #f2f4fa 60%, #edeff6 100%);
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
  isolation: isolate;
}

/* ========== Hero Banner ========== */
.hero-banner {
  position: relative;
  height: 600px;
  overflow: visible;
}

.hero-carousel {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.carousel-image {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
}

/* 图片上额外的装饰渐变 */
.hero-carousel::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(99,102,241,0.15) 0%, transparent 50%, rgba(139,92,246,0.10) 100%);
  pointer-events: none;
  z-index: 1;
}

.hero-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 2;
  background: linear-gradient(to top,
    rgba(0,0,0,0.92) 0%,
    rgba(15,23,42,0.65) 25%,
    rgba(30,27,75,0.35) 50%,
    rgba(0,0,0,0.10) 75%,
    transparent 100%);
  padding: 140px 0 60px;
  color: white;
}

.hero-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  box-sizing: border-box;
}

/* 面包屑 */
.breadcrumb {
  display: inline-flex;
  align-items: center;
  gap: 0;
  margin-bottom: 24px;
  font-size: 13px;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.18);
  border-radius: 20px;
  padding: 6px 16px;
  width: fit-content;
}

.breadcrumb a {
  color: rgba(255,255,255,0.8);
  text-decoration: none;
  transition: all 0.3s;
  font-weight: 500;
}

.breadcrumb a:hover {
  color: #fff;
  opacity: 1;
}

.breadcrumb span {
  margin: 0 6px;
  opacity: 0.45;
  font-weight: 300;
}

/* 标题 */
.spot-title {
  font-size: 56px;
  font-weight: 800;
  margin: 0 0 8px;
  text-shadow: 0 4px 24px rgba(0,0,0,0.5);
  letter-spacing: 2px;
  background: linear-gradient(to right, #fff 0%, rgba(255,255,255,0.85) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 标题下的装饰线 */
.spot-title::after {
  content: '';
  display: block;
  width: 60px;
  height: 3px;
  margin-top: 16px;
  background: linear-gradient(90deg, #818cf8, #c084fc);
  border-radius: 2px;
}

.spot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 24px;
}

.tag {
  background: rgba(255,255,255,0.14);
  border: 1px solid rgba(255,255,255,0.20);
  padding: 7px 18px;
  border-radius: 24px;
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0.5px;
  transition: all 0.3s;
}

.tag:hover {
  background: rgba(255,255,255,0.25);
  border-color: rgba(255,255,255,0.35);
}

.spot-meta {
  display: flex;
  align-items: center;
  gap: 32px;
  margin-bottom: 32px;
  flex-wrap: wrap;
}

.meta-divider {
  width: 1px;
  height: 20px;
  background: rgba(255,255,255,0.25);
}

.rating {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rating-count {
  font-size: 13px;
  opacity: 0.8;
}

.price-info {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price-label {
  font-size: 13px;
  opacity: 0.8;
}

.price-value {
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.location {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  opacity: 0.8;
}

/* ========== Action Buttons — Premium Glass ========== */
.action-buttons {
  display: flex;
  gap: 16px;
}

.action-buttons :deep(.el-button) {
  padding: 15px 32px !important;
  font-size: 15px !important;
  border-radius: 30px !important;
  border: 1px solid rgba(255,255,255,0.45) !important;
  background: rgba(255,255,255,0.18) !important;
  color: #fff !important;
  font-weight: 600 !important;
  letter-spacing: 0.4px !important;
  transition: all 0.35s cubic-bezier(0.25, 0.1, 0.25, 1) !important;
  position: relative;
  overflow: hidden;
}

/* 按钮光泽 */
.action-buttons :deep(.el-button)::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.15), transparent);
  transition: left 0.5s;
}

.action-buttons :deep(.el-button:hover)::after {
  left: 100%;
}

.action-buttons :deep(.el-button:hover) {
  background: rgba(255,255,255,0.28) !important;
  border-color: rgba(255,255,255,0.65) !important;
  transform: translateY(-3px);
  box-shadow: 0 8px 32px rgba(0,0,0,0.2), 0 0 0 1px rgba(255,255,255,0.1) inset;
}

.action-buttons :deep(.el-button--primary) {
  background: rgba(99,102,241,0.4) !important;
  border-color: rgba(255,255,255,0.5) !important;
  box-shadow: 0 4px 16px rgba(99,102,241,0.3) !important;
}

.action-buttons :deep(.el-button--primary:hover) {
  background: rgba(99,102,241,0.6) !important;
  box-shadow: 0 8px 28px rgba(99,102,241,0.45) !important;
}

/* ========== Main Content Layout ========== */
.main-content {
  max-width: 1200px;
  margin: -30px auto 60px;
  padding: 0 20px;
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 28px;
  position: relative;
  z-index: 10;
  transform: translateZ(0);
}

.content-left {
  display: flex;
  flex-direction: column;
  gap: 24px;
  min-width: 0;
}

.content-right {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* ========== Glass Card Base ========== */
.weather-card,
.description-card,
.strategy-card,
.rating-card,
.gallery-card,
.facilities-card {
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 2px 16px rgba(0,0,0,0.035), 0 1px 3px rgba(0,0,0,0.025);
  transition: background 0.35s, box-shadow 0.35s, transform 0.35s;
  animation: cardFadeIn 0.6s ease both;
}

@keyframes cardFadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.weather-card { animation-delay: 0.05s; }
.description-card { animation-delay: 0.10s; }
.strategy-card { animation-delay: 0.15s; }
.rating-card { animation-delay: 0.08s; }
.gallery-card { animation-delay: 0.12s; }
.facilities-card { animation-delay: 0.16s; }

.weather-card:hover,
.description-card:hover,
.strategy-card:hover,
.rating-card:hover,
.gallery-card:hover,
.facilities-card:hover {
  background: rgba(255,255,255,0.65);
  box-shadow: 0 12px 36px rgba(0,0,0,0.07), 0 2px 8px rgba(0,0,0,0.04);
  transform: translateY(-2px);
}

/* ========== Card Header with Accent ========== */
.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 22px 28px;
  border-bottom: 1px solid rgba(0,0,0,0.04);
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  letter-spacing: 0.3px;
  position: relative;
}

/* 标题左侧装饰点 */
.card-header::before {
  content: '';
  width: 4px;
  height: 22px;
  background: linear-gradient(180deg, #6366f1, #8b5cf6);
  border-radius: 2px;
  margin-right: 2px;
}

.card-header .el-icon {
  font-size: 20px;
  color: #6366f1;
}

.card-header .el-button {
  margin-left: auto;
  border-radius: 20px !important;
  border: 1px solid rgba(99,102,241,0.2) !important;
  background: rgba(255,255,255,0.75) !important;
  color: #6366f1 !important;
  font-weight: 600 !important;
  font-size: 13px !important;
  transition: all 0.25s !important;
}

.card-header .el-button:hover {
  background: rgba(99,102,241,0.06) !important;
  border-color: rgba(99,102,241,0.4) !important;
  box-shadow: 0 2px 10px rgba(99,102,241,0.1);
}

/* ========== Weather Card Special ========== */
.weather-body {
  padding: 28px;
}

.weather-main {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 28px;
}

.weather-icon {
  position: relative;
}

.weather-icon img {
  width: 88px;
  height: 88px;
  filter: drop-shadow(0 4px 8px rgba(59,130,246,0.25));
}

.weather-temp {
  display: flex;
  flex-direction: column;
}

.temp {
  font-size: 52px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1;
  letter-spacing: -1px;
}

.weather-text {
  font-size: 15px;
  color: #64748b;
  font-weight: 600;
  margin-top: 2px;
}

.weather-details {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid rgba(0,0,0,0.04);
}

.detail-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px 8px;
  background: rgba(99,102,241,0.04);
  border-radius: 14px;
  transition: all 0.25s;
}

.detail-item:hover {
  background: rgba(99,102,241,0.08);
}

.detail-item .label {
  font-size: 11px;
  color: #94a3b8;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.detail-item .value {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
}

/* ========== Description Card ========== */
.description-content {
  padding: 28px;
}

.description-content p {
  font-size: 15px;
  line-height: 2;
  color: #475569;
}

.description-content p::first-letter {
  font-size: 48px;
  font-weight: 800;
  float: left;
  line-height: 0.8;
  margin: 4px 8px 0 0;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* ========== Strategy Card ========== */
.strategy-content {
  padding: 28px;
}

.strategy-section {
  margin-bottom: 36px;
  position: relative;
  content-visibility: auto;
  contain-intrinsic-size: auto 200px;
}

.strategy-section:last-child {
  margin-bottom: 0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 18px;
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
}

.section-title .el-icon {
  font-size: 18px;
  padding: 8px;
  border-radius: 10px;
  color: #fff;
}

/* 每个section标题用不同颜色的icon背景 */
.section-title:has(.el-icon) .el-icon {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
}

.strategy-section:nth-child(1) .section-title .el-icon { background: linear-gradient(135deg, #f97316, #f59e0b); }
.strategy-section:nth-child(2) .section-title .el-icon { background: linear-gradient(135deg, #6366f1, #8b5cf6); }
.strategy-section:nth-child(3) .section-title .el-icon { background: linear-gradient(135deg, #10b981, #059669); }
.strategy-section:nth-child(4) .section-title .el-icon { background: linear-gradient(135deg, #06b6d4, #0891b2); }
.strategy-section:nth-child(5) .section-title .el-icon { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }

/* ========== Food / Hotel — Glass Cards ========== */
.food-list,
.hotel-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.food-item,
.hotel-item {
  display: flex;
  align-items: center;
  gap: 14px;
  background: rgba(255,255,255,0.45);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 18px;
  padding: 16px 18px;
  transition: background 0.3s, box-shadow 0.3s, transform 0.3s;
  position: relative;
  overflow: hidden;
}

.food-item::before,
.hotel-item::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 18px;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
}

.food-item::before {
  background: linear-gradient(135deg, rgba(249,115,22,0.06), rgba(245,158,11,0.03));
}

.hotel-item::before {
  background: linear-gradient(135deg, rgba(99,102,241,0.06), rgba(139,92,246,0.03));
}

.food-item:hover::before,
.hotel-item:hover::before {
  opacity: 1;
}

.food-item:hover,
.hotel-item:hover {
  background: rgba(255,255,255,0.7);
  box-shadow: 0 8px 28px rgba(0,0,0,0.06), 0 2px 8px rgba(0,0,0,0.03);
  transform: translateY(-2px);
}

/* Rank — gradient circle */
.food-rank,
.hotel-rank {
  flex-shrink: 0;
}

.food-rank span,
.hotel-rank span {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 800;
  color: #fff;
  box-shadow: 0 4px 12px rgba(0,0,0,0.12);
}

.food-rank span {
  background: linear-gradient(135deg, #f97316, #f59e0b);
}

.hotel-rank span {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
}

/* Body */
.food-body,
.hotel-body {
  flex: 1;
  min-width: 0;
}

.food-name,
.hotel-name {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.food-address,
.hotel-address {
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Distance — pill badge */
.food-badge,
.hotel-badge {
  flex-shrink: 0;
  padding: 5px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}

.food-badge {
  background: rgba(249,115,22,0.1);
  color: #ea580c;
}

.hotel-badge {
  background: rgba(99,102,241,0.1);
  color: #4f46e5;
}

/* 攻略内容 */
.guide-content {
  background: rgba(248,250,252,0.85);
  border: 1px solid rgba(0,0,0,0.04);
  border-left: 4px solid #10b981;
  padding: 22px 24px;
  border-radius: 0 16px 16px 0;
  word-break: break-word;
  overflow-wrap: break-word;
  font-size: 14px;
  line-height: 2;
  color: #334155;
}

.guide-content :deep(h1),
.guide-content :deep(h2),
.guide-content :deep(h3) {
  font-size: 17px;
  margin: 16px 0 6px;
  color: #1e3a8a;
  font-weight: 700;
}

.guide-content :deep(h2) { font-size: 16px; }
.guide-content :deep(h3) { font-size: 14px; }
.guide-content :deep(p) { margin: 6px 0; }
.guide-content :deep(ul),
.guide-content :deep(ol) { padding-left: 20px; margin: 8px 0; }
.guide-content :deep(li) { margin: 3px 0; }
.guide-content :deep(strong) { color: #059669; }

/* AI 推荐文字 */
.ai-recommend-text {
  background: rgba(248,250,252,0.85);
  border: 1px solid rgba(0,0,0,0.04);
  border-left: 4px solid #f59e0b;
  padding: 22px 24px;
  border-radius: 0 16px 16px 0;
  font-size: 14px;
  line-height: 2;
  color: #334155;
  word-break: break-word;
  overflow-wrap: break-word;
}

.ai-recommend-text :deep(h2),
.ai-recommend-text :deep(h3) {
  font-size: 15px;
  margin: 10px 0 6px;
  color: #92400e;
  font-weight: 700;
}

.ai-recommend-text :deep(p) { margin: 6px 0; }
.ai-recommend-text :deep(ul),
.ai-recommend-text :deep(ol) { padding-left: 20px; margin: 6px 0; }
.ai-recommend-text :deep(strong) { color: #d97706; }

/* ========== 设施网格 ========== */
.facilities-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.facility-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  background: rgba(16,185,129,0.04);
  border: 1px solid rgba(16,185,129,0.12);
  border-radius: 14px;
  font-size: 14px;
  color: #1e293b;
  transition: all 0.25s;
  font-weight: 500;
}

.facility-item:hover {
  background: rgba(16,185,129,0.08);
  border-color: rgba(16,185,129,0.25);
  box-shadow: 0 2px 8px rgba(16,185,129,0.08);
}

.facility-item .el-icon {
  color: #10b981;
  font-size: 16px;
}

.facility-status {
  margin-left: auto;
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 12px;
  background: rgba(16,185,129,0.1);
  color: #059669;
  font-weight: 600;
}

/* ========== Right Sidebar ========== */

/* Rating Card */
.rating-body {
  padding: 36px 24px 28px;
  text-align: center;
}

.rating-score {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 100px;
  height: 100px;
  font-size: 42px;
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 16px;
  background: linear-gradient(135deg, #fef3c7, #fef9c3);
  border: 3px solid #fbbf24;
  border-radius: 50%;
  box-shadow: 0 0 0 8px rgba(251,191,36,0.12), 0 0 0 16px rgba(251,191,36,0.05);
}

.rating-stars {
  margin-bottom: 8px;
  display: flex;
  justify-content: center;
}

.rating-count {
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 22px;
  font-weight: 500;
}

.rating-action :deep(.el-button) {
  width: 100%;
  border-radius: 24px !important;
  border: 1px solid rgba(99,102,241,0.2) !important;
  background: rgba(255,255,255,0.7) !important;
  color: #6366f1 !important;
  font-weight: 600 !important;
  padding: 12px 20px !important;
  transition: all 0.25s !important;
}

.rating-action :deep(.el-button:hover) {
  background: rgba(99,102,241,0.06) !important;
  border-color: rgba(99,102,241,0.4) !important;
  box-shadow: 0 4px 14px rgba(99,102,241,0.12);
}

/* Gallery Card */
.gallery-grid {
  padding: 16px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.gallery-item {
  aspect-ratio: 1;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.gallery-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.gallery-item:hover img {
  transform: scale(1.08);
}

.gallery-more {
  aspect-ratio: 1;
  background: linear-gradient(135deg, rgba(99,102,241,0.7), rgba(139,92,246,0.7));
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 14px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.gallery-more:hover {
  background: linear-gradient(135deg, rgba(99,102,241,0.85), rgba(139,92,246,0.85));
  transform: scale(0.96);
}

.gallery-more span:first-child {
  font-size: 36px;
  font-weight: 800;
}

.gallery-more span:last-child {
  font-size: 13px;
  margin-top: 2px;
  opacity: 0.9;
}

/* Facilities Card */
.facilities-list {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.facility-badge {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  background: rgba(16,185,129,0.03);
  border: 1px solid rgba(16,185,129,0.10);
  border-radius: 12px;
  transition: all 0.2s;
}

.facility-badge:hover {
  background: rgba(16,185,129,0.07);
  border-color: rgba(16,185,129,0.2);
}

.facility-badge .el-icon {
  color: #10b981;
}

.facility-badge span:first-of-type {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.facility-badge .status {
  margin-left: auto;
  font-size: 12px;
  font-weight: 600;
  color: #10b981;
  padding: 2px 8px;
  background: rgba(16,185,129,0.08);
  border-radius: 10px;
}

.map-container {
  margin: 16px;
  height: 300px;
  background: rgba(255,255,255,0.35);
  border: 1px solid rgba(255,255,255,0.5);
  border-radius: 14px;
  overflow: hidden;
  position: relative;
}

#amap-container {
  width: 100%;
  height: 100%;
  min-height: 300px;
}

/* ========== Skeleton ========== */
.hero-skeleton {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 40%, #a78bfa 100%);
}

.glass-card.skeleton-card {
  background: rgba(255,255,255,0.5);
  border: 1px solid rgba(255,255,255,0.55);
  border-radius: 24px;
  overflow: hidden;
}

.card-pad {
  padding: 28px 24px;
}

.empty-hint {
  text-align: center;
  color: #94a3b8;
  font-size: 13px;
  padding: 20px 0;
  font-weight: 500;
}

/* ========== Responsive ========== */
@media (max-width: 1024px) {
  .main-content {
    grid-template-columns: 1fr;
    margin-top: 0;
  }

  .hero-banner {
    height: 500px;
  }

  .spot-title {
    font-size: 40px;
  }
}

@media (max-width: 768px) {
  .hero-banner {
    height: 400px;
  }

  .hero-overlay {
    padding: 60px 20px 30px;
  }

  .spot-title {
    font-size: 30px;
    letter-spacing: 1px;
  }

  .spot-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-buttons :deep(.el-button) {
    width: 100%;
    justify-content: center;
  }

  .weather-details {
    grid-template-columns: repeat(2, 1fr);
  }

  .food-list,
  .hotel-list {
    grid-template-columns: 1fr;
  }

  .facilities-grid {
    grid-template-columns: 1fr;
  }
}
</style>
