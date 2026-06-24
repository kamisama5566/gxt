<template>
  <main class="hotels-page">
    <section class="hero" aria-labelledby="hotels-title">
      <div class="hero-bg" aria-hidden="true"></div>
      <div class="hero-glow" aria-hidden="true"></div>

      <div class="hero-content">
        <div class="hero-text">
          <span class="hero-eyebrow">Stay in Guangxi</span>
          <h1 id="hotels-title">下榻<br>广西</h1>
          <p>从五星级江景酒店到千年古镇客栈<br>四十八家精选住宿，等你安顿旅途</p>
        </div>

        <div class="hero-stats">
          <div class="stat" v-for="s in stats" :key="s.label">
            <span class="stat-num">{{ s.value }}</span>
            <span class="stat-label">{{ s.label }}</span>
          </div>
        </div>
      </div>
    </section>

    <div class="main-container">
      <section class="city-nav" aria-label="按城市筛选">
        <button
          class="city-chip nearby-chip"
          :class="{ active: nearbyMode }"
          @click="goNearby"
        >
          <span class="nearby-dot"></span>
          {{ locating ? '定位中…' : nearbyMode ? '附近 · ' + nearbyRadius + 'm' : '📍 附近' }}
        </button>
        <button
          v-for="city in cityNav"
          :key="city.id"
          class="city-chip"
          :class="{ active: !nearbyMode && selectedCityId === city.id }"
          @click="selectCity(city.id)"
        >
          {{ city.name }}
        </button>
      </section>

      <section class="star-nav" aria-label="按星级筛选">
        <button
          v-for="star in starOptions"
          :key="star.key"
          class="star-chip"
          :class="{ active: activeStar === star.key }"
          @click="filterByStar(star.key)"
        >
          {{ star.label }}
        </button>
      </section>

      <section class="filter-bar" aria-label="搜索筛选">
        <el-input
          v-model="keyword"
          placeholder="搜索酒店名称、地址…"
          prefix-icon="Search"
          class="search-input"
          clearable
          size="large"
        />
        <el-select v-model="selectedCityId" placeholder="选择城市" clearable class="filter-select" size="large">
          <el-option v-for="city in cities" :key="city.id" :label="city.name" :value="city.id" />
        </el-select>
        <el-button class="reset-btn" :disabled="!hasFilter" @click="clearFilters" size="large">
          重置筛选
        </el-button>
      </section>

      <section v-if="bentoHotels.length && !hasFilter && !nearbyMode" class="bento-section" aria-labelledby="bento-title">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">Editor's Picks</span>
            <h2 id="bento-title">精选酒店</h2>
          </div>
          <span class="section-note">住进广西最美的风景里</span>
        </div>

        <div class="bento-grid">
          <button type="button" class="bento-card bento-hero" @click="showDetail(bentoHotels[0])">
            <div class="bento-img" :style="getHotelImageStyle(bentoHotels[0])" :class="{ placeholder: !getHotelImage(bentoHotels[0]) }">
              <span v-if="!getHotelImage(bentoHotels[0])" class="img-placeholder">暂无图片</span>
            </div>
            <div class="bento-body">
              <div class="bento-tags">
                <span class="star-badge">{{ '★'.repeat(bentoHotels[0].starRating || 3) }}</span>
                <span class="tag-rec">精选</span>
              </div>
              <h3>{{ bentoHotels[0].name }}</h3>
              <p>{{ truncate(bentoHotels[0].description, 80) }}</p>
              <div class="bento-meta">
                <span>{{ bentoHotels[0].address || '' }}</span>
                <span class="bento-price" v-if="bentoHotels[0].minPrice">¥{{ bentoHotels[0].minPrice }}起</span>
              </div>
            </div>
          </button>

          <button v-for="hotel in bentoHotels.slice(1)" :key="'bento-'+hotel.id" type="button" class="bento-card bento-side" @click="showDetail(hotel)">
            <div class="bento-img" :style="getHotelImageStyle(hotel)" :class="{ placeholder: !getHotelImage(hotel) }">
              <span v-if="!getHotelImage(hotel)" class="img-placeholder">暂无图片</span>
            </div>
            <div class="bento-body">
              <div class="bento-tags">
                <span class="star-badge">{{ '★'.repeat(hotel.starRating || 3) }}</span>
                <span class="tag-price" v-if="hotel.minPrice">¥{{ hotel.minPrice }}</span>
              </div>
              <h3>{{ hotel.name }}</h3>
              <p>{{ truncate(hotel.description, 40) }}</p>
            </div>
          </button>
        </div>
      </section>

      <section class="hotels-section" aria-labelledby="all-title">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">{{ nearbyMode ? 'Nearby' : hasFilter ? 'Results' : 'All Stays' }}</span>
            <h2 id="all-title">{{ nearbyMode ? '附近酒店' : hasFilter ? '筛选结果' : '全部酒店' }}</h2>
          </div>
          <span class="section-note">{{ filteredHotels.length }} 家酒店{{ nearbyMode ? ' · 按距离排序' : '' }}</span>
        </div>

        <div v-if="filteredHotels.length === 0" class="empty">
          <div class="empty-icon">🏨</div>
          <h3>没有找到匹配的酒店</h3>
          <p>换个城市、星级或关键词再试试</p>
        </div>

        <div v-else class="magazine-grid">
          <button
            v-for="(hotel, idx) in filteredHotels"
            :key="hotel.id"
            type="button"
            class="mag-card"
            :class="{ 'mag-wide': idx % 7 === 0 && idx > 0 }"
            @click="showDetail(hotel)"
          >
            <div class="mag-img" :style="getHotelImageStyle(hotel)" :class="{ placeholder: !getHotelImage(hotel) }">
              <span v-if="!getHotelImage(hotel)" class="img-placeholder">暂无图片</span>
              <div class="mag-gradient"></div>
              <span class="mag-star-badge">{{ '★'.repeat(hotel.starRating || 3) }}</span>
            </div>
            <div class="mag-body">
              <div class="mag-top-tags">
                <span class="mag-city-tag">{{ getCityName(hotel.cityId) }}</span>
                <span v-if="nearbyMode && hotel.facilities" class="mag-dist-tag">{{ hotel.facilities }}</span>
              </div>
              <h3 class="mag-title">{{ hotel.name }}</h3>
              <p class="mag-desc">{{ truncate(hotel.description, 48) }}</p>
              <span class="mag-footer">
                <span>{{ hotel.facilities ? hotel.facilities.split(',')[0] : '' }}</span>
                <span class="mag-price" v-if="hotel.minPrice">¥{{ hotel.minPrice }}<small>起</small></span>
              </span>
            </div>
            <div class="mag-shine" aria-hidden="true"></div>
          </button>
        </div>
      </section>
    </div>

    <Transition name="dialog">
      <div v-if="showDialog" class="detail-overlay" @click.self="showDialog = false">
        <div class="detail-sheet">
          <button class="detail-close" @click="showDialog = false" aria-label="关闭">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>

          <template v-if="currentHotel">
            <div class="detail-hero" v-if="getHotelImage(currentHotel)">
              <img :src="getHotelImage(currentHotel)" :alt="currentHotel.name" />
            </div>

            <div class="detail-body">
              <div class="detail-header">
                <div class="detail-chips">
                  <span class="star-badge-lg">{{ '★'.repeat(currentHotel.starRating || 3) }}</span>
                  <span class="tag-rec" v-if="currentHotel.isRecommended">精选酒店</span>
                  <span class="tag-price-lg" v-if="currentHotel.minPrice">¥{{ currentHotel.minPrice }}<small> / 晚起</small></span>
                </div>
                <h2>{{ currentHotel.name }}</h2>
              </div>

              <p class="detail-desc">{{ currentHotel.description || '这家酒店暂无详细介绍。' }}</p>

              <div class="detail-info-grid">
                <div class="info-card" v-if="getCityName(currentHotel.cityId)">
                  <span class="info-icon">🏙️</span>
                  <span class="info-label">所在城市</span>
                  <span class="info-val">{{ getCityName(currentHotel.cityId) }}</span>
                </div>
                <div class="info-card" v-if="currentHotel.address">
                  <span class="info-icon">📍</span>
                  <span class="info-label">地址</span>
                  <span class="info-val">{{ currentHotel.address }}</span>
                </div>
                <div class="info-card" v-if="currentHotel.facilities">
                  <span class="info-icon">🏊</span>
                  <span class="info-label">设施</span>
                  <span class="info-val">{{ currentHotel.facilities }}</span>
                </div>
                <div class="info-card">
                  <span class="info-icon">⭐</span>
                  <span class="info-label">星级</span>
                  <span class="info-val">{{ currentHotel.starRating || 3 }}星级</span>
                </div>
              </div>

              <a
                v-if="currentHotel.bookingUrl"
                :href="currentHotel.bookingUrl"
                target="_blank"
                class="book-btn"
              >
                立即预订 · 同程旅行
                <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M4 10H16M16 10L11 5M16 10L11 15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
              </a>
              <a v-else href="https://www.ly.com/hotel/guangxi" target="_blank" class="book-btn book-btn-alt">
                查看同程酒店 · 广西
                <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M4 10H16M16 10L11 5M16 10L11 15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
              </a>
            </div>
          </template>
        </div>
      </div>
    </Transition>
  </main>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { getCache, setCache } from '../utils/cache'

