<template>
  <div class="map-selector">
    <div class="map-header">
      <span class="map-label">📍 选择地点</span>
      <el-button type="text" size="small" @click="showMap = !showMap">
        {{ showMap ? '收起地图' : '展开地图' }}
      </el-button>
    </div>

    <div v-if="showMap" class="map-container">
      <div ref="mapRef" class="map"></div>
      <div class="map-tips">
        <p>
          📍 点击地图标记位置，或在下方输入框补充说明。地图点击后<strong>会固定保存该点的坐标</strong>；修改文字不会移动蓝标（仅影响展示文案）。清空输入框或点选上方快捷地点会取消地图坐标，此时再发布则按文字做地理编码。
        </p>
      </div>
    </div>

    <el-input
      v-model="location"
      placeholder="请输入详细地址，如：周口师范学院图书馆三楼"
      clearable
      @clear="clearPickedCoords"
      @blur="handleLocationBlur"
    />

    <div v-if="suggestions.length > 0" class="suggestions">
      <div
        v-for="(item, index) in suggestions"
        :key="index"
        class="suggestion-item"
        @click="selectSuggestion(item)"
      >
        <span class="suggestion-icon">📍</span>
        <span class="suggestion-text">{{ item }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { loadAmapMaps } from '../utils/amapLoader'
import { CAMPUS_MAP_CENTER } from '../constants/campusMap'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  amapKey: {
    type: String,
    default: 'cdcb373a25739a7684aa0805046bba64'
  }
})

const emit = defineEmits(['update:modelValue', 'location-change', 'coords-change'])

const showMap = ref(false)
const location = ref(props.modelValue)
const suggestions = ref([])
const mapRef = ref(null)
let mapInstance = null
let marker = null
/** 收起地图或重复展开时作废进行中的异步初始化，避免重复建图 */
let mapInitGen = 0

function clearPickedCoords() {
  emit('coords-change', null)
}

const defaultMapTipsHtml =
  '<p>📍 点击地图标记位置，或在下方输入框补充说明。地图点击后<strong>会固定保存该点的坐标</strong>；修改文字不会移动蓝标（仅影响展示文案）。清空输入框或点选上方快捷地点会取消地图坐标，此时再发布则按文字做地理编码。</p>'

const campusCenter = CAMPUS_MAP_CENTER

const campusLocations = [
  '周口师范学院图书馆',
  '周口师范学院教学楼',
  '周口师范学院食堂',
  '周口师范学院宿舍',
  '周口师范学院体育馆',
  '周口师范学院实验楼',
  '周口师范学院行政楼',
  '周口师范学院操场',
  '周口师范学院西门',
  '周口师范学院东门',
  '周口师范学院南门',
  '周口师范学院北门',
  '周口师范学院大学生活动中心',
  '周口师范学院艺术楼',
  '周口师范学院计算机学院'
]

watch(() => props.modelValue, (val) => {
  location.value = val
})

watch(location, (val) => {
  emit('update:modelValue', val)
  emit('location-change', val)
})

function handleLocationBlur() {
  if (location.value) {
    searchSuggestions(location.value)
  }
}

function searchSuggestions(keyword) {
  if (!keyword.trim()) {
    suggestions.value = []
    return
  }
  
  suggestions.value = campusLocations.filter(loc => 
    loc.includes(keyword) || keyword.includes(loc.split('周口师范学院')[1])
  ).slice(0, 5)
}

function selectSuggestion(item) {
  location.value = item
  suggestions.value = []
  clearPickedCoords()
  emit('update:modelValue', item)
  emit('location-change', item)
}

