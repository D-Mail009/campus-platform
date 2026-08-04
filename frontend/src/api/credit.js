import request from '@/utils/request'

/**
 * 获取用户信用信息
 */
export function getCreditInfo() {
    return request.get('/users/credit-info')
}

/**
 * 创建信用申诉
 */
export function createAppeal(data) {
    return request.post('/credit-appeal', data)
}

/**
 * 获取我的申诉列表
 */
export function getMyAppeals() {
    return request.get('/credit-appeal/my-appeals')
}

/**
 * 获取申诉详情
 */
export function getAppealDetail(id) {
    return request.get(`/credit-appeal/${id}`)
}

/**
 * 获取待审核申诉列表（管理员）
 */
export function getPendingAppeals(params) {
    return request.get('/credit-appeal/pending', { params })
}

/**
 * 获取所有申诉列表（管理员）
 */
export function getAllAppeals(params) {
    return request.get('/credit-appeal/admin/all', { params })
}

/**
 * 审核申诉（管理员）
 */
export function reviewAppeal(id, data) {
    return request.put(`/credit-appeal/${id}/review`, data)
}

/**
 * 获取周榜
 */
export function getWeeklyLeaderboard() {
    return request.get('/credit-leaderboard/weekly')
}

/**
 * 获取月榜
 */
export function getMonthlyLeaderboard() {
    return request.get('/credit-leaderboard/monthly')
}

/**
 * 获取总榜
 */
export function getAllTimeLeaderboard() {
    return request.get('/credit-leaderboard/all-time')
}
