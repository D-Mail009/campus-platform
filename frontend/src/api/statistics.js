import request from '@/utils/request'

/**
 * 获取数据大屏数据
 */
export function getDashboardData() {
  return request.get('/statistics/dashboard')
}

/**
 * 预测下一阶段高发失物类型
 */
export function getNextPeriodPrediction() {
  return request.get('/statistics/prediction/next-period')
}

/**
 * 获取失物类型趋势分析
 */
export function getTrendAnalysis() {
  return request.get('/statistics/prediction/trends')
}

/**
 * 获取季节性失物特征
 */
export function getSeasonalPatterns() {
  return request.get('/statistics/prediction/seasonal')
}

/**
 * 获取失物风险分析
 */
export function getRiskAnalysis() {
  return request.get('/statistics/risk-analysis')
}

/**
 * 获取地点统计数据（用于地图展示）
 */
export function getLocationStats() {
  return request.get('/statistics/location-stats')
}

/**
 * 获取基于半径聚类的地点统计数据（用于地图展示）
 * @param {number} radius - 聚类半径（米），默认50米
 */
export function getLocationStatsWithCluster(radius = 50) {
  return request.get('/statistics/location-stats/cluster', {
    params: { radius }
  })
}
