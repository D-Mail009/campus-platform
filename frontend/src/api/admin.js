import request from '../utils/request'

// Lost-Found Post management
export function getPendingLostFoundPosts() {
    return request.get('/admin/posts/pending')
}

export function approveLostFoundPost(id) {
    return request.put(`/admin/posts/${id}/approve`)
}

export function rejectLostFoundPost(id, reason) {
    return request.put(`/admin/posts/${id}/reject`, { reason })
}

export function deleteLostFoundPost(id) {
    return request.delete(`/admin/posts/${id}`)
}

// User management
export function getUserList() {
    return request.get('/admin/users')
}

export function updateUserStatus(id, status) {
    return request.put(`/admin/users/${id}/status`, { status })
}

export function adjustCredit(id, delta, reason) {
    return request.put(`/admin/users/${id}/credit`, { delta, reason })
}

export function resetPassword(id) {
    return request.put(`/admin/users/${id}/reset-password`)
}

// Announcements
export function publishAnnouncement(data) {
    return request.post('/admin/announcements', data)
}

// Dashboard statistics
export function getDashboardStats() {
    return request.get('/admin/dashboard/stats')
}

// All posts management
export function getAllPosts(params) {
    return request.get('/admin/posts/all', { params })
}

export function updatePostStatus(id, status) {
    return request.put(`/admin/posts/${id}/status`, { status })
}

// Comment management
export function getAllComments(params) {
    return request.get('/admin/comments', { params })
}

export function deleteComment(id) {
    return request.delete(`/admin/comments/${id}`)
}

// Lost-Found matching
export function getMatchingPosts() {
    return request.get('/admin/matching')
}

// Category statistics
export function getCategoryStats() {
    return request.get('/admin/categories/stats')
}

// Trend statistics
export function getTrendStats(days = 7) {
    return request.get('/admin/dashboard/trend', { params: { days } })
}

// Second-hand item management
export function getPendingSecondHandItems(params) {
    return request.get('/admin/second-hand/pending', { params })
}

export function approveSecondHandItem(id) {
    return request.put(`/admin/second-hand/${id}/approve`)
}

export function rejectSecondHandItem(id, reason) {
    return request.put(`/admin/second-hand/${id}/reject`, { reason })
}

// Activity management
export function getPendingActivities(params) {
    return request.get('/admin/activity/pending', { params })
}

export function getActivityList(params) {
    return request.get('/admin/activity/list', { params })
}

export function approveActivity(id) {
    return request.put(`/admin/activity/${id}/approve`)
}

export function rejectActivity(id, reason) {
    return request.put(`/admin/activity/${id}/reject`, { reason })
}

export function approveBatchActivities(ids) {
    return request.put('/admin/activity/approve-batch', ids)
}

export function rejectBatchActivities(ids, reason) {
    return request.put('/admin/activity/reject-batch', { ids, reason })
}

export function getActivityParticipants(activityId) {
    return request.get(`/admin/activity/${activityId}/participants`)
}

export function addActivityParticipant(activityId, userId) {
    return request.post(`/admin/activity/${activityId}/participants`, null, { params: { userId } })
}

export function removeActivityParticipant(activityId, userId) {
    return request.delete(`/admin/activity/${activityId}/participants/${userId}`)
}

export function approveRegistration(activityId, registrationId) {
    return request.put(`/admin/activity/${activityId}/registration/${registrationId}/approve`)
}

export function rejectRegistration(activityId, registrationId, reason) {
    return request.put(`/admin/activity/${activityId}/registration/${registrationId}/reject`, { reason })
}

export function deleteActivity(id) {
    return request.delete(`/admin/activity/${id}`)
}

export function searchUsers(keyword) {
    return request.get('/admin/users/search', { params: { keyword } })
}

// Forum Post management
export function getPendingForumPosts(params) {
    return request.get('/admin/forum/post/pending', { params })
}

export function approveForumPost(id) {
    return request.put(`/admin/forum/post/${id}/approve`)
}

export function rejectForumPost(id, reason) {
    return request.put(`/admin/forum/post/${id}/reject`, { reason })
}

export function topForumPost(id) {
    return request.put(`/admin/forum/post/${id}/top`)
}

export function essenceForumPost(id) {
    return request.put(`/admin/forum/post/${id}/essence`)
}

export function getPendingReports(params) {
    return request.get('/admin/forum/report', { params })
}

export function handleReport(id, result) {
    return request.put(`/admin/forum/report/${id}`, { result })
}
