<template>
  <div class="city-detail" :key="route.params.id">
    <!-- 返回按钮 -->
    <button class="back-btn" @click="handleBack">← 返回全省地图</button>

    <!-- 城市地图 -->
    <div class="city-map-container">
      <div class="map-canvas" ref="mapCanvasRef"></div>
    </div>
    
    <!-- 景点列表 -->
    <div class="spots-section">
      <h2>🏞️ {{ city.name }} - 景点列表</h2>
      <div v-loading="loading" class="spots-grid">
        <SpotCard
          v-for="spot in spots"
          :key="spot.id"
          :spot="spot"
        />
        <div v-if="!loading && spots.length === 0" class="no-data">
          暂无景点数据
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import * as echarts from 'echarts'
import SpotCard from '../components/SpotCard.vue'

// 静态导入所有城市的 GeoJSON
import nanningGeo from '../GuangxiMap/nanning.json'
import liuzhouGeo from '../GuangxiMap/liuzhou.json'
import guilinGeo from '../GuangxiMap/guilin.json'
import beihaiGeo from '../GuangxiMap/beihai.json'
import yulinGeo from '../GuangxiMap/yulin.json'
import baiseGeo from '../GuangxiMap/baise.json'
import laibinGeo from '../GuangxiMap/laibin.json'
import chongzuoGeo from '../GuangxiMap/chongzuo.json'
import wuzhouGeo from '../GuangxiMap/wuzhou.json'
import hechiGeo from '../GuangxiMap/hechi.json'
import hezhouGeo from '../GuangxiMap/hezhou.json'
import guigangGeo from '../GuangxiMap/guigang.json'
import qinzhouGeo from '../GuangxiMap/qinzhou.json'
import fangchenggangGeo from '../GuangxiMap/fangchenggang.json'
import guangxiGeo from '../GuangxiMap/guangxi.json'


const cityGeoMap = {
  'nanning': nanningGeo, 'liuzhou': liuzhouGeo, 'guilin': guilinGeo,
  'wuzhou': wuzhouGeo, 'beihai': beihaiGeo, 'fangchenggang': fangchenggangGeo,
  'qinzhou': qinzhouGeo, 'guigang': guigangGeo, 'yulin': yulinGeo,
  'baise': baiseGeo, 'hezhou': hezhouGeo, 'hechi': hechiGeo,
  'laibin': laibinGeo, 'chongzuo': chongzuoGeo
}

const route = useRoute()
const router = useRouter()
const city = ref({})
const spots = ref([])
const loading = ref(false)
const mapCanvasRef = ref(null)
let cityChart = null

const citySlugToId = {
  'guilin': 1,
  'nanning': 2,
  'liuzhou': 3,
  'beihai': 7,
  'wuzhou': 8,
  'yulin': 9,
  'baise': 10,
  'hechi': 11,
  'qinzhou': 12,
  'fangchenggang': 13,
  'guigang': 14,
  'chongzuo': 15,
  'laibin': 16,
  'hezhou': 17
}

const cityNames = {
  'guilin': '桂林', 'nanning': '南宁', 'liuzhou': '柳州',
  'beihai': '北海', 'wuzhou': '梧州', 'yulin': '玉林',
  'baise': '百色', 'hechi': '河池', 'qinzhou': '钦州',
  'fangchenggang': '防城港', 'guigang': '贵港', 'chongzuo': '崇左',
  'laibin': '来宾', 'hezhou': '贺州'
}

const fetchData = async () => {
  try {
    loading.value = true
    const citySlug = route.params.id
    const cityId = citySlugToId[citySlug] || 1

    console.log('🔄 正在获取数据 | 城市:', citySlug, 'ID:', cityId)
    
    // 1. 获取城市信息
    const cityRes = await axios.get('/api/cities')
    const foundCity = cityRes.data.find(c => c.id == cityId)
    if (foundCity) {
      city.value = foundCity
    } else {
      // 如果数据库 ID 不匹配，使用 slug 构造一个临时城市对象
      city.value = { name: cityNames[citySlug] || citySlug, id: cityId }
    }
    
    // 2. 获取景点列表
    const spotsRes = await axios.get('/api/spots', {
      params: { cityId }
    })
    spots.value = spotsRes.data || []

    console.log('✅ 数据获取成功 | 景点数量:', spots.value.length)

    await nextTick()
    initCityMap(citySlug)
  } catch (e) {
    console.error('❌ 获取数据失败', e)
  } finally {
    loading.value = false
  }
}

const initCityMap = (citySlug) => {
  if (!mapCanvasRef.value) return

  // 如果图表已存在，先销毁再重建（防止内存泄漏和配置冲突）
  if (cityChart) {
    cityChart.dispose()
  }

  cityChart = echarts.init(mapCanvasRef.value)
  const cityGeoData = cityGeoMap[citySlug] || guangxiGeo

  echarts.registerMap('city-map', cityGeoData)

  const scatterData = spots.value
    .filter(spot => spot.longitude && spot.latitude)
    .map(spot => ({
      name: spot.name,
      value: [parseFloat(spot.longitude), parseFloat(spot.latitude), spot.name]
    }))

  cityChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (params) => {
        if (params.seriesType === 'scatter') return `<b>${params.name}</b>`
        return params.name
      },
      backgroundColor: 'rgba(0,0,0,0.8)',
      textStyle: { color: '#fff' }
    },
    geo: {
      map: 'city-map',
      roam: true,
      layoutCenter: ['50%', '50%'],
      layoutSize: '85%',
      label: { show: true, color: '#333', fontSize: 10 },
      itemStyle: { areaColor: '#8ecae6', borderColor: '#fff', borderWidth: 1.5 },
      emphasis: { itemStyle: { areaColor: '#ffb703' } }
    },
    series: scatterData.length > 0 ? [{
      type: 'scatter',
      coordinateSystem: 'geo',
      data: scatterData,
      symbolSize: 12,
      label: { show: true, formatter: '{b}', position: 'right', fontSize: 11 },
      itemStyle: { color: '#ff6b6b' }
    }] : []
  })
}

// 监听路由参数变化，解决组件复用导致数据不更新的问题
watch(() => route.params.id, (newId) => {
  if (newId) fetchData()
})

const handleBack = () => {
  router.push('/cities')
}

onMounted(() => {
  fetchData()
})

onBeforeUnmount(() => {
  if (cityChart) cityChart.dispose()
})
</script>

<style scoped>
.city-detail {
  padding-top: 64px;
  min-height: 100vh;
  background: #f0f8ff;
}

.back-btn {
  position: fixed;
  top: 80px;
  left: 20px;
  z-index: 100;
  padding: 12px 24px;
  background: linear-gradient(135deg, #1e3a8a, #2563eb);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 600;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(30, 58, 138, 0.3);
}

.back-btn:hover {
  transform: translateX(-5px);
  box-shadow: 0 6px 20px rgba(30, 58, 138, 0.4);
}

.city-map-container {
  height: 65vh;
  background: linear-gradient(135deg, #e0f2fe 0%, #f0f9ff 100%);
  position: relative;
  border-bottom: 3px solid #1e3a8a;
}

.map-canvas {
  width: 100%;
  height: 100%;
}

.spots-section {
  max-width: 1400px;
  margin: 0 auto;
  padding: 60px 40px;
}

.spots-section h2 {
  font-size: 36px;
  font-weight: 700;
  color: #1e3a8a;
  margin-bottom: 40px;
}

.spots-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 30px;
}

.no-data {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
  font-size: 18px;
}
</style>
