<template>
  <div class="hotspot-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>失物热点统计</h2>
          <div class="header-controls">
            <el-radio-group v-model="viewType" @change="handleViewTypeChange" size="small">
              <el-radio-button label="all">全部热点</el-radio-button>
              <el-radio-button label="mine" :disabled="!isLoggedIn">我的热点</el-radio-button>
            </el-radio-group>
            <el-select v-model="days" @change="fetchHotspots" size="small">
              <el-option label="7天" value="7" />
              <el-option label="30天" value="30" />
              <el-option label="90天" value="90" />
            </el-select>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="hotspot-content">
        <el-alert
          v-if="viewType === 'mine'"
          title="这是您自己发布的失物热点统计"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 16px;"
        />
        <el-empty v-if="!loading && hotspots.length === 0" :description="viewType === 'mine' ? '您还没有发布过失物信息' : '暂无数据'" />

        <div v-else class="hotspot-list">
          <el-card
            v-for="(hotspot, index) in hotspots"
            :key="index"
            shadow="hover"
            class="hotspot-card"
            :class="getRiskClass(hotspot.riskLevel)"
          >
            <div class="hotspot-header">
              <h3 class="hotspot-title">{{ index + 1 }}. {{ hotspot.location }}</h3>
              <el-tag :type="getRiskTagType(hotspot.riskLevel)">
                {{ getRiskLevelText(hotspot.riskLevel) }}
              </el-tag>
            </div>
            <div class="hotspot-stats">
              <div class="stat-item">
                <span class="stat-label">丢失数量</span>
                <span class="stat-value">{{ hotspot.count }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">风险等级</span>
                <span class="stat-value">{{ hotspot.riskLevel }}%</span>
              </div>
            </div>
            <div class="hotspot-progress">
              <el-progress 
                :percentage="hotspot.riskLevel" 
                :color="getRiskColor(hotspot.riskLevel)"
                :stroke-width="8"
              />
            </div>
          </el-card>
        </div>

        <div class="risk-section" v-if="!loading && riskData && riskData.highRiskCategories && riskData.highRiskCategories.length > 0">
          <h3>📊 失物类型风险等级</h3>
          <div class="risk-list">
            <div 
              v-for="(item, index) in riskData.highRiskCategories" 
              :key="index" 
              class="risk-item"
            >
              <div class="risk-rank">{{ index + 1 }}</div>
              <div class="risk-info">
                <span class="risk-category">{{ item.category }}</span>
                <span class="risk-count">丢失 {{ item.count }} 件</span>
              </div>
              <el-tag :type="getItemRiskTagType(item.riskLevel)">
                {{ getItemRiskLevelText(item.riskLevel) }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="time-distribution-section" v-if="!loading && timeDistribution.length > 0">
          <h3>时间分布分析</h3>
          <div class="time-chart">
            <div class="chart-y-axis">
              <span v-for="label in yAxisLabels" :key="label" class="y-label">{{ label }}</span>
            </div>
            <div class="chart-content">
              <div class="chart-grid">
                <div v-for="i in 5" :key="i" class="grid-line"></div>
              </div>
              <svg class="chart-svg" viewBox="0 0 100 100" preserveAspectRatio="none">
                <defs>
                  <linearGradient id="areaGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" stop-color="rgba(245, 158, 11, 0.3)" />
                    <stop offset="100%" stop-color="rgba(245, 158, 11, 0.05)" />
                  </linearGradient>
                </defs>
                <path :d="areaPath" fill="url(#areaGradient)" />
                <path :d="linePath" fill="none" stroke="#F59E0B" stroke-width="1" />
              </svg>
              <div class="chart-points">
                <div
                  v-for="(item, index) in timeDistribution"
                  :key="item.hour !== undefined ? item.hour : item.date"
                  class="point-item"
                  :style="{ left: getPointX(index) + '%' }"
                >
                  <ElTooltip :content="`${item.hour !== undefined ? item.hour + ':00' : item.date} - ${item.count}件失物`" placement="top">
                    <div
                      class="point-dot"
                      :style="{ bottom: getBarHeight(item.count) + '%' }"
                    ></div>
                  </ElTooltip>
                  <span class="point-label">{{ item.hour !== undefined ? item.hour + ':00' : item.date }}</span>
                </div>
              </div>
            </div>
          </div>
          <div class="chart-legend">
            <span class="legend-item">
              <span class="legend-color"></span>失物数量
            </span>
          </div>
        </div>
      </div>

      <div class="back-link">
        <router-link to="/">
          <el-button text type="primary">返回首页</el-button>
        </router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch, nextTick } from 'vue'
import { ElMessage, ElTooltip } from 'element-plus'

const loading = ref(false)
const hotspots = ref([])
const timeDistribution = ref([])
const riskData = ref(null)
const days = ref(30)
const viewType = ref('all')

const isLoggedIn = computed(() => {
  const token = localStorage.getItem('token')
  return !!token
})

const userId = computed(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      return user.id || user.userId || null
    } catch {
      return null
    }
  }
  return null
})

