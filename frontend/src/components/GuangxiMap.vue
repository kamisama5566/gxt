<template>
  <div ref="mapRef" class="map-container"></div>
</template>

<script setup>
import { ref, onMounted, watch, defineProps, defineEmits, nextTick } from 'vue'
import * as echarts from 'echarts'

import guangxiGeo from '../GuangxiMap/guangxi.json'
import guilinCountyGeo from '../GuangxiMap/guilin.json'
import liuzhouCountyGeo from '../GuangxiMap/liuzhou.json'

const props = defineProps({
  level: String,
  currentCity: String,
  spots: Array
})
const emit = defineEmits(['city-click', 'back-to-province', 'back-to-city'])

const mapRef = ref(null)
let chartInstance = null
let animationFrameId = null
let animationStartTime = 0
let shouldStopAnimation = false
let isAnimating = false

let internalLevel = 'province'
let selectedCity = null
let selectedCounty = null

// 城市到县级数据的映射
const cityToCountyMap = {
  '桂林市': {
    geo: guilinCountyGeo,
    name: 'guilin'
  },
  '柳州市': {
    geo: liuzhouCountyGeo,
    name: 'liuzhou'
  }
}

let defaultCenter = [108.3, 22.8]
let defaultZoom = 1

if (guangxiGeo.features) {
  let minLon = Infinity, maxLon = -Infinity
  let minLat = Infinity, maxLat = -Infinity

  guangxiGeo.features.forEach(feature => {
    const coordinates = feature.geometry.coordinates

    const traverseCoords = (coords) => {
      if (typeof coords[0] === 'number') {
        const [lon, lat] = coords
        minLon = Math.min(minLon, lon)
        maxLon = Math.max(maxLon, lon)
        minLat = Math.min(minLat, lat)
        maxLat = Math.max(maxLat, lat)
      } else {
        coords.forEach(traverseCoords)
      }
    }

    traverseCoords(coordinates)
  })

  defaultCenter = [
    (minLon + maxLon) / 2,
    (minLat + maxLat) / 2
  ]

  defaultCenter[0] += 0.5
  defaultCenter[1] += 0.3
}

let savedViewState = {
  province: { center: [...defaultCenter], zoom: defaultZoom },
  city: { center: [...defaultCenter], zoom: 1 },
  county: { center: [...defaultCenter], zoom: 1 }
}

const cityCenters = {}
const cityZoomLevels = {}

if (guangxiGeo.features) {
  let minArea = Infinity
  let maxArea = -Infinity
  const cityAreas = []

  guangxiGeo.features.forEach(feature => {
    const name = feature.properties.name
    const coordinates = feature.geometry.coordinates

    let minLon = Infinity, maxLon = -Infinity
    let minLat = Infinity, maxLat = -Infinity

    const traverseCoords = (coords) => {
      if (typeof coords[0] === 'number') {
        const [lon, lat] = coords
        minLon = Math.min(minLon, lon)
        maxLon = Math.max(maxLon, lon)
        minLat = Math.min(minLat, lat)
        maxLat = Math.max(maxLat, lat)
      } else {
        coords.forEach(traverseCoords)
      }
    }

    traverseCoords(coordinates)

    const area = (maxLon - minLon) * (maxLat - minLat)
    cityAreas.push({ name, area })

    cityCenters[name] = [
      (minLon + maxLon) / 2,
      (minLat + maxLat) / 2
    ]

    if (area < minArea) minArea = area
    if (area > maxArea) maxArea = area
  })

  const minZoom = 2.2
  const maxZoom = 3.8

  cityAreas.forEach(({ name, area }) => {
    const ratio = (area - minArea) / (maxArea - minArea)
    cityZoomLevels[name] = maxZoom - (ratio * (maxZoom - minZoom))
  })
}

const getCurrentViewState = () => {
  const option = chartInstance.getOption()
  const geo = option.geo[0]
  return {
    center: geo.center || [...defaultCenter],
    zoom: geo.zoom || defaultZoom
  }
}

