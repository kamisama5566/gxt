<template>
  <div ref="mapContainerRef" class="amap-container">
    <div v-if="sdkError" class="map-overlay map-error-overlay">
      <div class="error-box">
        <span class="error-icon">!</span>
        <p>{{ sdkError }}</p>
        <button class="retry-btn" @click="initComponent">重试</button>
      </div>
    </div>
    <div v-if="isLoading && !sdkError" class="map-overlay">
      <div class="loading-spinner"></div>
      <span>{{ loadingMsg }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import guangxiGeo from '../GuangxiMap/guangxi.json'
import { createDragClickGuard } from '../utils/dragClickGuard.js'

const cityGeoLoaders = {
  '南宁市': () => import('../GuangxiMap/nanning.json'),
  '柳州市': () => import('../GuangxiMap/liuzhou.json'),
  '桂林市': () => import('../GuangxiMap/guilin.json'),
  '梧州市': () => import('../GuangxiMap/wuzhou.json'),
  '北海市': () => import('../GuangxiMap/beihai.json'),
  '防城港市': () => import('../GuangxiMap/fangchenggang.json'),
  '钦州市': () => import('../GuangxiMap/qinzhou.json'),
  '贵港市': () => import('../GuangxiMap/guigang.json'),
  '玉林市': () => import('../GuangxiMap/yulin.json'),
  '百色市': () => import('../GuangxiMap/baise.json'),
  '贺州市': () => import('../GuangxiMap/hezhou.json'),
  '河池市': () => import('../GuangxiMap/hechi.json'),
  '来宾市': () => import('../GuangxiMap/laibin.json'),
  '崇左市': () => import('../GuangxiMap/chongzuo.json')
}

const props = defineProps({
  level: { type: String, default: 'province' },
  currentCity: { type: String, default: '' },
  spots: { type: Array, default: () => [] }
})

const emit = defineEmits(['city-click', 'back-to-province', 'back-to-city', 'district-click'])

const mapContainerRef = ref(null)
const isLoading = ref(false)
const loadingMsg = ref('加载地图数据...')
const sdkError = ref('')

let amap = null
let internalLevel = 'province'
let selectedCityName = ''
let provincePolygons = []
let provinceOutlines = []
let districtPolygons = []
let districtOutlines = []
let districtLevel = 'city'
let selectedDistrictName = ''
let allDistrictFeatures = []
let spotMarkers = []
let spotInfoWindow = null
let resizeObserver = null
let isDestroyed = false
let initTimer = null
let transitionId = 0
let initialZoom = 8
let initialCenter = [108.3, 23.3]
let removeMapClickListeners = null

const CITY_CENTERS = {
  '南宁市': [108.32, 22.82], '柳州市': [109.42, 24.33], '桂林市': [110.28, 25.27],
  '梧州市': [111.28, 23.48], '北海市': [109.12, 21.48], '防城港市': [108.35, 21.70],
  '钦州市': [108.65, 21.98], '贵港市': [109.60, 23.11], '玉林市': [110.18, 22.65],
  '百色市': [106.62, 23.90], '贺州市': [111.57, 24.40], '河池市': [108.06, 24.70],
  '来宾市': [109.23, 23.75], '崇左市': [107.37, 22.38]
}

const O = { color: '#1a1a1a', weight: 3, opacity: 1, dashed: false }   // outer (stroke only)
const I = { color: '#6b7280', weight: 2, opacity: 0.85, dashed: true, fill: '#e8e8e8', fillOpacity: 0.25 }  // inner + gray filter
const H = { color: '#3b82f6', weight: 3, opacity: 1, dashed: false }     // hover/selected
const D = { color: '#e11d48', weight: 4, opacity: 1, dashed: false, fill: '#fecaca', fillOpacity: 0.45 }  // district highlight

// ── geometry ──
function featToPaths(f) {
  const paths = []
  const g = f.geometry
  if (!g?.coordinates) return paths
  if (g.type === 'Polygon') {
    for (const r of g.coordinates) paths.push(r.map(([lng, lat]) => [lng, lat]))
  } else if (g.type === 'MultiPolygon') {
    for (const p of g.coordinates) for (const r of p) paths.push(r.map(([lng, lat]) => [lng, lat]))
  }
  return paths
}

function computeOuterBoundary(features) {
  const edgeMap = new Map()
  function key(a, b) {
    const ax = a[0].toFixed(6), ay = a[1].toFixed(6)
    const bx = b[0].toFixed(6), by = b[1].toFixed(6)
    return ax < bx || (ax === bx && ay < by) ? `${ax},${ay}|${bx},${by}` : `${bx},${by}|${ax},${ay}`
  }
  features.forEach(f => {
    const paths = featToPaths(f)
    paths.forEach(path => {
      if (path.length < 3) return
      for (let i = 0; i < path.length; i++) {
        const a = path[i], b = path[(i + 1) % path.length]
        const k = key(a, b)
        edgeMap.set(k, (edgeMap.get(k) || 0) + 1)
      }
    })
  })
  const outerEdges = new Map()
  for (const [k, c] of edgeMap) { if (c === 1) outerEdges.set(k, true) }
  if (outerEdges.size === 0) return []
  const adj = new Map()
  for (const k of outerEdges.keys()) {
    const [aStr, bStr] = k.split('|')
    const a = aStr.split(',').map(Number), b = bStr.split(',').map(Number)
    const ak = `${a[0].toFixed(6)},${a[1].toFixed(6)}`, bk = `${b[0].toFixed(6)},${b[1].toFixed(6)}`
    if (!adj.has(ak)) adj.set(ak, [])
    if (!adj.has(bk)) adj.set(bk, [])
    adj.get(ak).push(b); adj.get(bk).push(a)
  }
  const visited = new Set(), result = []
  for (const [start] of adj) {
    if (visited.has(start)) continue
    const path = []; let cur = start
    while (!visited.has(cur)) {
      visited.add(cur)
      const [lng, lat] = cur.split(',').map(Number)
      path.push([lng, lat])
      const nb = adj.get(cur) || []
      let next = null
      for (const n of nb) { const nk = `${n[0].toFixed(6)},${n[1].toFixed(6)}`; if (!visited.has(nk)) { next = nk; break } }
      if (!next) break
      cur = next
    }
    if (path.length >= 3) result.push(path)
  }
  return result
}

// ── polygon factory ──
function makePoly(path, opts) {
  const poly = new window.AMap.Polygon({
    path,
    fillColor: opts.fill || '#000',
    fillOpacity: opts.fillOpacity ?? 0,
    strokeColor: opts.color, strokeWeight: opts.weight,
    strokeOpacity: opts.opacity,
    strokeStyle: opts.dashed ? 'dashed' : 'solid',
    strokeDasharray: opts.dashed ? [8, 6] : undefined,
    lineJoin: 'round',
    zIndex: opts.zIndex || 10,
    bubble: false,
    clickable: false
  })
  poly._origStrokeOpacity = opts.opacity
  return poly
}

// ── custom smooth map fly-to (rAF + easeInOutCubic, simultaneous zoom & pan) ──
function smoothFlyTo(targetZoom, targetCenter, duration = 600) {
  return new Promise(resolve => {
    if (!amap) { resolve(); return }
    const startZoom = amap.getZoom()
    const sc = amap.getCenter()
    const startLng = sc.getLng(), startLat = sc.getLat()
    const targetLng = targetCenter[0], targetLat = targetCenter[1]
    const start = performance.now()

    function step(now) {
      const t = Math.min((now - start) / duration, 1)
      const eased = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2

      amap.setZoomAndCenter(
        startZoom + (targetZoom - startZoom) * eased,
        [startLng + (targetLng - startLng) * eased,
         startLat + (targetLat - startLat) * eased],
        true
      )

      if (t < 1) {
        requestAnimationFrame(step)
      } else {
        resolve()
      }
    }
    requestAnimationFrame(step)
  })
}

// Compute geometric center from a city's polygon bounds (not urban district center)
function computeCityCenter(cityName) {
  const features = guangxiGeo.features
  for (const f of features) {
    const name = f.properties.name
    const cn = name.endsWith('市') ? name : name + '市'
    if (cn !== cityName) continue
    const paths = featToPaths(f)
    let minLng = Infinity, maxLng = -Infinity, minLat = Infinity, maxLat = -Infinity
    paths.forEach(path => {
      path.forEach(([lng, lat]) => {
        if (lng < minLng) minLng = lng
        if (lng > maxLng) maxLng = lng
        if (lat < minLat) minLat = lat
        if (lat > maxLat) maxLat = lat
      })
    })
    if (isFinite(minLng)) return [(minLng + maxLng) / 2, (minLat + maxLat) / 2]
  }
  return null
}

// ── init ──
function waitForAmap() {
  return new Promise((resolve) => {
    if (window.AMap?.Map) { resolve(true); return }
    let n = 0; const c = () => { if (window.AMap?.Map) resolve(true); else if (++n < 50) setTimeout(c, 100); else resolve(false) }
    c()
  })
}

function initMap() {
  amap = new window.AMap.Map(mapContainerRef.value, {
    zoom: 8, center: [108.3, 23.3],
    resizeEnable: true, dragEnable: true, zoomEnable: true,
    doubleClickZoom: false, scrollWheel: true,
    mapStyle: 'amap://styles/normal'
  })
  spotInfoWindow = new window.AMap.InfoWindow({
    offset: new window.AMap.Pixel(0, -30), closeWhenClickMap: true
  })
  setupMapClick()
}

// ── POINT-IN-POLYGON: ray-casting ──
function pointInPath(lng, lat, path) {
  let inside = false
  for (let i = 0, j = path.length - 1; i < path.length; j = i++) {
    const xi = path[i][0], yi = path[i][1]
    const xj = path[j][0], yj = path[j][1]
    if ((yi > lat) !== (yj > lat) && lng < ((xj - xi) * (lat - yi)) / (yj - yi) + xi) {
      inside = !inside
    }
  }
  return inside
}

function pointInPolygon(lng, lat, poly) {
  const paths = poly._paths
  if (!paths?.length) return false
  for (const path of paths) {
    if (pointInPath(lng, lat, path)) return true
  }
  return false
}

function hitTest(pos, polys) {
  const lng = pos.lng, lat = pos.lat
  for (const poly of polys) {
    try { if (poly.contains(pos)) return poly } catch (_) {}
    if (pointInPolygon(lng, lat, poly)) return poly
  }
  return null
}

// ── CLICK: DOM click on container → containerToLngLat → hitTest ──
function setupMapClick() {
  if (!mapContainerRef.value || !amap) return
  const container = mapContainerRef.value
  const dragClickGuard = createDragClickGuard()

  const handlePointerDown = (e) => {
    dragClickGuard.pointerDown(e.clientX, e.clientY)
  }
  const handlePointerMove = (e) => {
    dragClickGuard.pointerMove(e.clientX, e.clientY)
  }
  const handlePointerCancel = () => {
    dragClickGuard.pointerCancel()
  }
  const handleClick = (e) => {
    if (dragClickGuard.shouldSuppressClick()) return

    const rect = mapContainerRef.value.getBoundingClientRect()
    const x = e.clientX - rect.left
    const y = e.clientY - rect.top
    const pos = amap.containerToLngLat([x, y])
    if (!pos) return

    if (internalLevel === 'province') {
      const hit = hitTest(pos, provincePolygons)
      if (hit) {
        console.log(`[AmapMap] click detected in: ${hit._cityName}`)
        handleCityClick(hit._cityName)
        return
      }
    }
    if (internalLevel === 'city') {
      if (districtLevel === 'city') {
        const hit = hitTest(pos, districtPolygons)
        if (hit) {
          console.log(`[AmapMap] click district: ${hit._districtName}`)
          handleDistrictClick(hit._districtName)
          return
        }
        console.log('[AmapMap] click outside city → back to province')
        handleBackToProvince()
        return
      }
      if (districtLevel === 'district') {
        const hit = hitTest(pos, districtPolygons)
        if (!hit) {
          console.log('[AmapMap] click outside district → back to city')
          handleBackToCity()
          return
        }
      }
    }
  }

  container.addEventListener('pointerdown', handlePointerDown, true)
  window.addEventListener('pointermove', handlePointerMove, true)
  window.addEventListener('pointercancel', handlePointerCancel, true)
  container.addEventListener('click', handleClick)

  removeMapClickListeners = () => {
    container.removeEventListener('pointerdown', handlePointerDown, true)
    window.removeEventListener('pointermove', handlePointerMove, true)
    window.removeEventListener('pointercancel', handlePointerCancel, true)
    container.removeEventListener('click', handleClick)
  }
}

// ── province borders (no setFitView — caller controls view) ──
function renderProvinceOutline(features, initialOpacity) {
  clearOutlines(provinceOutlines)
  const paths = computeOuterBoundary(features)
  console.log(`[AmapMap] province outline: ${paths.length} ring(s)`)
  paths.forEach(path => {
    try {
      const p = makePoly(path, { ...O, weight: 3.5, zIndex: 20 })
      if (initialOpacity !== undefined) p.setOptions({ strokeOpacity: initialOpacity })
      amap.add(p)
      provinceOutlines.push(p)
    } catch (_) {}
  })
}

function clearOutlines(list) {
  if (!amap) return
  list.forEach(p => { try { amap.remove(p) } catch (_) {} })
  list.length = 0
}

function renderCityBorders(initialOpacity) {
  clearPolys(provincePolygons)
  provincePolygons = []

  const features = guangxiGeo.features
  let total = 0

  features.forEach(f => {
    const name = f.properties.name
    const cityName = name.endsWith('市') ? name : name + '市'
    const paths = featToPaths(f)

    paths.forEach(path => {
      try {
        const poly = makePoly(path, { ...I, zIndex: 10 })
        poly._cityName = cityName
        poly._paths = paths
        if (initialOpacity !== undefined) poly.setOptions({ strokeOpacity: initialOpacity })
        amap.add(poly)
        provincePolygons.push(poly)
        total++
      } catch (err) {
        console.error(`[AmapMap] border ${cityName}:`, err)
      }
    })
  })

  console.log(`[AmapMap] ${total} city borders`)
  return total > 0
}

// ── city outline ──
function renderCityOutline(features, initialOpacity) {
  clearOutlines(districtOutlines)
  const paths = computeOuterBoundary(features)
  console.log(`[AmapMap] city outline: ${paths.length} ring(s)`)
  paths.forEach(path => {
    try {
      const p = makePoly(path, { ...O, weight: 3.5, zIndex: 20 })
      if (initialOpacity !== undefined) p.setOptions({ strokeOpacity: initialOpacity })
      amap.add(p)
      districtOutlines.push(p)
    } catch (_) {}
  })
}

// ── district borders (takes pre-loaded features, no setFitView) ──
function renderDistrictBorders(features, initialOpacity) {
  clearPolys(districtPolygons)
  districtPolygons = []
  clearOutlines(districtOutlines)

  let total = 0
  if (!features?.length) return { total: 0, features: [] }

  features.forEach(f => {
    const name = f.properties.name
    if (!name) return
    const paths = featToPaths(f)
    paths.forEach(path => {
      try {
        const poly = makePoly(path, { ...I, zIndex: 10 })
        poly._districtName = name
        poly._paths = paths
        if (initialOpacity !== undefined) poly.setOptions({ strokeOpacity: initialOpacity })
        amap.add(poly)
        districtPolygons.push(poly)
        total++
      } catch (_) {}
    })
  })
  console.log(`[AmapMap] ${total} district borders`)
  return { total, features }
}

// ── drill flow ──
async function handleCityClick(cityName) {
  if (internalLevel !== 'province') return
  console.log(`[AmapMap] drill: ${cityName}`)

  const tid = ++transitionId
  selectedCityName = cityName
  internalLevel = 'city'
  districtLevel = 'city'
  selectedDistrictName = ''
  allDistrictFeatures = []

  // Preload district GeoJSON
  const loader = cityGeoLoaders[cityName]
  let geoJson = null
  if (loader) {
    try { geoJson = (await loader()).default } catch (_) {}
  }

  if (isDestroyed || tid !== transitionId) return

  // Instant swap: clear provinces → render districts
  clearOutlines(provinceOutlines)
  clearPolys(provincePolygons)
  provincePolygons = []

  const features = geoJson?.features || []
  allDistrictFeatures = features
  renderDistrictBorders(features)
  if (features.length) renderCityOutline(features)
  clearSpotMarkers()

  // Smooth fly to city's geometric center (computed from polygon bounds)
  const center = computeCityCenter(cityName)
  if (center) {
    await smoothFlyTo(9, center, 600)
  }

  if (isDestroyed || tid !== transitionId) return

  if (props.spots?.length) renderSpotMarkers()
  emit('city-click', cityName)
}

async function handleDistrictClick(districtName) {
  if (internalLevel !== 'city' || districtLevel !== 'city') return
  console.log(`[AmapMap] drill to district: ${districtName}`)

  const tid = ++transitionId
  districtLevel = 'district'
  selectedDistrictName = districtName

  // Highlight selected polygon, remove others
  let highlightedPoly = null
  districtPolygons.forEach(poly => {
    if (poly._districtName === districtName) {
      poly.setOptions({
        fillColor: D.fill, fillOpacity: D.fillOpacity,
        strokeColor: D.color, strokeWeight: D.weight,
        strokeOpacity: D.opacity, strokeStyle: 'solid',
        strokeDasharray: undefined, zIndex: 15
      })
      highlightedPoly = poly
    } else {
      try { amap.remove(poly) } catch (_) {}
    }
  })
  districtPolygons = districtPolygons.filter(p => p._districtName === districtName)
  clearOutlines(districtOutlines)

  // Use setFitView to compute per-district zoom + center, then animate
  if (highlightedPoly) {
    const savedZoom = amap.getZoom()
    const savedCenter = amap.getCenter()
    const savedLng = savedCenter.getLng()
    const savedLat = savedCenter.getLat()

    amap.setFitView([highlightedPoly], true, [80, 80, 80, 80])
    const targetZoom = amap.getZoom()
    const fc = amap.getCenter()
    const targetCenter = [fc.getLng(), fc.getLat()]

    // Restore current view immediately (no flash), then animate to target
    amap.setZoomAndCenter(savedZoom, [savedLng, savedLat], true)
    await smoothFlyTo(targetZoom, targetCenter, 600)
  }

  if (isDestroyed || tid !== transitionId) return

  if (props.spots?.length) renderSpotMarkers()
  emit('district-click', selectedCityName, districtName)
}

function handleBackToCity() {
  if (internalLevel !== 'city' || districtLevel !== 'district') return
  console.log('[AmapMap] back to city view')

  const tid = ++transitionId
  districtLevel = 'city'
  selectedDistrictName = ''

  // Restore all district polygons
  clearPolys(districtPolygons)
  districtPolygons = []
  clearOutlines(districtOutlines)

  if (allDistrictFeatures.length) {
    renderDistrictBorders(allDistrictFeatures)
    renderCityOutline(allDistrictFeatures)
  }

  const center = computeCityCenter(selectedCityName)
  if (center) {
    smoothFlyTo(9, center, 600)
  }

  if (props.spots?.length) renderSpotMarkers()
  emit('back-to-city')
}

async function handleBackToProvince() {
  if (internalLevel === 'province') return
  console.log('[AmapMap] back to province')

  const tid = ++transitionId
  internalLevel = 'province'
  selectedCityName = ''
  districtLevel = 'city'
  selectedDistrictName = ''
  allDistrictFeatures = []
  sdkError.value = ''

  // Instant swap: clear districts → render provinces
  clearOutlines(districtOutlines)
  clearPolys(districtPolygons)
  districtPolygons = []
  clearSpotMarkers()

  const features = guangxiGeo.features
  renderCityBorders()
  renderProvinceOutline(features)

  // Smooth fly back to exact initial view
  await smoothFlyTo(initialZoom, initialCenter, 600)

  if (isDestroyed || tid !== transitionId) return

  if (props.spots?.length) renderSpotMarkers()
  emit('back-to-province')
}

// ── cleanup ──
function clearPolys(list) {
  if (!amap) return
  list.forEach(p => { try { amap.remove(p) } catch (_) {} })
  list.length = 0
}

function clearSpotMarkers() {
  if (!amap) return
  spotMarkers.forEach(m => { try { amap.remove(m) } catch (_) {} })
  spotMarkers = []
}

function renderSpotMarkers() {
  clearSpotMarkers()
  if (!amap) return
  const spots = props.spots.filter(s => s.longitude && s.latitude)
  if (!spots.length) return
  spots.forEach(spot => {
    const lng = parseFloat(spot.longitude), lat = parseFloat(spot.latitude)
    if (isNaN(lng) || isNaN(lat)) return
    let icon = null
    try {
      icon = new window.AMap.Icon({
        size: new window.AMap.Size(20, 20), imageSize: new window.AMap.Size(20, 20),
        image: 'data:image/svg+xml;base64,' + btoa(
          '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 20 20">' +
          '<circle cx="10" cy="10" r="8" fill="#ef4444" stroke="white" stroke-width="2"/>' +
          '<circle cx="10" cy="8" r="3" fill="white" opacity="0.7"/></svg>'
        )
      })
    } catch (_) { icon = null }
    const marker = new window.AMap.Marker({
      position: [lng, lat], title: spot.name,
      icon: icon || undefined, offset: new window.AMap.Pixel(-10, -10), zIndex: 100
    })
    marker.on('click', () => {
      if (!spotInfoWindow) return
      const img = getImg(spot)
      const desc = spot.description ? `<p style="margin:4px 0;font-size:12px;color:#64748b;line-height:1.4;">${spot.description.substring(0,80)}...</p>` : ''
      spotInfoWindow.setContent(`<div style="min-width:180px;max-width:260px;padding:4px;">${img}<h4 style="margin:0 0 4px;font-size:15px;color:#1e293b;font-weight:700;">${spot.name}</h4>${desc}</div>`)
      spotInfoWindow.open(amap, marker.getPosition())
    })
    amap.add(marker)
    spotMarkers.push(marker)
  })
}

function getImg(spot) {
  if (!spot.images) return ''
  let imgs = spot.images
  if (typeof imgs === 'string') { try { imgs = JSON.parse(imgs) } catch (_) { return '' } }
  if (Array.isArray(imgs) && imgs.length > 0) return `<img src="${imgs[0]}" style="width:100%;height:100px;object-fit:cover;border-radius:6px;margin-bottom:6px;" />`
  return ''
}

// ── lifecycle ──
function setupResizeObserver() {
  if (!mapContainerRef.value) return
  resizeObserver = new ResizeObserver(() => { if (amap) amap.resize() })
  resizeObserver.observe(mapContainerRef.value)
}

async function initComponent() {
  if (initTimer) { clearTimeout(initTimer); initTimer = null }
  isDestroyed = false; sdkError.value = ''; isLoading.value = true; loadingMsg.value = '正在初始化...'

  initTimer = setTimeout(() => {
    if (isLoading.value && !sdkError.value) { sdkError.value = '初始化超时，请重试'; isLoading.value = false }
  }, 12000)

  const ready = await waitForAmap()
  if (!ready) { clearTimeout(initTimer); sdkError.value = 'SDK 加载失败'; isLoading.value = false; return }

  try { initMap() } catch (err) { clearTimeout(initTimer); sdkError.value = '地图初始化失败'; isLoading.value = false; return }

  setupResizeObserver()
  loadingMsg.value = '加载行政区划...'
  await nextTick()

  const features = guangxiGeo.features
  const ok = renderCityBorders()

  if (ok) {
    // Calculate exact fit values then animate smoothly
    amap.setFitView(null, true, [60, 60, 60, 60])
    const fitZoom = amap.getZoom()
    const fc = amap.getCenter()
    initialZoom = fitZoom
    initialCenter = [fc.getLng(), fc.getLat()]

    // Reset to default center and animate to fit
    amap.setZoomAndCenter(8, [108.3, 23.3], true)
    smoothFlyTo(fitZoom, initialCenter, 600)

    setTimeout(() => {
      if (!isDestroyed && internalLevel === 'province') renderProvinceOutline(features)
    }, 600)
  }

  clearTimeout(initTimer)
  isLoading.value = false
  if (!ok) sdkError.value = '加载失败'
  if (props.spots?.length) renderSpotMarkers()
}

watch(() => props.spots, (v) => { v?.length ? renderSpotMarkers() : clearSpotMarkers() }, { deep: true })
watch(() => props.level, (v) => { if (v === 'province' && internalLevel !== 'province') handleBackToProvince() })

onMounted(async () => { await nextTick(); initComponent() })

onUnmounted(() => {
  isDestroyed = true
  if (initTimer) { clearTimeout(initTimer); initTimer = null }
  if (removeMapClickListeners) { removeMapClickListeners(); removeMapClickListeners = null }
  clearOutlines(provinceOutlines); clearOutlines(districtOutlines)
  clearPolys(provincePolygons); clearPolys(districtPolygons); clearSpotMarkers()
  if (spotInfoWindow) { try { spotInfoWindow.close() } catch (_) {}; spotInfoWindow = null }
  if (resizeObserver) { resizeObserver.disconnect(); resizeObserver = null }
  if (amap) { try { amap.destroy() } catch (_) {}; amap = null }
})

defineExpose({ resize: () => { if (amap) amap.resize() } })
</script>

<style scoped>
.amap-container { width: 100%; height: 100%; position: relative; background: #f0f2f5; }
.map-overlay {
  position: absolute; inset: 0; display: flex; flex-direction: column;
  align-items: center; justify-content: center; z-index: 200;
  background: rgba(240,242,245,0.85); backdrop-filter: blur(4px);
}
.map-error-overlay { background: rgba(15,23,42,0.7); backdrop-filter: blur(8px); }
.loading-spinner {
  width: 32px; height: 32px; border: 3px solid rgba(30,58,138,0.15);
  border-top: 3px solid #1e3a8a; border-radius: 50%; animation: spin .8s linear infinite;
  margin-bottom: 12px;
}
@keyframes spin { to { transform: rotate(360deg); } }
.map-overlay span { color: #475569; font-size: 14px; font-weight: 500; }
.error-box { text-align: center; padding: 32px; }
.error-icon {
  display: inline-flex; align-items: center; justify-content: center;
  width: 48px; height: 48px; border-radius: 50%; background: rgba(239,68,68,0.2);
  color: #ef4444; font-size: 24px; font-weight: 700; margin-bottom: 12px;
}
.error-box p { color: #e2e8f0; font-size: 14px; margin: 0 0 20px; }
.retry-btn {
  padding: 10px 28px; background: linear-gradient(135deg, #1e3a8a, #2563eb);
  color: #fff; border: none; border-radius: 8px; font-size: 14px;
  font-weight: 600; cursor: pointer; transition: all .3s ease;
}
.retry-btn:hover { transform: translateY(-1px); box-shadow: 0 4px 16px rgba(30,58,138,0.4); }
</style>
