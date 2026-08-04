import request from '../utils/request'

export function getForumSections() {
  return request({
    url: '/forum/section',
    method: 'get'
  })
}

export function getPostList(params) {
  return request({
    url: '/forum/post',
    method: 'get',
    params
  })
}

export function getPostDetail(id) {
  return request({
    url: `/forum/post/${id}`,
    method: 'get'
  })
}

export function createPost(data) {
  return request({
    url: '/forum/post',
    method: 'post',
    data
  })
}

export function updatePost(id, data) {
  return request({
    url: `/forum/post/${id}`,
    method: 'put',
    data
  })
}

export function deletePost(id) {
  return request({
    url: `/forum/post/${id}`,
    method: 'delete'
  })
}

export function likePost(id) {
  return request({
    url: `/forum/post/${id}/like`,
    method: 'post'
  })
}

export function unlikePost(id) {
  return request({
    url: `/forum/post/${id}/like`,
    method: 'delete'
  })
}

export function favoritePost(id) {
  return request({
    url: `/forum/post/${id}/favorite`,
    method: 'post'
  })
}

export function unfavoritePost(id) {
  return request({
    url: `/forum/post/${id}/favorite`,
    method: 'delete'
  })
}

export function reportPost(id, data) {
  return request({
    url: `/forum/post/${id}/report`,
    method: 'post',
    data
  })
}

export function getSectionPosts(sectionId, page = 1, size = 10) {
  return request({
    url: `/forum/section/${sectionId}/posts`,
    method: 'get',
    params: { page, size }
  })
}

export function getReplies(id) {
  return request({
    url: `/forum/post/${id}/replies`,
    method: 'get'
  })
}

export function createReply(postId, data) {
  return request({
    url: `/forum/post/${postId}/replies`,
    method: 'post',
    data
  })
}
