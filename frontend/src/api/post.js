import request from '../utils/request'

export function createPost(data) {
    return request.post('/posts', data)
}

export function listPosts(page = 1, size = 10) {
    return request.get('/posts', { params: { page, size } })
}

export function searchPosts(params) {
  return request.get('/posts/search', {
    params: {
      keyword: params.keyword,
      type: params.type,
      category: params.category,
      location: params.location,
      startDate: params.startDate,
      endDate: params.endDate,
      page: params.page || 1,
      size: params.size || 10
    }
  })
}

export function getPostDetail(id) {
    return request.get(`/posts/${id}`)
}

export function updatePostStatus(id, status) {
    return request.put(`/posts/${id}/status`, { status })
}

export function uploadImages(id, files) {
    const formData = new FormData()
    files.forEach(file => formData.append('files', file))
    return request.post(`/posts/${id}/images`, formData)
}

export function getMatchInfo(id) {
    return request.get(`/posts/${id}/match-info`)
}
