import request from '../utils/request'

export function getNotifications() {
    return request.get('/notifications')
}

export function markAsRead(id) {
    return request.put(`/notifications/${id}/read`)
}

export function getUnreadCount() {
    return request.get('/notifications/unread-count')
}