const updateMapStyles = (fadeProgress = 1) => {
  if (!chartInstance) return

  // 省级：不处理，由点击事件直接控制 regions
  if (internalLevel === 'province' || !selectedCity) {
    return
  }

  // 市级和县级：通过点击事件已经设置了 regions，这里不需要额外处理
}

const handleBackToCity = () => {
  stopCurrentAnimation()
  internalLevel = 'city'
  selectedCounty = null

  // 如果当前城市有县级数据，显示县区边界
  if (selectedCity && cityToCountyMap[selectedCity]) {
    const countyGeo = cityToCountyMap[selectedCity].geo
    const countyRegions = countyGeo.features.map(feature => ({
      name: feature.properties.name,
      itemStyle: {
        areaColor: 'rgba(142, 202, 230, 0.85)',
        borderColor: '#fff',
        borderWidth: 2
      },
      emphasis: {
        itemStyle: {
          areaColor: '#ffb703'
        }
      },
      label: {
        show: true,
        color: '#1e3a8a',
        fontSize: 10
      }
    }))

    chartInstance.setOption({
      geo: {
        regions: countyRegions
      }
    })
  }

  const cityCenter = cityCenters[selectedCity]
  const cityZoom = cityZoomLevels[selectedCity] || 2.8

  if (cityCenter) {
    isAnimating = true
    smoothZoom(cityCenter, cityZoom, 600, () => {
      isAnimating = false
      emit('back-to-city')
    })
  }
}

