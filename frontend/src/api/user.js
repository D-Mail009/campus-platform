import request from '../utils/request'

export function getProfile() {
    return request.get('/users/profile')
}

export function updateProfile(data) {
    return request.put('/users/profile', data)
}

export function getMyPosts(type) {
    const params = type ? { type } : {}
    return request.get('/users/my-posts', { params })
}

export function getMyComments() {
    return request.get('/users/my-comments')
}

export function getMyNotifications() {
    return request.get('/users/my-notifications')
}

export function getLostStats() {
    return request.get('/users/lost-stats')
}

export function getRecommendedItems() {
    return request.get('/users/recommended-items')
}

export function getMyMatches() {
    return request.get('/users/my-matches')
}