const starOptions = [
  { key: 'all', label: '全部' },
  { key: '5', label: '五星/奢华' },
  { key: '4', label: '四星/高档' },
  { key: '3', label: '三星/舒适' },
]

const hotels = ref([])
const cities = ref([])
const recommendedHotels = ref([])
const selectedCityId = ref(null)
const activeStar = ref('all')
const minStar = ref(null)
const keyword = ref('')
const nearbyMode = ref(false)
const locating = ref(false)
const nearbyRadius = ref(3000)
const showDialog = ref(false)
const currentHotel = ref(null)

const cityNav = computed(() => cities.value)

const stats = computed(() => [
  { value: nearbyMode.value ? filteredHotels.value.length : hotels.value.length, label: nearbyMode.value ? '附近住宿' : '家精选住宿' },
  { value: recommendedHotels.value.length, label: '编辑推荐' },
  { value: cities.value.length, label: '覆盖城市' },
])

const hasFilter = computed(() =>
  Boolean(selectedCityId.value || minStar.value || keyword.value.trim())
)

const bentoHotels = computed(() => recommendedHotels.value.slice(0, 3))

const filteredHotels = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  if (!kw) return hotels.value
  return hotels.value.filter(h =>
    h.name?.toLowerCase().includes(kw) ||
    h.description?.toLowerCase().includes(kw) ||
    h.address?.toLowerCase().includes(kw)
  )
})