async function bootstrapMap(gen) {
  await nextTick()
  await nextTick()
  if (gen !== mapInitGen || !showMap.value || !mapRef.value) return

  try {
    await loadAmapMaps(props.amapKey)
  } catch (e) {
    console.error('MapSelector: 高德地图加载失败', e)
    return
  }
  if (gen !== mapInitGen || !showMap.value || !mapRef.value) return

  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  marker = null

  mapInstance = new window.AMap.Map(mapRef.value, {
    center: [campusCenter.lng, campusCenter.lat],
    zoom: 17,
    mapStyle: 'amap://styles/normal'
  })

  mapInstance.on('click', (e) => {
    const lnglat = e.lnglat

    emit('coords-change', {
      latitude: lnglat.lat,
      longitude: lnglat.lng
    })

    if (marker) {
      mapInstance.remove(marker)
    }

    marker = new window.AMap.Marker({
      position: lnglat,
      icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png',
      offset: new window.AMap.Pixel(-13, -30)
    })
    mapInstance.add(marker)

    window.AMap.plugin('AMap.Geocoder', () => {
      const geocoder = new window.AMap.Geocoder({
        radius: 1000,
        extensions: 'all'
      })

      geocoder.getAddress(lnglat, (status, result) => {
        if (status === 'complete' && result.regeocode) {
          const address = result.regeocode.formattedAddress
          console.log('MapSelector: 获取到地址:', address)
          location.value = address
          emit('update:modelValue', address)
          emit('location-change', address)
          const tipsEl = document.querySelector('.map-tips')
          if (tipsEl) {
            tipsEl.innerHTML = `<p>✅ 已获取地址：${address}</p>`
            setTimeout(() => {
              tipsEl.innerHTML = defaultMapTipsHtml
            }, 3000)
          }
        } else {
          console.log('MapSelector: 地址获取失败:', status, result)
          const tipsEl = document.querySelector('.map-tips')
          if (tipsEl) {
            tipsEl.innerHTML = '<p>❌ 地址获取失败，请手动输入地址</p>'
            setTimeout(() => {
              tipsEl.innerHTML = defaultMapTipsHtml
            }, 3000)
          }
        }
      })
    })
  })

  const campusMarker = new window.AMap.Marker({
    position: [campusCenter.lng, campusCenter.lat],
    icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_r.png',
    title: '周口师范学院'
  })
  mapInstance.add(campusMarker)

  campusLocations.slice(0, 10).forEach((loc) => {
    window.AMap.plugin('AMap.Geocoder', () => {
      const geocoder = new window.AMap.Geocoder()
      geocoder.getLocation(loc, (status, result) => {
        if (gen !== mapInitGen || !mapInstance) return
        if (status === 'complete' && result.geocodes && result.geocodes.length > 0) {
          const locResult = result.geocodes[0]
          const pointMarker = new window.AMap.Marker({
            position: [locResult.location.lng, locResult.location.lat],
            icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_g.png',
            title: loc
          })
          mapInstance.add(pointMarker)
        }
      })
    })
  })

  await nextTick()
  mapInstance?.resize()
  requestAnimationFrame(() => mapInstance?.resize())
}

function destroyMap() {
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  marker = null
}

watch(showMap, (val) => {
  if (!val) {
    mapInitGen++
    destroyMap()
    return
  }
  const gen = ++mapInitGen
  bootstrapMap(gen)
})

onMounted(() => {
  if (showMap.value) {
    const gen = ++mapInitGen
    bootstrapMap(gen)
  }
})

onUnmounted(() => {
  destroyMap()
})
</script>

<style scoped>
.map-selector {
  width: 100%;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.map-label {
  font-weight: 500;
  color: var(--text-primary, #1D1D1F);
}

.map-container {
  margin-bottom: 12px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--border-light, #E5E5EA);
}

.map {
  width: 100%;
  height: 300px;
}

.map-tips {
  padding: 12px;
  background: var(--surface-secondary, #f5f5f7);
  font-size: 13px;
  color: var(--text-secondary, #6E6E73);
}

.map-tips p {
  margin: 0;
}

.suggestions {
  margin-top: 8px;
  border: 1px solid var(--border-light, #E5E5EA);
  border-radius: 8px;
  overflow: hidden;
}

.suggestion-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.suggestion-item:hover {
  background-color: var(--surface-secondary, #f5f5f7);
}

.suggestion-icon {
  margin-right: 8px;
}

.suggestion-text {
  font-size: 14px;
  color: var(--text-primary, #1D1D1F);
}
</style>