const handleBackToProvince = () => {
  stopCurrentAnimation()

  // 如果在县级，先返回市级
  if (internalLevel === 'county') {
    handleBackToCity()
    return
  }

  // 如果在市级，执行完整的逆向动画
  if (internalLevel === 'city' && selectedCity) {
    isAnimating = true
    const center = cityCenters[selectedCity]
    const currentZoom = cityZoomLevels[selectedCity] || 2.8

    // 保存当前的省级视图状态（防止被重置）
    const targetCenter = savedViewState.province.center || [...defaultCenter]
    const targetZoom = savedViewState.province.zoom || defaultZoom

    // 阶段1：淡出县级地图
    const countyGeo = cityToCountyMap[selectedCity]?.geo
    if (countyGeo) {
      const fadeOutStartTime = Date.now()
      const fadeOutDuration = 300

      const fadeOutAnimate = () => {
        const elapsed = Date.now() - fadeOutStartTime
        const progress = Math.min(elapsed / fadeOutDuration, 1)

        const easeProgress = progress < 0.5
            ? 2 * progress * progress
            : 1 - Math.pow(-2 * progress + 2, 2) / 2

        const updatedRegions = countyGeo.features.map(feature => ({
          name: feature.properties.name,
          itemStyle: {
            areaColor: `rgba(142, 202, 230, ${0.85 * (1 - easeProgress)})`,
            borderColor: `rgba(255, 255, 255, ${1 - easeProgress})`,
            borderWidth: 1.5
          },
          label: {
            show: true,
            color: `rgba(30, 58, 138, ${1 - easeProgress})`,
            fontSize: 10
          }
        }))

        chartInstance.setOption({
          geo: {
            regions: updatedRegions
          }
        })

        if (progress < 1) {
          requestAnimationFrame(fadeOutAnimate)
        } else {
          // 阶段2：切换回省级地图，但保持其他城市为透明状态
          const initialRegions = guangxiGeo.features.map(feature => {
            const cityName = feature.properties.name
            const isSelected = cityName === selectedCity

            return {
              name: cityName,
              itemStyle: {
                areaColor: isSelected ? '#8ecae6' : 'rgba(142, 202, 230, 0)',
                borderColor: isSelected ? '#fff' : 'rgba(255, 255, 255, 0)',
                borderWidth: isSelected ? 2 : 1.5
              },
              label: {
                show: true,
                color: isSelected ? '#1e3a8a' : 'rgba(30, 58, 138, 0)',
                fontSize: isSelected ? 13 : 11
              }
            }
          })

          chartInstance.setOption({
            geo: {
              map: 'guangxi',
              center: center,
              zoom: currentZoom,
              regions: initialRegions,
              animation: false
            }
          })

          // 阶段3：边缩小边让其他城市显现（放大动画的逆过程）
          const zoomInStartTime = Date.now()
          const zoomInDuration = 600

          const zoomInAnimate = () => {
            const elapsed = Date.now() - zoomInStartTime
            const progress = Math.min(elapsed / zoomInDuration, 1)

            const easeProgress = progress < 0.5
                ? 2 * progress * progress
                : 1 - Math.pow(-2 * progress + 2, 2) / 2

            // 计算当前的缩放级别（从市级zoom平滑过渡到省级zoom）
            const currentZoomLevel = currentZoom + (targetZoom - currentZoom) * easeProgress

            // 计算当前的中心点（从城市中心平滑过渡到省级中心）
            const currentCenter = [
              center[0] + (targetCenter[0] - center[0]) * easeProgress,
              center[1] + (targetCenter[1] - center[1]) * easeProgress
            ]

            // 更新所有城市的透明度：其他城市逐渐显现（从完全透明到完全不透明）
            const updatedRegions = guangxiGeo.features.map(feature => {
              const cityName = feature.properties.name
              const isSelected = cityName === selectedCity

              return {
                name: cityName,
                itemStyle: {
                  areaColor: isSelected
                      ? '#8ecae6'
                      : `rgba(142, 202, 230, ${easeProgress})`,
                  borderColor: isSelected ? '#fff' : `rgba(255, 255, 255, ${easeProgress * 0.8})`,
                  borderWidth: isSelected ? 2 : 1.5
                },
                emphasis: {
                  itemStyle: {
                    areaColor: isSelected ? '#ffb703' : `rgba(142, 202, 230, ${easeProgress})`
                  }
                },
                label: {
                  show: true,
                  color: isSelected
                      ? '#1e3a8a'
                      : `rgba(30, 58, 138, ${easeProgress})`,
                  fontSize: isSelected ? 13 : 11
                }
              }
            })

            chartInstance.setOption({
              geo: {
                regions: updatedRegions,
                center: currentCenter,
                zoom: currentZoomLevel
              }
            })

            if (progress < 1) {
              requestAnimationFrame(zoomInAnimate)
            } else {
              // 动画完成，清理状态
              internalLevel = 'province'
              selectedCity = null
              isAnimating = false

              // 清除所有自定义样式，恢复默认
              chartInstance.setOption({
                geo: {
                  regions: []
                }
              })

              emit('back-to-province')
            }
          }

          requestAnimationFrame(zoomInAnimate)
        }
      }

      requestAnimationFrame(fadeOutAnimate)
    } else {
      // 没有县级数据，直接返回（也要有动画）
      const initialRegions = guangxiGeo.features.map(feature => {
        const cityName = feature.properties.name
        const isSelected = cityName === selectedCity

        return {
          name: cityName,
          itemStyle: {
            areaColor: isSelected ? '#8ecae6' : 'rgba(142, 202, 230, 0)',
            borderColor: isSelected ? '#fff' : 'rgba(255, 255, 255, 0)',
            borderWidth: isSelected ? 2 : 1.5
          },
          label: {
            show: true,
            color: isSelected ? '#1e3a8a' : 'rgba(30, 58, 138, 0)',
            fontSize: isSelected ? 13 : 11
          }
        }
      })

      chartInstance.setOption({
        geo: {
          map: 'guangxi',
          center: center,
          zoom: currentZoom,
          regions: initialRegions,
          animation: false
        }
      })

      // 执行相同的淡入动画
      const zoomInStartTime = Date.now()
      const zoomInDuration = 600

      const zoomInAnimate = () => {
        const elapsed = Date.now() - zoomInStartTime
        const progress = Math.min(elapsed / zoomInDuration, 1)

        const easeProgress = progress < 0.5
            ? 2 * progress * progress
            : 1 - Math.pow(-2 * progress + 2, 2) / 2

        const currentZoomLevel = currentZoom + (targetZoom - currentZoom) * easeProgress
        const currentCenter = [
          center[0] + (targetCenter[0] - center[0]) * easeProgress,
          center[1] + (targetCenter[1] - center[1]) * easeProgress
        ]

        const updatedRegions = guangxiGeo.features.map(feature => {
          const cityName = feature.properties.name
          const isSelected = cityName === selectedCity

          return {
            name: cityName,
            itemStyle: {
              areaColor: isSelected ? '#8ecae6' : `rgba(142, 202, 230, ${easeProgress})`,
              borderColor: isSelected ? '#fff' : `rgba(255, 255, 255, ${easeProgress * 0.8})`,
              borderWidth: isSelected ? 2 : 1.5
            },
            label: {
              show: true,
              color: isSelected ? '#1e3a8a' : `rgba(30, 58, 138, ${easeProgress})`,
              fontSize: isSelected ? 13 : 11
            }
          }
        })

        chartInstance.setOption({
          geo: {
            regions: updatedRegions,
            center: currentCenter,
            zoom: currentZoomLevel
          }
        })

        if (progress < 1) {
          requestAnimationFrame(zoomInAnimate)
        } else {
          internalLevel = 'province'
          selectedCity = null
          isAnimating = false

          chartInstance.setOption({
            geo: {
              regions: []
            }
          })

          emit('back-to-province')
        }
      }

      requestAnimationFrame(zoomInAnimate)
    }
    return
  }

  internalLevel = 'province'
  selectedCity = null

  // 清除所有 regions 样式，恢复省级默认状态
  chartInstance.setOption({
    geo: {
      regions: []
    }
  })

  isAnimating = true
  smoothZoom(savedViewState.province.center, savedViewState.province.zoom, 600, () => {
    isAnimating = false
    emit('back-to-province')
  })
}

