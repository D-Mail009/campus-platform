import request from '@/utils/request'

/**
 * 获取二手物品列表
 */
export function getSecondHandList(params) {
  return request.get('/second-hand', { params })
}

/**
 * 搜索二手物品
 */
export function searchItems(keyword, params) {
  return request.get(`/second-hand/search`, { params: { keyword, ...params } })
}

/**
 * 获取二手物品详情
 */
export function getSecondHandDetail(id) {
  return request.get(`/second-hand/${id}`)
}

/**
 * 获取用户收藏的二手物品
 */
export function getUserFavorites() {
  return request.get('/second-hand/favorites')
}

/**
 * 获取用户收藏的二手物品列表
 */
export function getFavoriteItems(params) {
  return request.get('/second-hand/favorites/items', { params })
}

/**
 * 添加收藏
 */
export function addFavorite(itemId) {
  return request.post(`/second-hand/${itemId}/favorite`)
}

/**
 * 取消收藏
 */
export function removeFavorite(itemId) {
  return request.delete(`/second-hand/${itemId}/favorite`)
}

/**
 * 检查物品是否被收藏
 */
export function isFavorited(itemId) {
  return request.get(`/second-hand/${itemId}/is-favorited`)
}

/**
 * 联系卖家
 */
export function contactSeller(itemId) {
  return request.post(`/second-hand/${itemId}/contact`)
}

/**
 * 创建二手物品
 */
export function createSecondHand(data) {
  return request.post('/second-hand', data)
}

/**
 * 发布二手物品
 */
export function publishSecondHand(id) {
  return request.post(`/second-hand/${id}/publish`)
}

/**
 * 删除二手物品
 */
export function deleteSecondHand(id) {
  return request.delete(`/second-hand/${id}`)
}

/**
 * 上传二手物品图片
 */
export function uploadSecondHandImages(itemId, files) {
  const formData = new FormData()
  files.forEach(file => formData.append('images', file))
  return request.post(`/second-hand/${itemId}/images`, formData, {
    headers: {
      'Content-Type': undefined
    },
    timeout: 60000,
    showError: true
  })
}

/**
 * 创建二手订单
 */
export function createSecondHandOrder(data) {
  return request.post('/second-hand-orders', data)
}

/**
 * 确认收货
 */
export function confirmReceipt(orderId) {
  return request.put(`/second-hand-orders/${orderId}/confirm`)
}

/**
 * 取消订单
 */
export function cancelSecondHandOrder(orderId) {
  return request.put(`/second-hand-orders/${orderId}/cancel`)
}

/**
 * 获取我的购买订单
 */
export function getMyBuyingOrders() {
  return request.get('/second-hand-orders/my-buying')
}

/**
 * 获取我的销售订单
 */
export function getMySellingOrders() {
  return request.get('/second-hand-orders/my-selling')
}

/**
 * 获取订单详情
 */
export function getSecondHandOrderDetail(orderId) {
  return request.get(`/second-hand-orders/${orderId}`)
}
