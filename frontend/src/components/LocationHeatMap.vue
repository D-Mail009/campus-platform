<template>
  <div class="location-heat-map">
    <div class="map-header">
      <h3 class="map-title">📍 高发失物地点统计</h3>
      <div class="legend">
        <span class="legend-item">
          <span class="legend-dot" style="background: #FF6B6B;"></span>
          <span>高发区域 (&gt;10)</span>
        </span>
        <span class="legend-item">
          <span class="legend-dot" style="background: #FFA502;"></span>
          <span>中等区域 (5-10)</span>
        </span>
        <span class="legend-item">
          <span class="legend-dot" style="background: #2ED573;"></span>
          <span>低发区域 (&lt;5)</span>
        </span>
      </div>
    </div>

    <div ref="mapRef" class="map"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { loadAmapMaps } from '../utils/amapLoader'
import { CAMPUS_MAP_CENTER } from '../constants/campusMap'

const props = defineProps({
  locationStats: {
    type: Array,
    default: () => []
  },
  amapKey: {
    type: String,
    default: 'cdcb373a25739a7684aa0805046bba64'
  }
})

const mapRef = ref(null)
let mapInstance = null
let markers = []

const campusCenter = CAMPUS_MAP_CENTER

function getMarkerColor(count) {
  if (count > 10) return '#FF6B6B'
  if (count >= 5) return '#FFA502'
  return '#2ED573'
}

function getMarkerSize(count) {
  const baseSize = 30
  const maxSize = 60
  return Math.min(baseSize + count * 2, maxSize)
}

/** 将主色提亮一点，用于标记渐变上沿 */
function lightenHex(hex, ratio = 0.22) {
  const m = /^#?([0-9a-f]{6})$/i.exec(hex)
  if (!m) return hex
  const n = parseInt(m[1], 16)
  let r = (n >> 16) & 0xff
  let g = (n >> 8) & 0xff
  let b = n & 0xff
  r = Math.min(255, Math.round(r + (255 - r) * ratio))
  g = Math.min(255, Math.round(g + (255 - g) * ratio))
  b = Math.min(255, Math.round(b + (255 - b) * ratio))
  return `#${((1 << 24) + (r << 16) + (g << 8) + b).toString(16).slice(1)}`
}

/**
 * 高发地点统计标记（SVG → data URL）。
 * 注意：颜色含 # 时必须整段 encodeURIComponent，否则 # 会截断 data URL 导致裂图。
 */