const stopCurrentAnimation = () => {
  shouldStopAnimation = true
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
    animationFrameId = null
  }
  isAnimating = false
}

const initMap = () => {
  if (!mapRef.value) return

  try {
    echarts.registerMap('guangxi', guangxiGeo)

    // 预注册县级地图 - 使用英文名（guilin, liuzhou）
    Object.entries(cityToCountyMap).forEach(([cityName, data]) => {
      echarts.registerMap(data.name, data.geo)
    })

    chartInstance = echarts.init(mapRef.value, null, {
      renderer: 'canvas'
    })

    chartInstance.setOption({
      geo: {
        map: 'guangxi',
        roam: true,
        center: [...defaultCenter],
        zoom: defaultZoom,
        layoutCenter: ['50%', '50%'],
        layoutSize: '90%',
        label: {
          show: true,
          color: '#1e3a8a',
          fontSize: 11,
          fontWeight: '600'
        },
        itemStyle: {
          areaColor: '#8ecae6',
          borderColor: '#fff',
          borderWidth: 1.5,
          shadowColor: 'rgba(0, 0, 0, 0.2)',
          shadowBlur: 15,
          shadowOffsetY: 8
        },
        emphasis: {
          itemStyle: {
            areaColor: '#ffb703',
            borderWidth: 2.5,
            shadowBlur: 25
          },
          label: {
            show: true,
            fontSize: 13,
            fontWeight: 'bold',
            color: '#fff'
          }
        },
        animation: false
      }
    })

    setTimeout(() => {
      chartInstance.resize()
      chartInstance.setOption({
        geo: {
          center: [...defaultCenter],
          zoom: defaultZoom
        }
      })
    }, 100)

    chartInstance.on('georoam', (params) => {
      if (internalLevel === 'province') {
        const state = getCurrentViewState()
        savedViewState.province.center = state.center
        savedViewState.province.zoom = state.zoom
      } else if (internalLevel === 'city') {
        const state = getCurrentViewState()
        savedViewState.city.center = state.center
        savedViewState.city.zoom = state.zoom
      } else if (internalLevel === 'county') {
        const state = getCurrentViewState()
        savedViewState.county.center = state.center
        savedViewState.county.zoom = state.zoom
      }
    })

    chartInstance.on('click', (params) => {
      const clickedName = params.name

      if (isAnimating) {
        handleBackToProvince()
        return
      }

      // 省级：点击城市放大到市级
      if (params.seriesType !== 'scatter' && internalLevel === 'province') {
        if (clickedName) {
          internalLevel = 'city'
          selectedCity = clickedName

          savedViewState.province = getCurrentViewState()
          const center = cityCenters[clickedName]
          const targetZoom = cityZoomLevels[clickedName] || 2.8

          if (center) {
            isAnimating = true

            // 阶段1：同时执行淡出动画和缩放动画
            const animationStartTime = Date.now()
            const fadeDuration = 600

            const animate = () => {
              const elapsed = Date.now() - animationStartTime
              const progress = Math.min(elapsed / fadeDuration, 1)

              const easeProgress = progress < 0.5
                  ? 2 * progress * progress
                  : 1 - Math.pow(-2 * progress + 2, 2) / 2

              // 计算当前的缩放级别（从当前zoom平滑过渡到targetZoom）
              const currentState = getCurrentViewState()
              const currentZoom = currentState.zoom + (targetZoom - currentState.zoom) * easeProgress

              // 计算当前的中心点（从当前位置平滑过渡到目标位置）
              const currentCenter = [
                currentState.center[0] + (center[0] - currentState.center[0]) * easeProgress,
                currentState.center[1] + (center[1] - currentState.center[1]) * easeProgress
              ]

              // 更新所有城市的透明度：被点击的城市保持不透明，其他城市逐渐变浅消失
              const updatedRegions = guangxiGeo.features.map(feature => {
                const cityName = feature.properties.name
                const isSelected = cityName === clickedName

                return {
                  name: cityName,
                  itemStyle: {
                    areaColor: isSelected
                        ? '#8ecae6'
                        : `rgba(142, 202, 230, ${1 - easeProgress})`,
                    borderColor: isSelected ? '#fff' : `rgba(255, 255, 255, ${1 - easeProgress * 0.8})`,
                    borderWidth: isSelected ? 2 : 1.5
                  },
                  emphasis: {
                    itemStyle: {
                      areaColor: isSelected ? '#ffb703' : `rgba(142, 202, 230, ${1 - easeProgress})`
                    }
                  },
                  label: {
                    show: !isSelected || easeProgress < 0.8,
                    color: isSelected
                        ? '#1e3a8a'
                        : `rgba(30, 58, 138, ${1 - easeProgress})`,
                    fontSize: isSelected ? 13 : 11
                  }
                }
              })

              chartInstance.setOption({
                geo: {
                  regions: updatedRegions,
                  center: currentCenter,
                  zoom: currentZoom
                }
              })

              if (progress < 1) {
                requestAnimationFrame(animate)
              } else {
                // 阶段2：动画完成后，切换地图并显示县区边界
                if (cityToCountyMap[clickedName]) {
                  const countyGeo = cityToCountyMap[clickedName].geo

                  // 切换到县级地图，初始不显示分界线
                  chartInstance.setOption({
                    geo: {
                      map: cityToCountyMap[clickedName].name,
                      center: center,
                      zoom: 1.2,
                      animation: false
                    }
                  })

                  // 淡入显示县级分界线
                  const fadeInStartTime = Date.now()
                  const fadeInDuration = 500

                  const fadeInAnimate = () => {
                    const elapsed = Date.now() - fadeInStartTime
                    const progress = Math.min(elapsed / fadeInDuration, 1)

                    const easeProgress = progress < 0.5
                        ? 2 * progress * progress
                        : 1 - Math.pow(-2 * progress + 2, 2) / 2

                    const updatedRegions = countyGeo.features.map(feature => ({
                      name: feature.properties.name,
                      itemStyle: {
                        areaColor: `rgba(142, 202, 230, ${0.15 + easeProgress * 0.7})`,
                        borderColor: '#fff',
                        borderWidth: 1.5
                      },
                      label: {
                        show: true,
                        color: `rgba(30, 58, 138, ${easeProgress})`,
                        fontSize: 10
                      }
                    }))

                    chartInstance.setOption({
                      geo: {
                        regions: updatedRegions
                      }
                    })

                    if (progress < 1) {
                      requestAnimationFrame(fadeInAnimate)
                    } else {
                      isAnimating = false
                      emit('city-click', clickedName)
                    }
                  }

                  requestAnimationFrame(fadeInAnimate)
                } else {
                  isAnimating = false
                  updateMapStyles(1)
                  emit('city-click', clickedName)
                }
              }
            }

            requestAnimationFrame(animate)
          }
        }
      }
      // 市级或县级：点击任何区域都返回省级
      else if (internalLevel === 'city' || internalLevel === 'county') {
        console.log('🔍 检测到市级/县级点击 - name:', JSON.stringify(clickedName), 'seriesType:', params.seriesType, 'internalLevel:', internalLevel)

        // 无论点击什么，都返回省级
        handleBackToProvince()
      }
    })

    const handleMouseDown = (e) => {
      if (!isAnimating) return

      const rect = mapRef.value.getBoundingClientRect()
      const x = e.clientX - rect.left
      const y = e.clientY - rect.top

      const pointInGeo = chartInstance.convertFromPixel('geo', [x, y])

      if (pointInGeo) {
        e.preventDefault()
        e.stopPropagation()
        handleBackToProvince()
      }
    }

    mapRef.value.addEventListener('mousedown', handleMouseDown, true)

    window.addEventListener('resize', handleResize)
  } catch (error) {
    console.error('地图初始化失败:', error)
  }
}