const getFirstImage = (images) => {
  if (!images) return ''
  return images.split(',')[0].trim()
}

const getHotelImage = (hotel) => getFirstImage(hotel?.images)

const getHotelImageStyle = (hotel) => {
  const img = getHotelImage(hotel)
  return img ? { backgroundImage: `url(${img})` } : {}
}

const getCityName = (cityId) => {
  const city = cities.value.find(c => c.id === cityId)
  return city?.name || ''
}

const truncate = (text, max) => {
  if (!text) return ''
  return text.length > max ? `${text.substring(0, max)}…` : text
}

const filterByStar = (key) => {
  activeStar.value = key
  minStar.value = key === 'all' ? null : parseInt(key)
  fetchHotels()
}

const selectCity = (cityId) => {
  nearbyMode.value = false
  if (selectedCityId.value === cityId) {
    selectedCityId.value = null
  } else {
    selectedCityId.value = cityId
  }
  fetchHotels()
}

const goNearby = () => {
  if (locating.value) return
  if (nearbyMode.value) {
    nearbyMode.value = false
    fetchHotels()
    return
  }
  locating.value = true

  const fallbackToIp = () => {
    axios.get('/api/map/ip-location')
      .then(res => {
        const data = res.data
        if (data && data.longitude) {
          nearbyMode.value = true
          selectedCityId.value = null
          fetchNearbyHotels(data.longitude, data.latitude)
        }
        locating.value = false
      })
      .catch(() => { locating.value = false })
  }

  if (!navigator.geolocation) {
    fallbackToIp()
    return
  }

  navigator.geolocation.getCurrentPosition(
    (pos) => {
      nearbyMode.value = true
      selectedCityId.value = null
      fetchNearbyHotels(pos.coords.longitude, pos.coords.latitude)
      locating.value = false
    },
    () => fallbackToIp(),
    { enableHighAccuracy: false, timeout: 8000, maximumAge: 60000 }
  )
}

