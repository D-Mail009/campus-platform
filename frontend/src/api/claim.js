import request from '@/utils/request'

/**
 * 创建认领申请
 */
export function createClaim(data) {
    return request.post('/claims', data)
}

/**
 * 获取我的认领申请
 */
export function getMyClaims() {
    return request.get('/claims/my-claims')
}

/**
 * 获取我的认领申请（带物品详情）
 */
export function getMyClaimsWithDetail() {
    return request.get('/claims/my-claims/detail')
}

/**
 * 获取待审核认领申请（管理员）
 */
export function getPendingClaims(params) {
    return request.get('/claims/pending', { params })
}

/**
 * 获取所有认领申请（管理员）
 */
export function getAllClaims(params) {
    return request.get('/claims/admin/all', { params })
}

/**
 * 获取所有认领申请（带详情）（管理员）
 */
export function getAllClaimsWithDetail(params) {
    return request.get('/claims/admin/all/detail', { params })
}

/**
 * 审核认领申请（管理员）
 */
export function reviewClaim(id, data) {
    return request.put(`/claims/${id}/review`, data)
}