onMounted(async () => {
  await nextTick()
  setTimeout(() => {
    initMap()
  }, 50)
})

watch(() => props.spots, () => {
  if (chartInstance) {
    updateScatter()
  }
}, { deep: true })

const smoothZoom = (targetCenter, targetZoom, duration, onComplete, isReverse = false) => {
  shouldStopAnimation = false

  const currentState = getCurrentViewState()
  const startCenter = [...currentState.center]
  const startZoom = currentState.zoom
  animationStartTime = Date.now()

  const animate = () => {
    if (shouldStopAnimation) {
      shouldStopAnimation = false
      return
    }

    const elapsed = Date.now() - animationStartTime
    const progress = Math.min(elapsed / duration, 1)

    const easeProgress = progress < 0.5
        ? 2 * progress * progress
        : 1 - Math.pow(-2 * progress + 2, 2) / 2

    const currentCenter = [
      startCenter[0] + (targetCenter[0] - startCenter[0]) * easeProgress,
      startCenter[1] + (targetCenter[1] - startCenter[1]) * easeProgress
    ]
    const currentZoom = startZoom + (targetZoom - startZoom) * easeProgress

    chartInstance.setOption({
      geo: {
        center: currentCenter,
        zoom: currentZoom
      }
    })

    if (progress < 1) {
      animationFrameId = requestAnimationFrame(animate)
    } else {
      animationFrameId = null
      if (onComplete) onComplete(progress)
    }
  }

  animationFrameId = requestAnimationFrame(animate)
}