const fetchNearbyHotels = async (lng, lat) => {
  try {
    const res = await axios.get('/api/hotels/nearby', { params: { lng, lat, radius: nearbyRadius.value } })
    hotels.value = res.data || []
  } catch (e) {
    console.error('附近酒店加载失败', e)
  }
}

const clearFilters = () => {
  keyword.value = ''
  selectedCityId.value = null
  minStar.value = null
  activeStar.value = 'all'
  nearbyMode.value = false
  fetchHotels()
}

const fetchHotels = async () => {
  try {
    const params = {}
    if (selectedCityId.value) params.cityId = selectedCityId.value
    if (minStar.value) params.minStar = minStar.value
    const res = await axios.get('/api/hotels', { params })
    hotels.value = res.data || []
  } catch (e) {
    console.error('加载酒店失败', e)
  }
}

const showDetail = (hotel) => {
  currentHotel.value = hotel
  showDialog.value = true
}

const fetchRecommended = async () => {
  try {
    const res = await axios.get('/api/hotels/recommended')
    recommendedHotels.value = res.data || []
  } catch (e) {
    console.error('加载推荐酒店失败', e)
  }
}

const fetchCities = async () => {
  const cached = getCache('cities')
  if (cached) { cities.value = cached; return }
  try {
    const res = await axios.get('/api/cities')
    cities.value = res.data || []
    setCache('cities', res.data)
  } catch (e) {
    console.error('加载城市失败', e)
  }
}

onMounted(() => {
  fetchHotels()
  fetchRecommended()
  fetchCities()
})
</script>

<style scoped>
.hotels-page {
  --bg: #fafaf9;
  --surface: #fff;
  --text: #1c1917;
  --text-muted: #78716c;
  --border: #e7e5e4;
  --shadow-sm: 0 1px 2px rgba(0,0,0,.04);
  --shadow-md: 0 4px 16px rgba(0,0,0,.06);
  --shadow-lg: 0 12px 40px rgba(0,0,0,.08);
  --shadow-xl: 0 24px 80px rgba(0,0,0,.12);
  --radius-sm: 12px;
  --radius-md: 20px;
  --radius-lg: 28px;
  min-height: 100vh;
  background: var(--bg);
  color: var(--text);
  -webkit-font-smoothing: antialiased;
}

/* ── Hero ── */
.hero {
  position: relative;
  isolation: isolate;
  min-height: 520px;
  display: flex;
  align-items: center;
  overflow: hidden;
}
.hero-bg {
  position: absolute;
  inset: 0; z-index: -2;
  background:
    linear-gradient(135deg, #1c1917 0%, #292524 35%, #44403c 65%, #1c1917 100%),
    url('../image/pexels-vantrangho-4621012.jpg') center/cover;
  background-blend-mode: overlay;
}
.hero-glow {
  position: absolute;
  inset: 0; z-index: -1;
  background:
    radial-gradient(ellipse at 80% 30%, rgba(147,197,253,.15) 0%, transparent 50%),
    radial-gradient(ellipse at 20% 60%, rgba(251,191,36,.12) 0%, transparent 50%),
    linear-gradient(180deg, transparent 60%, var(--bg) 100%);
}
.hero-content {
  width: min(1180px, calc(100% - 48px));
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr auto;
  align-items: end;
  gap: 64px;
  padding: 100px 0 120px;
}
.hero-eyebrow {
  display: inline-block;
  color: #93c5fd;
  font-size: 13px; font-weight: 700;
  letter-spacing: .16em; text-transform: uppercase;
  margin-bottom: 16px;
}
.hero-text h1 {
  margin: 0;
  color: #fafaf9;
  font-size: clamp(56px, 8vw, 100px);
  line-height: .92; font-weight: 900;
  letter-spacing: -.03em;
}
.hero-text p {
  margin: 20px 0 0;
  max-width: 520px;
  color: #d6d3d1;
  font-size: 17px; line-height: 1.75;
}
.hero-stats {
  display: flex; gap: 2px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  background: rgba(255,255,255,.12);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255,255,255,.18);
}
.stat {
  display: flex; flex-direction: column; align-items: center; gap: 4px;
  padding: 22px 28px;
  background: rgba(255,255,255,.08);
  min-width: 100px;
}
.stat-num {
  color: #fafaf9;
  font-size: 30px; font-weight: 850; line-height: 1;
}
.stat-label {
  color: #a8a29e;
  font-size: 13px; font-weight: 600;
}

