<template>
  <div class="map-marker">
    <div v-if="hasCoords" ref="mapRef" class="map"></div>
    <div v-else class="no-location">
      <span class="no-location-icon">📍</span>
      <span class="no-location-text">暂无位置信息</span>
    </div>
    <div v-if="hasCoords" class="location-info">
      <span class="location-label">📍 {{ location }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed, nextTick } from 'vue'
import { loadAmapMaps } from '../utils/amapLoader'

const props = defineProps({
  latitude: {
    type: [Number, String],
    default: null
  },
  longitude: {
    type: [Number, String],
    default: null
  },
  location: {
    type: String,
    default: ''
  },
  amapKey: {
    type: String,
    default: 'cdcb373a25739a7684aa0805046bba64'
  }
})

const hasCoords = computed(() => {
  const lat = Number(props.latitude)
  const lng = Number(props.longitude)
  return Number.isFinite(lat) && Number.isFinite(lng)
})

function parseCoord(v) {
  const n = typeof v === 'number' ? v : parseFloat(String(v))
  return Number.isFinite(n) ? n : NaN
}

const mapRef = ref(null)
let mapInstance = null
let marker = null
let mapInitGen = 0

async function initMap() {
  const lat = parseCoord(props.latitude)
  const lng = parseCoord(props.longitude)
  if (!Number.isFinite(lat) || !Number.isFinite(lng)) return

  const gen = ++mapInitGen
  await nextTick()
  if (gen !== mapInitGen || !hasCoords.value || !mapRef.value) return

  try {
    await loadAmapMaps(props.amapKey)
  } catch (e) {
    console.error('MapMarker: 高德地图加载失败', e)
    return
  }
  if (gen !== mapInitGen || !hasCoords.value || !mapRef.value) return

  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  marker = null

  mapInstance = new window.AMap.Map(mapRef.value, {
    center: [lng, lat],
    zoom: 18,
    mapStyle: 'amap://styles/normal',
    zoomControl: true,
    scrollWheel: true
  })

  marker = new window.AMap.Marker({
    position: [lng, lat],
    icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png',
    offset: new window.AMap.Pixel(-13, -30),
    title: props.location
  })
  mapInstance.add(marker)

  const infoWindow = new window.AMap.InfoWindow({
    content: `<div style="padding: 10px;">
        <strong>${props.location}</strong>
      </div>`,
    offset: new window.AMap.Pixel(0, -30)
  })

  marker.on('click', () => {
    infoWindow.open(mapInstance, marker.getPosition())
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

watch([() => props.latitude, () => props.longitude], () => {
  if (hasCoords.value) {
    initMap()
  } else {
    mapInitGen++
    destroyMap()
  }
})

onMounted(() => {
  if (hasCoords.value) {
    initMap()
  }
})

onUnmounted(() => {
  mapInitGen++
  destroyMap()
})
</script>

<style scoped>
.map-marker {
  width: 100%;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--border-light, #E5E5EA);
}

.map {
  width: 100%;
  height: 200px;
}

.no-location {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  background: var(--surface-secondary, #f5f5f7);
}

.no-location-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.no-location-text {
  color: var(--text-secondary, #6E6E73);
  font-size: 14px;
}

.location-info {
  padding: 12px;
  background: white;
  border-top: 1px solid var(--border-light, #E5E5EA);
}

.location-label {
  font-size: 14px;
  color: var(--text-primary, #1D1D1F);
}
</style>