function buildHeatStatMarkerDataUrl(color, count, width, uid = 0) {
  const w = Math.round(width)
  const h = Math.round(width * 1.22)
  const fs = Math.max(11, Math.round(width * 0.34))
  const top = lightenHex(color)
  const label = String(count)
  const id = `h${uid}`
  const svg = `<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 52 64" preserveAspectRatio="xMidYMid meet">
  <defs>
    <linearGradient id="pinGrad-${id}" x1="0%" y1="0%" x2="0%" y2="100%">
      <stop offset="0%" stop-color="${top}"/>
      <stop offset="100%" stop-color="${color}"/>
    </linearGradient>
    <filter id="pinSh-${id}" x="-40%" y="-40%" width="180%" height="180%">
      <feDropShadow dx="0" dy="1.5" stdDeviation="2" flood-color="#000000" flood-opacity="0.22"/>
    </filter>
  </defs>
  <ellipse cx="26" cy="58" rx="6" ry="2.5" fill="#000000" opacity="0.12"/>
  <path filter="url(#pinSh-${id})" fill="url(#pinGrad-${id})" stroke="rgba(255,255,255,0.9)" stroke-width="1.2"
    d="M26 4C15.06 4 7 12.06 7 22.5c0 9.2 8.8 20.5 19 31.5 10.2-11 19-22.3 19-31.5C45 12.06 36.94 4 26 4z"/>
  <circle cx="26" cy="22.5" r="11.5" fill="#ffffff" fill-opacity="0.97"/>
  <text x="26" y="27.5" text-anchor="middle" font-family="system-ui,-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif"
    font-size="${fs}" font-weight="700" fill="#1d1d1f">${label}</text>
  <text x="26" y="40" text-anchor="middle" font-family="system-ui,-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif"
    font-size="6.5" font-weight="600" fill="rgba(255,255,255,0.92)" letter-spacing="0.06em">失物热点</text>
</svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
}

async function initMap() {
  await nextTick()
  if (!mapRef.value) return

  try {
    await loadAmapMaps(props.amapKey)
  } catch (e) {
    console.error('LocationHeatMap: 高德地图加载失败', e)
    return
  }
  if (!mapRef.value) return

  mapInstance = new window.AMap.Map(mapRef.value, {
    center: [campusCenter.lng, campusCenter.lat],
    zoom: 16,
    mapStyle: 'amap://styles/normal',
    zoomControl: true,
    scrollWheel: true
  })

  const campusMarker = new window.AMap.Marker({
    position: [campusCenter.lng, campusCenter.lat],
    icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_r.png',
    title: '周口师范学院',
    zIndex: 60
  })
  mapInstance.add(campusMarker)

  renderMarkers()

  await nextTick()
  mapInstance?.resize()
  requestAnimationFrame(() => mapInstance?.resize())
}

function renderMarkers() {
  if (!mapInstance) return

  markers.forEach(marker => {
    mapInstance.remove(marker)
  })
  markers = []

  const withCoords = props.locationStats
    .map((stat, origIdx) => ({ stat, origIdx }))
    .filter(({ stat }) => stat.longitude && stat.latitude)

  withCoords.sort((a, b) => {
    const ca = Number(a.stat.count)
    const cb = Number(b.stat.count)
    if (ca !== cb) return ca - cb
    return a.origIdx - b.origIdx
  })

  withCoords.forEach(({ stat, origIdx }, orderIdx) => {
    const color = getMarkerColor(stat.count)
    const side = getMarkerSize(stat.count)
    const w = Math.round(side)
    const h = Math.round(side * 1.22)
    const imageUrl = buildHeatStatMarkerDataUrl(color, stat.count, side, origIdx)
    const cnt = Number(stat.count)
    const zIndex = 120 + cnt * 25 + orderIdx

    const marker = new window.AMap.Marker({
      position: [stat.longitude, stat.latitude],
      icon: new window.AMap.Icon({
        size: new window.AMap.Size(w, h),
        image: imageUrl,
        imageSize: new window.AMap.Size(w, h)
      }),
      title: `${stat.location}\n总数: ${stat.count}\n失物: ${stat.lostCount}\n拾物: ${stat.foundCount}`,
      offset: new window.AMap.Pixel(-w / 2, -h),
      zIndex
    })

      const infoWindow = new window.AMap.InfoWindow({
        content: `
          <div style="padding: 12px; min-width: 180px;">
            <h4 style="margin: 0 0 8px; font-size: 16px; color: #333;">${stat.location}</h4>
            <div style="display: flex; justify-content: space-between; font-size: 14px;">
              <span style="color: #666;">总数量:</span>
              <span style="font-weight: bold; color: #333;">${stat.count}</span>
            </div>
            <div style="display: flex; justify-content: space-between; font-size: 14px; margin-top: 4px;">
              <span style="color: #E74C3C;">失物:</span>
              <span style="color: #E74C3C;">${stat.lostCount}</span>
            </div>
            <div style="display: flex; justify-content: space-between; font-size: 14px; margin-top: 4px;">
              <span style="color: #27AE60;">拾物:</span>
              <span style="color: #27AE60;">${stat.foundCount}</span>
            </div>
          </div>
        `,
        offset: new window.AMap.Pixel(0, -h - 6)
      })

      marker.on('click', () => {
        infoWindow.open(mapInstance, marker.getPosition())
      })

      mapInstance.add(marker)
      markers.push(marker)
  })

  if (markers.length > 0 && mapInstance) {
    try {
      mapInstance.setFitView(markers, false, [56, 56, 56, 56])
    } catch (e) {
      console.warn('LocationHeatMap: setFitView failed', e)
    }
  }
}

watch(() => props.locationStats, () => {
  if (mapInstance) {
    renderMarkers()
  }
}, { deep: true })

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
})
</script>

<style scoped>
.location-heat-map {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: white;
  border-radius: 12px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.map-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-title, #1D1D1F);
}

.legend {
  display: flex;
  gap: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-secondary, #6E6E73);
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.map {
  flex: 1;
  min-height: 400px;
  border-radius: 12px;
  border: 1px solid var(--border-light, #E5E5EA);
}
</style>