function getHotspots() {
  let url = '/api/hotspot/hotspots?days=' + days.value
  if (viewType.value === 'mine' && userId.value) {
    url += '&userId=' + userId.value
  }
  return fetch(url)
    .then(response => response.json())
    .then(data => data.data)
}

function getTimeDistribution() {
  let url = '/api/hotspot/time-distribution?days=' + days.value
  if (viewType.value === 'mine' && userId.value) {
    url += '&userId=' + userId.value
  }
  return fetch(url)
    .then(response => response.json())
    .then(data => data.data)
}

function getRiskAnalysis() {
  return fetch('/api/statistics/risk-analysis')
    .then(response => response.json())
    .then(data => data.data)
}

async function fetchHotspots() {
  loading.value = true
  try {
    console.log('fetchHotspots called')
    const [hotspotsData, timeData, riskDataResult] = await Promise.all([
      getHotspots(),
      getTimeDistribution(),
      getRiskAnalysis()
    ])
    console.log('hotspotsData:', hotspotsData)
    console.log('timeData:', timeData)
    console.log('riskData:', riskDataResult)
    hotspots.value = hotspotsData || []
    timeDistribution.value = timeData || []
    riskData.value = riskDataResult || null
  } catch (error) {
    console.error('获取热点数据失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

function handleViewTypeChange() {
  fetchHotspots()
}

function getRiskClass(riskLevel) {
  if (riskLevel >= 80) return 'high-risk'
  if (riskLevel >= 50) return 'medium-risk'
  return 'low-risk'
}

function getRiskTagType(riskLevel) {
  if (riskLevel >= 80) return 'danger'
  if (riskLevel >= 50) return 'warning'
  return 'success'
}

function getRiskColor(riskLevel) {
  if (riskLevel >= 80) return '#f56c6c'
  if (riskLevel >= 50) return '#e6a23c'
  return '#67c23a'
}

function getRiskLevelText(riskLevel) {
  if (riskLevel >= 80) return '高风险'
  if (riskLevel >= 50) return '中风险'
  return '低风险'
}

function getItemRiskTagType(riskLevel) {
  if (riskLevel === 'HIGH') return 'danger'
  if (riskLevel === 'MEDIUM') return 'warning'
  return 'success'
}

function getItemRiskLevelText(riskLevel) {
  if (riskLevel === 'HIGH') return '高风险'
  if (riskLevel === 'MEDIUM') return '中风险'
  return '低风险'
}

const maxCount = computed(() => {
  if (timeDistribution.value.length === 0) return 1
  const max = Math.max(...timeDistribution.value.map(item => item.count), 1)
  return max || 1
})

const displayMax = computed(() => {
  const max = maxCount.value
  if (viewType.value === 'all' && max > 0) {
    return Math.ceil(max / 10) * 10
  }
  return max
})

const yAxisLabels = computed(() => {
  const max = displayMax.value
  const labels = []
  let step
  if (viewType.value === 'all') {
    step = Math.max(10, Math.ceil(max / 4))
  } else {
    step = Math.max(1, Math.ceil(max / 4))
  }
  for (let i = 0; i <= max; i += step) {
    labels.push(i)
  }
  if (labels.length === 0 || labels[labels.length - 1] !== max) {
    labels.push(max)
  }
  return labels.reverse()
})

function getBarHeight(count) {
  return (count / displayMax.value) * 100
}

function getBarColor(count) {
  if (count >= 10) return '#f56c6c'
  if (count >= 5) return '#e6a23c'
  return '#67c23a'
}

function getPointX(index) {
  const total = timeDistribution.value.length
  if (total <= 1) return 50
  return (index / (total - 1)) * 100
}

const linePath = computed(() => {
  const data = timeDistribution.value
  if (!data.length) return ''
  
  const points = data.map((item, index) => {
    const x = getPointX(index)
    const y = 100 - getBarHeight(item.count)
    return `${x},${y}`
  })
  
  if (points.length === 1) {
    return `M ${points[0]}`
  }
  
  let path = `M ${points[0]}`
  
  for (let i = 1; i < points.length; i++) {
    const prev = data[i - 1]
    const curr = data[i]
    const prevX = getPointX(i - 1)
    const currX = getPointX(i)
    const prevY = 100 - getBarHeight(prev.count)
    const currY = 100 - getBarHeight(curr.count)
    
    const cp1x = prevX + (currX - prevX) / 3
    const cp1y = prevY
    const cp2x = prevX + 2 * (currX - prevX) / 3
    const cp2y = currY
    
    path += ` C ${cp1x},${cp1y} ${cp2x},${cp2y} ${currX},${currY}`
  }
  
  return path
})

const areaPath = computed(() => {
  const line = linePath.value
  if (!line) return ''
  
  const data = timeDistribution.value
  const lastX = getPointX(data.length - 1)
  
  return `${line} L ${lastX},100 L 0,100 Z`
})

onMounted(() => {
  fetchHotspots()
})
</script>

<style scoped>
.hotspot-container {
  max-width: 1000px;
  margin: 40px auto;
  padding: 0 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.header-controls {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.hotspot-content {
  padding: 16px 0;
}

.hotspot-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.risk-section {
  margin-bottom: 24px;
}

.risk-section h3 {
  margin: 0 0 12px 0;
  font-size: 16px;
  font-weight: 600;
}

.risk-list {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.risk-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
}

.risk-rank {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.risk-info {
  display: flex;
  flex-direction: column;
}

.risk-category {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.risk-count {
  font-size: 12px;
  color: #999;
}

.hotspot-card {
  border-radius: 12px;
  transition: all 0.3s;
}

.hotspot-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.high-risk {
  border-left: 4px solid #f56c6c;
}

.medium-risk {
  border-left: 4px solid #e6a23c;
}

.low-risk {
  border-left: 4px solid #67c23a;
}

.hotspot-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.hotspot-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.hotspot-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 16px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: var(--text-secondary, #6E6E73);
  margin-bottom: 4px;
}

.stat-value {
  display: block;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-title, #1D1D1F);
}

.hotspot-progress {
  margin-top: 16px;
}

.time-distribution-section {
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid var(--border-light, #e5e5e7);
}

.time-distribution-section h3 {
  margin: 0 0 24px;
  font-size: 18px;
  font-weight: 600;
}

.time-chart {
  height: 250px;
  border-radius: 12px;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 16px 16px 24px 16px;
  display: flex;
  gap: 12px;
  overflow-x: auto;
}

.chart-y-axis {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 8px 0;
  flex-shrink: 0;
}

.y-label {
  font-size: 12px;
  color: #999;
  text-align: right;
  width: 30px;
}

.chart-content {
  flex: 1;
  position: relative;
  min-width: 600px;
  border-left: 1px solid #eee;
  border-bottom: 1px solid #eee;
  padding-left: 8px;
}

.chart-grid {
  position: absolute;
  top: 0;
  left: 8px;
  right: 0;
  bottom: 28px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.grid-line {
  position: absolute;
  left: 0;
  right: 0;
  height: 1px;
  background: #eee;
}

.chart-grid .grid-line:nth-child(1) { top: 0; }
.chart-grid .grid-line:nth-child(2) { top: 25%; }
.chart-grid .grid-line:nth-child(3) { top: 50%; }
.chart-grid .grid-line:nth-child(4) { top: 75%; }
.chart-grid .grid-line:nth-child(5) { top: 100%; }

.chart-svg {
  position: absolute;
  top: 0;
  left: 8px;
  right: 0;
  bottom: 28px;
  width: calc(100% - 8px);
  height: calc(100% - 28px);
}

.chart-points {
  position: absolute;
  top: 0;
  left: 8px;
  right: 0;
  bottom: 28px;
}

.point-item {
  position: absolute;
  bottom: 0;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.point-dot {
  position: relative;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #F59E0B;
  border: 3px solid white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: -4px;
}

.point-label {
  font-size: 11px;
  color: #666;
  white-space: nowrap;
  margin-top: 8px;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
  background-color: #F59E0B;
}

.back-link {
  margin-top: 32px;
  text-align: center;
}

@media (max-width: 768px) {
  .hotspot-list {
    grid-template-columns: 1fr;
  }
  
  .time-chart {
    height: 250px;
  }
}
</style>