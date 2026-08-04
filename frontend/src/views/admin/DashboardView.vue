<template>
  <div class="dashboard-container">

    <el-card shadow="hover" class="mb-20">
      <template #header><h2>数据统计仪表盘</h2></template>

      <div v-loading="loading">
        <el-row :gutter="20" class="stat-cards">
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card blue">
              <div class="stat-number">{{ stats.totalPosts || 0 }}</div>
              <div class="stat-label">信息总数</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card orange">
              <div class="stat-number">{{ stats.lostCount || 0 }}</div>
              <div class="stat-label">失物信息</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card green">
              <div class="stat-number">{{ stats.foundCount || 0 }}</div>
              <div class="stat-label">拾物信息</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card purple">
              <div class="stat-number">{{ stats.resolvedRate || 0 }}%</div>
              <div class="stat-label">解决率</div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" class="stat-cards" style="margin-top: 20px;">
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card yellow">
              <div class="stat-number">{{ stats.pendingCount || 0 }}</div>
              <div class="stat-label">待审核</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card cyan">
              <div class="stat-number">{{ stats.publishedCount || 0 }}</div>
              <div class="stat-label">已发布</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card teal">
              <div class="stat-number">{{ stats.totalUsers || 0 }}</div>
              <div class="stat-label">用户总数</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card pink">
              <div class="stat-number">{{ stats.totalComments || 0 }}</div>
              <div class="stat-label">评论总数</div>
            </el-card>
          </el-col>
        </el-row>

        <!-- Charts Row - Using pure CSS and Element Plus components -->
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header><h3>发布趋势（近7天）</h3></template>
              <div class="chart-container">
                <div class="line-chart-container">
                  <div class="line-chart">
                    <div class="line-y-axis">
                      <span>{{ trendMax }}</span>
                      <span>{{ Math.round(trendMax / 2) }}</span>
                      <span>0</span>
                    </div>
                    <div class="line-chart-content">
                      <!-- Grid lines -->
                      <div class="grid-line" v-for="i in 5" :key="`line-${i}`" :style="{ bottom: (i * 20) + '%' }"></div>
                      
                      <!-- SVG for lines -->
                      <svg class="line-svg" viewBox="0 0 100 100" preserveAspectRatio="none">
                        <path 
                          :d="lostPath" 
                          fill="rgba(245, 158, 11, 0.3)" 
                          stroke="#F59E0B" 
                          stroke-width="1"
                        ></path>
                        <path 
                          :d="foundPath" 
                          fill="rgba(16, 185, 129, 0.3)" 
                          stroke="#10B981" 
                          stroke-width="1"
                        ></path>
                      </svg>
                      
                      <!-- Data points -->
                      <div class="data-points">
                        <div 
                          v-for="(item, index) in trendDataList" 
                          :key="index"
                          class="data-point-wrapper"
                          :style="{ left: getPointLeft(index) + '%' }"
                        >
                          <div 
                            class="data-point lost"
                            :style="{ bottom: getTrendBarHeight(item.lost) + '%' }"
                          >
                            <el-tooltip :content="`${item.date} 失物: ${item.lost}`" placement="top">
                              <span class="dot"></span>
                            </el-tooltip>
                          </div>
                          <div 
                            class="data-point found"
                            :style="{ bottom: getTrendBarHeight(item.found) + '%' }"
                          >
                            <el-tooltip :content="`${item.date} 拾物: ${item.found}`" placement="top">
                              <span class="dot"></span>
                            </el-tooltip>
                          </div>
                          <div class="data-label">{{ item.date }}</div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                <div class="chart-legend">
                  <span class="legend-item">
                    <span class="legend-color lost"></span>失物信息
                  </span>
                  <span class="legend-item">
                    <span class="legend-color found"></span>拾物信息
                  </span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header><h3>物品类别分布</h3></template>
              <div class="category-distribution">
                <div 
                  v-for="(item, index) in categoryList" 
                  :key="index"
                  class="category-bar"
                >
                  <div class="category-name">{{ item.name }}</div>
                  <div class="category-progress">
                    <div 
                      class="category-progress-bar"
                      :style="{ 
                        width: getCategoryWidth(item.count) + '%',
                        backgroundColor: getCategoryColor(index)
                      }"
                    ></div>
                  </div>
                  <div class="category-count">{{ item.count }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header><h3>失物/拾物对比</h3></template>
              <div class="type-comparison">
                <div class="comparison-item">
                  <div class="comparison-label">失物信息</div>
                  <div class="comparison-bar-wrapper">
                    <div 
                      class="comparison-bar lost"
                      :style="{ width: getComparisonWidth(stats.lostCount) + '%' }"
                    ></div>
                    <span class="comparison-value">{{ stats.lostCount || 0 }}</span>
                  </div>
                </div>
                <div class="comparison-item">
                  <div class="comparison-label">拾物信息</div>
                  <div class="comparison-bar-wrapper">
                    <div 
                      class="comparison-bar found"
                      :style="{ width: getComparisonWidth(stats.foundCount) + '%' }"
                    ></div>
                    <span class="comparison-value">{{ stats.foundCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header><h3>状态分布</h3></template>
              <div class="status-distribution">
                <div class="status-item">
                  <div class="status-circle pending">
                    <span class="status-value">{{ stats.pendingCount || 0 }}</span>
                  </div>
                  <div class="status-label">待审核</div>
                </div>
                <div class="status-item">
                  <div class="status-circle published">
                    <span class="status-value">{{ stats.publishedCount || 0 }}</span>
                  </div>
                  <div class="status-label">已发布</div>
                </div>
                <div class="status-item">
                  <div class="status-circle resolved">
                    <span class="status-value">{{ statusResolved }}</span>
                  </div>
                  <div class="status-label">已解决</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- Category distribution table -->
        <el-card shadow="hover" style="margin-top: 20px;">
          <template #header><h3>物品类别详细数据</h3></template>
          <el-table :data="categoryList" stripe style="width: 100%">
            <el-table-column prop="name" label="类别" />
            <el-table-column prop="count" label="数量" width="120" />
            <el-table-column label="占比" width="200">
              <template #default="{ row }">
                <el-progress
                  :percentage="stats.totalPosts ? Math.round(row.count / stats.totalPosts * 100) : 0"
                  :stroke-width="12"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <!-- Location heat map -->
        <el-card shadow="hover" style="margin-top: 20px;">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h3>高发失物地点地图</h3>
              <div style="display: flex; align-items: center; gap: 12px;">
                <label style="display: flex; align-items: center; gap: 8px;">
                  <input 
                    type="checkbox" 
                    v-model="useCluster" 
                    @change="fetchStats"
                    style="width: 16px; height: 16px;"
                  />
                  <span style="font-size: 14px;">启用聚类</span>
                </label>
                <div v-if="useCluster" style="display: flex; align-items: center; gap: 8px;">
                  <span style="font-size: 14px;">聚类半径:</span>
                  <el-input-number 
                    v-model="clusterRadius" 
                    :min="20" 
                    :max="200" 
                    :step="10"
                    @change="fetchStats"
                    style="width: 100px;"
                  />
                  <span style="font-size: 14px;">米</span>
                </div>
              </div>
            </div>
          </template>
          <div class="map-container">
            <LocationHeatMap :location-stats="locationStats" :amap-key="amapKey" />
          </div>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getDashboardStats, getTrendStats } from '../../api/admin'
import { getRiskAnalysis, getLocationStats, getLocationStatsWithCluster } from '../../api/statistics'
import LocationHeatMap from '../../components/LocationHeatMap.vue'

const amapKey = 'cdcb373a25739a7684aa0805046bba64'

const loading = ref(false)
const stats = ref({})
const trendData = ref({})
const locationStats = ref([])

const useCluster = ref(true)
const clusterRadius = ref(50)

const categoryList = computed(() => {
  const dist = stats.value.categoryDistribution || {}
  return Object.entries(dist).map(([name, count]) => ({ name, count }))
    .sort((a, b) => b.count - a.count)
})

const trendDataList = computed(() => {
  const dates = trendData.value.dates || []
  const lostCounts = trendData.value.lostCounts || []
  const foundCounts = trendData.value.foundCounts || []
  return dates.map((date, index) => ({
    date,
    lost: lostCounts[index] || 0,
    found: foundCounts[index] || 0
  }))
})

const trendMax = computed(() => {
  let max = 1
  trendDataList.value.forEach(item => {
    max = Math.max(max, item.lost, item.found)
  })
  return max
})

const statusResolved = computed(() => {
  const total = stats.value.totalPosts || 0
  const pending = stats.value.pendingCount || 0
  const published = stats.value.publishedCount || 0
  return Math.max(0, total - pending - published)
})

const categoryTotal = computed(() => {
  return Math.max(1, categoryList.value.reduce((sum, item) => sum + item.count, 0))
})

const comparisonTotal = computed(() => {
  return Math.max(1, (stats.value.lostCount || 0) + (stats.value.foundCount || 0))
})

function getTrendBarHeight(value) {
  if (!trendMax.value) return 0
  return (value / trendMax.value) * 100
}

function getCategoryWidth(count) {
  if (!categoryTotal.value) return 0
  return (count / categoryTotal.value) * 100
}

function getComparisonWidth(value) {
  if (!comparisonTotal.value) return 0
  return (value / comparisonTotal.value) * 100
}

function getCategoryColor(index) {
  const colors = ['#F59E0B', '#10B981', '#3B82F6', '#8B5CF6', '#EC4899', '#06B6D4', '#14B8A6', '#EAB308']
  return colors[index % colors.length]
}

function getPointLeft(index) {
  const total = trendDataList.value.length
  if (total <= 1) return 50
  return (index / (total - 1)) * 100
}

const lostPath = computed(() => {
  const data = trendDataList.value
  if (!data.length) return ''
  
  const points = data.map((item, index) => {
    const x = getPointLeft(index)
    const y = 100 - getTrendBarHeight(item.lost)
    return `${x},${y}`
  })
  
  // Create smooth cubic bezier path
  if (points.length === 1) {
    return `M ${points[0]} L ${points[0]} V 100 H 0 Z`
  }
  
  let path = `M ${points[0]}`
  
  for (let i = 1; i < points.length; i++) {
    const prev = data[i - 1]
    const curr = data[i]
    const prevX = getPointLeft(i - 1)
    const currX = getPointLeft(i)
    const prevY = 100 - getTrendBarHeight(prev.lost)
    const currY = 100 - getTrendBarHeight(curr.lost)
    
    const cp1x = prevX + (currX - prevX) / 2
    const cp1y = prevY
    const cp2x = prevX + (currX - prevX) / 2
    const cp2y = currY
    
    path += ` C ${cp1x},${cp1y} ${cp2x},${cp2y} ${currX},${currY}`
  }
  
  // Close the path for fill
  const lastX = getPointLeft(data.length - 1)
  path += ` L ${lastX},100 L 0,100 Z`
  
  return path
})

const foundPath = computed(() => {
  const data = trendDataList.value
  if (!data.length) return ''
  
  const points = data.map((item, index) => {
    const x = getPointLeft(index)
    const y = 100 - getTrendBarHeight(item.found)
    return `${x},${y}`
  })
  
  if (points.length === 1) {
    return `M ${points[0]} L ${points[0]} V 100 H 0 Z`
  }
  
  let path = `M ${points[0]}`
  
  for (let i = 1; i < points.length; i++) {
    const prev = data[i - 1]
    const curr = data[i]
    const prevX = getPointLeft(i - 1)
    const currX = getPointLeft(i)
    const prevY = 100 - getTrendBarHeight(prev.found)
    const currY = 100 - getTrendBarHeight(curr.found)
    
    const cp1x = prevX + (currX - prevX) / 2
    const cp1y = prevY
    const cp2x = prevX + (currX - prevX) / 2
    const cp2y = currY
    
    path += ` C ${cp1x},${cp1y} ${cp2x},${cp2y} ${currX},${currY}`
  }
  
  const lastX = getPointLeft(data.length - 1)
  path += ` L ${lastX},100 L 0,100 Z`
  
  return path
})

async function fetchStats() {
  loading.value = true
  try {
    const [statsRes, trendRes, locationRes] = await Promise.all([
      getDashboardStats(),
      getTrendStats(7),
      useCluster.value ? getLocationStatsWithCluster(clusterRadius.value) : getLocationStats()
    ])
    stats.value = statsRes.data || {}
    trendData.value = trendRes.data || {}
    locationStats.value = locationRes.data || []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.dashboard-container h2, .dashboard-container h3 { margin: 0; font-size: 18px; }
.mb-20 { margin-bottom: 20px; }
.stat-card { text-align: center; padding: 10px 0; border-radius: 8px; }
.stat-number { font-size: 32px; font-weight: 700; }
.stat-label { font-size: 14px; color: #666; margin-top: 4px; }
.stat-card.blue .stat-number { color: #2F6BFF; }
.stat-card.orange .stat-number { color: #F59E0B; }
.stat-card.green .stat-number { color: #10B981; }
.stat-card.purple .stat-number { color: #8B5CF6; }
.stat-card.yellow .stat-number { color: #EAB308; }
.stat-card.cyan .stat-number { color: #06B6D4; }
.stat-card.teal .stat-number { color: #14B8A6; }
.stat-card.pink .stat-number { color: #EC4899; }

/* Chart styles */
.chart-container { padding: 16px 0; }
.chart-legend { display: flex; justify-content: center; gap: 24px; margin-top: 16px; }
.legend-item { display: flex; align-items: center; gap: 8px; font-size: 14px; }
.legend-color { width: 16px; height: 16px; border-radius: 4px; }
.legend-color.lost { background-color: #F59E0B; }
.legend-color.found { background-color: #10B981; }

/* Line chart */
.line-chart-container { padding: 8px 0; }
.line-chart { display: flex; height: 250px; }
.line-y-axis { display: flex; flex-direction: column; justify-content: space-between; padding: 0 8px; font-size: 12px; color: #999; width: 30px; text-align: right; }
.line-chart-content { flex: 1; position: relative; border-left: 1px solid #eee; border-bottom: 1px solid #eee; padding-left: 8px; }
.line-svg { position: absolute; top: 0; left: 8px; right: 0; bottom: 24px; width: calc(100% - 8px); height: calc(100% - 24px); }
.grid-line { position: absolute; left: 8px; right: 0; height: 1px; background-color: #eee; }
.data-points { position: absolute; top: 0; left: 8px; right: 0; bottom: 24px; }
.data-point-wrapper { position: absolute; bottom: 0; transform: translateX(-50%); display: flex; flex-direction: column; align-items: center; }
.data-point { position: relative; margin-bottom: -4px; }
.data-point .dot { width: 12px; height: 12px; border-radius: 50%; display: block; border: 3px solid white; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); }
.data-point.lost .dot { background-color: #F59E0B; }
.data-point.found .dot { background-color: #10B981; }
.data-label { font-size: 12px; color: #666; margin-top: 8px; white-space: nowrap; }

/* Category distribution */
.category-distribution { padding: 8px 0; }
.category-bar { display: flex; align-items: center; margin: 12px 0; }
.category-name { width: 100px; font-size: 14px; color: #333; flex-shrink: 0; }
.category-progress { flex: 1; height: 24px; background: #f5f5f5; border-radius: 12px; margin: 0 12px; overflow: hidden; }
.category-progress-bar { height: 100%; border-radius: 12px; transition: width 0.5s ease; }
.category-count { width: 40px; text-align: right; font-size: 14px; font-weight: 600; color: #333; }

/* Type comparison */
.type-comparison { padding: 16px 0; }
.comparison-item { margin: 16px 0; }
.comparison-label { font-size: 14px; color: #666; margin-bottom: 8px; }
.comparison-bar-wrapper { display: flex; align-items: center; gap: 12px; }
.comparison-bar { height: 40px; border-radius: 8px; transition: width 0.5s ease; }
.comparison-bar.lost { background: linear-gradient(90deg, #F59E0B, #FCD34D); }
.comparison-bar.found { background: linear-gradient(90deg, #10B981, #6EE7B7); }
.comparison-value { font-size: 18px; font-weight: 700; color: #333; min-width: 40px; }

/* Status distribution */
.status-distribution { display: flex; justify-content: space-around; padding: 24px 0; }
.status-item { display: flex; flex-direction: column; align-items: center; }
.status-circle { width: 100px; height: 100px; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin-bottom: 12px; position: relative; }
.status-circle.pending { background: conic-gradient(#EAB308 var(--progress), #fef3c7 var(--progress)); }
.status-circle.published { background: conic-gradient(#06B6D4 var(--progress), #cffafe var(--progress)); }
.status-circle.resolved { background: conic-gradient(#8B5CF6 var(--progress), #ede9fe var(--progress)); }
.status-circle::before { content: ''; position: absolute; width: 70px; height: 70px; background: white; border-radius: 50%; }
.status-value { position: relative; font-size: 20px; font-weight: 700; color: #333; z-index: 1; }
.status-label { font-size: 14px; color: #666; }

/* Map container */
.map-container {
  height: 500px;
}
</style>
