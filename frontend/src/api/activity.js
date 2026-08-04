import request from '../utils/request'

export function getActivityList(params) {
  return request({
    url: '/activity',
    method: 'get',
    params
  })
}

export function getActivityDetail(id) {
  return request({
    url: `/activity/${id}`,
    method: 'get'
  })
}

export function createActivity(data) {
  return request({
    url: '/activity',
    method: 'post',
    data
  })
}

export function updateActivity(id, data) {
  return request({
    url: `/activity/${id}`,
    method: 'put',
    data
  })
}

export function deleteActivity(id) {
  return request({
    url: `/activity/${id}`,
    method: 'delete'
  })
}

export function registerActivity(id, data) {
  return request({
    url: `/activity/${id}/register`,
    method: 'post',
    data
  })
}

export function cancelRegistration(id) {
  return request({
    url: `/activity/${id}/register`,
    method: 'delete'
  })
}

export function publishActivity(id) {
  return request({
    url: `/activity/${id}/publish`,
    method: 'post'
  })
}

export function cancelActivity(id) {
  return request({
    url: `/activity/${id}/cancel`,
    method: 'post'
  })
}

export function getActivityRegistrations(id) {
  return request({
    url: `/activity/${id}/registrations`,
    method: 'get'
  })
}

export function approveRegistration(activityId, registrationId) {
  return request({
    url: `/activity/registration/${registrationId}/approve`,
    method: 'put',
    params: { activityId }
  })
}

export function rejectRegistration(activityId, registrationId) {
  return request({
    url: `/activity/registration/${registrationId}/reject`,
    method: 'put',
    params: { activityId }
  })
}

export function checkIn(id, checkInCode) {
  return request({
    url: `/activity/${id}/checkin`,
    method: 'post',
    params: { checkInCode }
  })
}

export function manualCheckIn(id, userId) {
  return request({
    url: `/activity/${id}/manual-checkin`,
    method: 'post',
    params: { userId }
  })
}

export function getMyRegistrations(page = 1, size = 10) {
  return request({
    url: '/activity/registration/my',
    method: 'get',
    params: { page, size }
  })
}

export function searchActivities(keyword, page = 1, size = 10) {
  return request({
    url: '/activity/search',
    method: 'get',
    params: { keyword, page, size }
  })
}

export function uploadActivityImages(id, files) {
  const formData = new FormData()
  files.forEach(file => formData.append('images', file))
  return request({
    url: `/activity/${id}/images`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
