import request from '@/utils/request'

/**
 * 获取租赁物品列表
 */
export function getRentalItems(page = 1, size = 10) {
  return request.get('/rental/items', { params: { page, size } })
}

/**
 * 获取我的租赁物品
 */
export function getMyRentalItems() {
  return request.get('/rental/items/my')
}

/**
 * 获取租赁物品详情
 */
export function getRentalItemDetail(id) {
  return request.get(`/rental/items/${id}`)
}

/**
 * 发布租赁物品
 */
export function publishRentalItem(data) {
  return request.post('/rental/items', data)
}

/**
 * 创建租赁订单
 */
export function createRentalOrder(data) {
  return request.post('/rental/orders', data)
}

/**
 * 归还物品
 */
export function returnRentalItem(orderId) {
  return request.put(`/rental/orders/${orderId}/return`)
}

/**
 * 取消租赁订单
 */
export function cancelRentalOrder(orderId) {
  return request.put(`/rental/orders/${orderId}/cancel`)
}

/**
 * 获取我的租借订单
 */
export function getMyRentalOrders() {
  return request.get('/rental/orders/my-rentals')
}

/**
 * 获取我的出租订单
 */
export function getMyOwnerOrders() {
  return request.get('/rental/orders/my-ownings')
}