/* ── Main Container ── */
.main-container {
  width: min(1180px, calc(100% - 48px));
  margin: -60px auto 0;
  padding-bottom: 80px;
  position: relative; z-index: 2;
}

/* ── Category Nav (酒店类型) ── */
.category-nav, .star-nav, .city-nav {
  display: flex; gap: 8px; margin-bottom: 14px;
  overflow-x: auto;
  scrollbar-width: none;
  -webkit-overflow-scrolling: touch;
}
.category-nav::-webkit-scrollbar, .star-nav::-webkit-scrollbar, .city-nav::-webkit-scrollbar { display: none; }

.cat-chip {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 10px 20px;
  border: 1.5px solid var(--border);
  border-radius: 999px;
  background: var(--surface);
  color: var(--text-muted);
  font-size: 14px; font-weight: 700;
  white-space: nowrap; cursor: pointer;
  transition: all .22s ease;
}
.cat-emoji { font-size: 16px; }
.cat-chip:hover {
  border-color: #d6d3d1; color: var(--text);
  transform: translateY(-1px);
}
.cat-chip.active {
  border-color: var(--chip-color, #d97706);
  background: var(--chip-bg, #fffbeb);
  color: var(--chip-color, #d97706);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--chip-color, #d97706) 16%, transparent);
}

/* ── Star Nav ── */
.star-chip {
  display: inline-flex; align-items: center;
  padding: 8px 18px;
  border: 1.5px solid var(--border);
  border-radius: 999px;
  background: var(--surface);
  color: var(--text-muted);
  font-size: 13px; font-weight: 600;
  white-space: nowrap; cursor: pointer;
  transition: all .22s ease;
}
.star-chip:hover { border-color: #d6d3d1; color: var(--text); transform: translateY(-1px); }
.star-chip.active {
  border-color: #d97706;
  background: #fffbeb;
  color: #d97706;
}

.city-chip {
  display: inline-flex; align-items: center;
  padding: 8px 16px;
  border: 1.5px solid var(--border);
  border-radius: 999px;
  background: var(--surface);
  color: var(--text-muted);
  font-size: 13px; font-weight: 600;
  white-space: nowrap; cursor: pointer;
  transition: all .22s ease;
}
.city-chip:hover { border-color: #d6d3d1; color: var(--text); transform: translateY(-1px); }
.city-chip.active {
  border-color: #d97706;
  background: #fffbeb;
  color: #d97706;
}

.nearby-chip {
  border-color: #0891b2;
  background: #ecfeff;
  color: #0891b2;
  font-weight: 700;
  gap: 6px;
}
.nearby-chip:hover { border-color: #06b6d4; color: #0891b2; background: #cffafe; }
.nearby-chip.active {
  border-color: #0891b2;
  background: #0891b2;
  color: #fff;
}
.nearby-dot {
  width: 8px; height: 8px; border-radius: 50%;
  background: currentColor;
  animation: pulse-dot 1.6s ease-in-out infinite;
}
@keyframes pulse-dot {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: .4; transform: scale(1.4); }
}

.mag-top-tags {
  display: flex; gap: 8px; align-items: center; margin-bottom: 10px;
}
.mag-dist-tag {
  display: inline-flex; align-items: center;
  padding: 4px 10px; border-radius: 999px;
  font-size: 11px; font-weight: 750;
  background: #ecfeff; color: #0891b2;
}

/* ── Filter Bar ── */
.filter-bar {
  display: grid;
  grid-template-columns: minmax(280px, 1fr) 180px auto;
  gap: 12px; align-items: center;
  padding: 14px;
  border-radius: var(--radius-sm);
  background: var(--surface);
  border: 1px solid var(--border);
  box-shadow: var(--shadow-md);
  margin-bottom: 8px;
}
.reset-btn { min-height: 40px; font-weight: 600; }

/* ── Section Head ── */
.section-head {
  display: flex; align-items: end; justify-content: space-between;
  gap: 24px; margin: 52px 0 24px;
}
.section-eyebrow {
  display: inline-block;
  color: #d97706;
  font-size: 12px; font-weight: 800;
  letter-spacing: .14em; text-transform: uppercase;
  margin-bottom: 6px;
}
.section-head h2 { margin: 0; font-size: 30px; font-weight: 850; letter-spacing: -.02em; }
.section-note { color: var(--text-muted); font-size: 14px; white-space: nowrap; }

/* ── Bento Grid ── */
.bento-section { margin-top: 8px; }
.bento-grid {
  display: grid;
  grid-template-columns: 1.3fr 1fr;
  grid-template-rows: 220px 220px;
  gap: 16px;
}
.bento-card {
  position: relative; display: flex;
  border: none; border-radius: var(--radius-md); overflow: hidden;
  background: var(--surface); box-shadow: var(--shadow-md);
  cursor: pointer; text-align: left; color: inherit;
  transition: transform .28s ease, box-shadow .28s ease;
}
.bento-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl), 0 0 0 1px rgba(251,191,36,.2);
}
.bento-hero { grid-row: 1 / -1; flex-direction: column; }
.bento-side { flex-direction: row; }

.bento-img {
  flex: 0 0 auto;
  background-size: cover; background-position: center;
  position: relative;
}
.bento-hero .bento-img { height: 55%; }
.bento-side .bento-img { width: 44%; height: auto; }
.bento-img.placeholder { background: linear-gradient(135deg, #f5f5f4, #e7e5e4); }

.img-placeholder {
  position: absolute; inset: 0;
  display: flex; align-items: center; justify-content: center;
  color: #a8a29e; font-size: 14px; font-weight: 700;
}

.bento-body {
  flex: 1; display: flex; flex-direction: column;
  justify-content: center; padding: 24px; min-width: 0;
}
.bento-hero .bento-body { justify-content: flex-start; padding-top: 18px; }
.bento-body h3 { margin: 10px 0 8px; font-size: 20px; font-weight: 800; letter-spacing: -.01em; line-height: 1.25; }
.bento-hero .bento-body h3 { font-size: 26px; }
.bento-body p { margin: 0 0 auto; color: var(--text-muted); font-size: 14px; line-height: 1.55; }

.bento-tags { display: flex; gap: 8px; align-items: center; }
.star-badge { display: inline-flex; align-items: center; color: #d97706; font-size: 14px; letter-spacing: 1px; }
.tag-rec { display: inline-flex; align-items: center; padding: 4px 10px; border-radius: 999px; font-size: 11px; font-weight: 750; background: #1c1917; color: #fbbf24; }
.tag-price { font-size: 16px; font-weight: 850; color: #dc2626; }
.bento-price { font-size: 17px; font-weight: 850; color: #dc2626; }
.bento-meta { display: flex; gap: 12px; margin-top: 12px; font-size: 13px; color: var(--text-muted); font-weight: 600; align-items: center; justify-content: space-between; }

/* ── Magazine Grid ── */
.magazine-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}
.mag-card {
  position: relative; display: flex; flex-direction: column;
  min-height: 380px;
  border: none; border-radius: var(--radius-md); overflow: hidden;
  background: var(--surface); box-shadow: var(--shadow-sm);
  cursor: pointer; text-align: left; color: inherit;
  transition: transform .30s cubic-bezier(.25,.46,.45,.94), box-shadow .30s ease;
  isolation: isolate;
}
.mag-card:hover { transform: translateY(-6px) scale(1.01); box-shadow: var(--shadow-xl); }
.mag-card:hover .mag-shine { opacity: 1; }

.mag-shine {
  position: absolute; inset: 0; z-index: 1; pointer-events: none;
  border-radius: inherit;
  background: radial-gradient(ellipse at 50% 0%, rgba(147,197,253,.08), transparent 60%);
  opacity: 0; transition: opacity .35s ease;
}

.mag-img {
  position: relative; height: 200px;
  background-size: cover; background-position: center;
}
.mag-img.placeholder { background: linear-gradient(135deg, #f5f5f4, #e7e5e4); }
.mag-gradient {
  position: absolute; inset: 0;
  background: linear-gradient(180deg, transparent 40%, rgba(0,0,0,.45) 100%);
}
.mag-star-badge {
  position: absolute; top: 12px; right: 12px; z-index: 2;
  padding: 5px 10px; border-radius: 999px;
  background: rgba(0,0,0,.55); color: #fbbf24;
  font-size: 12px; letter-spacing: .5px;
  backdrop-filter: blur(8px);
}

.mag-body {
  flex: 1; display: flex; flex-direction: column;
  padding: 18px 20px 20px;
  position: relative; z-index: 2;
}
.mag-city-tag {
  display: inline-flex; align-self: flex-start; align-items: center;
  padding: 4px 10px; border-radius: 999px;
  font-size: 11px; font-weight: 750;
  background: #eff6ff; color: #1d4ed8;
  margin-bottom: 10px;
}
.mag-title { margin: 0 0 6px; font-size: 19px; font-weight: 800; letter-spacing: -.01em; line-height: 1.3; }
.mag-desc { margin: 0; color: var(--text-muted); font-size: 13.5px; line-height: 1.55; flex: 1; }
.mag-footer {
  display: flex; align-items: center; justify-content: space-between;
  margin-top: 14px; font-size: 13px; color: #44403c; font-weight: 650;
}
.mag-price { font-size: 17px; font-weight: 850; color: #dc2626; }
.mag-price small { font-size: 12px; font-weight: 500; color: #78716c; }

.mag-wide { grid-column: span 2; }
@media (max-width: 720px) { .mag-wide { grid-column: span 1; } }

/* ── Empty ── */
.empty {
  display: flex; flex-direction: column; align-items: center;
  padding: 80px 24px;
  border: 1.5px dashed #d6d3d1;
  border-radius: var(--radius-lg);
  text-align: center;
}
.empty-icon { font-size: 48px; margin-bottom: 12px; }
.empty h3 { margin: 0 0 6px; font-size: 19px; }
.empty p { margin: 0; color: var(--text-muted); font-size: 14px; }

/* ── Detail Overlay ── */
.detail-overlay {
  position: fixed; inset: 0; z-index: 999;
  display: flex; align-items: center; justify-content: center;
  padding: 32px;
  background: rgba(0,0,0,.55);
  backdrop-filter: blur(8px);
}
.detail-sheet {
  width: min(600px, 100%);
  max-height: 88vh; overflow-y: auto;
  border-radius: var(--radius-lg);
  background: var(--surface);
  box-shadow: var(--shadow-xl);
  position: relative;
}
.detail-close {
  position: absolute; top: 16px; right: 16px; z-index: 3;
  width: 40px; height: 40px;
  display: flex; align-items: center; justify-content: center;
  border: none; border-radius: 50%;
  background: rgba(0,0,0,.45); color: #fff;
  cursor: pointer; transition: background .2s;
}
.detail-close:hover { background: rgba(0,0,0,.65); }

.detail-hero { overflow: hidden; border-radius: var(--radius-lg) var(--radius-lg) 0 0; }
.detail-hero img { display: block; width: 100%; max-height: 320px; object-fit: cover; }
.detail-body { padding: 28px 30px 32px; }

.detail-header h2 { margin: 14px 0 0; font-size: 28px; font-weight: 850; letter-spacing: -.02em; }
.detail-chips { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.star-badge-lg {
  display: inline-flex; align-items: center;
  padding: 6px 14px; border-radius: 999px;
  font-size: 18px; letter-spacing: 1px;
  background: #fffbeb; color: #d97706; font-weight: 700;
}
.tag-price-lg {
  display: inline-flex; align-items: baseline; gap: 2px;
  padding: 6px 14px; border-radius: 999px;
  font-size: 22px; font-weight: 850;
  color: #dc2626; background: #fef2f2;
}
.tag-price-lg small { font-size: 12px; font-weight: 500; color: #78716c; }

.detail-desc { margin: 18px 0 22px; color: #44403c; font-size: 15px; line-height: 1.8; }

.detail-info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 24px; }
.info-card {
  display: flex; flex-direction: column; gap: 4px;
  padding: 16px; border-radius: var(--radius-sm);
  background: #fafaf9;
}
.info-icon { font-size: 18px; }
.info-label { font-size: 12px; font-weight: 700; color: var(--text-muted); text-transform: uppercase; letter-spacing: .04em; }
.info-val { font-size: 14px; font-weight: 650; color: var(--text); }

.book-btn {
  display: flex; align-items: center; justify-content: center; gap: 8px;
  width: 100%; padding: 16px;
  border: none; border-radius: var(--radius-sm);
  background: linear-gradient(135deg, #d97706, #ea580c);
  color: #fff; font-size: 17px; font-weight: 750;
  text-decoration: none; cursor: pointer;
  transition: all .25s ease;
  box-shadow: 0 4px 16px rgba(217,119,6,.25);
}
.book-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 28px rgba(217,119,6,.35); }
.book-btn-alt {
  background: linear-gradient(135deg, #1d4ed8, #2563eb);
  box-shadow: 0 4px 16px rgba(29,78,216,.25);
}

/* ── Dialog Transition ── */
.dialog-enter-active { transition: all .35s cubic-bezier(.16,1,.3,1); }
.dialog-leave-active { transition: all .25s ease-in; }
.dialog-enter-from { opacity: 0; }
.dialog-enter-from .detail-sheet { transform: translateY(30px) scale(.96); opacity: 0; }
.dialog-leave-to { opacity: 0; }
.dialog-leave-to .detail-sheet { transform: translateY(20px) scale(.98); opacity: 0; }

/* ── Responsive ── */
@media (max-width: 1100px) {
  .hero-content { grid-template-columns: 1fr; gap: 36px; padding-top: 60px; padding-bottom: 100px; }
  .hero-stats { width: fit-content; }
  .bento-grid { grid-template-columns: 1fr; grid-template-rows: auto; }
  .bento-hero { grid-row: auto; flex-direction: row; }
  .bento-hero .bento-img { width: 44%; height: auto; flex: 0 0 auto; }
  .bento-hero .bento-body { justify-content: center; padding: 20px; }
  .bento-hero .bento-body h3 { font-size: 20px; }
  .filter-bar { grid-template-columns: 1fr 1fr; }
  .filter-bar .search-input { grid-column: 1 / -1; }
}
@media (max-width: 640px) {
  .hero-content, .main-container { width: min(100% - 32px, 1180px); }
  .hero-text h1 { font-size: clamp(40px, 12vw, 64px); }
  .hero-text p br { display: none; }
  .hero-stats { width: 100%; }
  .stat { padding: 16px 14px; min-width: 0; flex: 1; }
  .stat-num { font-size: 24px; }
  .bento-hero, .bento-side { flex-direction: column; }
  .bento-hero .bento-img, .bento-side .bento-img { width: 100%; height: 180px; }
  .filter-bar { grid-template-columns: 1fr; }
  .magazine-grid { grid-template-columns: 1fr; }
  .detail-info-grid { grid-template-columns: 1fr; }
  .mag-wide { grid-column: span 1; }
}
@media (prefers-reduced-motion: reduce) {
  .bento-card, .mag-card, .cat-chip, .star-chip, .city-chip { transition: none; }
  .bento-card:hover, .mag-card:hover { transform: none; }
}
</style>
