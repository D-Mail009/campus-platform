import request from '../utils/request'

export function createComment(postId, data) {
    return request.post(`/posts/${postId}/comments`, data)
}

export function getComments(postId) {
    return request.get(`/posts/${postId}/comments`)
}