const updateScatter = () => {
  const scatterData = props.spots?.filter(s => s.longitude && s.latitude)
      .map(s => ({
        name: s.name,
        value: [parseFloat(s.longitude), parseFloat(s.latitude)]
      })) || []

  chartInstance.setOption({
    series: scatterData.length > 0 ? [{
      type: 'scatter',
      coordinateSystem: 'geo',
      data: scatterData,
      symbolSize: 14,
      symbol: 'circle',
      label: {
        show: true,
        formatter: '{b}',
        position: 'right',
        fontSize: 12,
        color: '#e2e8f0',
        fontWeight: '600',
        backgroundColor: 'rgba(15, 23, 42, 0.8)',
        padding: [4, 8],
        borderRadius: 6,
        borderColor: 'rgba(255, 255, 255, 0.2)',
        borderWidth: 1
      },
      itemStyle: {
        color: {
          type: 'radial',
          x: 0.5,
          y: 0.5,
          r: 0.5,
          colorStops: [
            { offset: 0, color: '#ff6b6b' },
            { offset: 0.5, color: '#f5576c' },
            { offset: 1, color: 'rgba(245, 87, 108, 0.3)' }
          ]
        },
        shadowBlur: 12,
        shadowColor: 'rgba(255, 107, 107, 0.6)'
      }
    }] : []
  })
}

const handleResize = () => {
  chartInstance?.resize()
}

defineExpose({ resize: handleResize })
</script>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
  position: relative;
  background: linear-gradient(180deg, #fafbfc 0%, #f0f2f5 50%, #e8eaed 100%);
}
</style>
