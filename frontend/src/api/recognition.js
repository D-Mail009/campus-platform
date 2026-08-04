import request from '../utils/request'

export function analyzeImage(data) {
  return request({
    url: '/recognition/analyze',
    method: 'post',
    data
  })
}

export function findMatches(postId, limit = 10) {
  return request({
    url: '/recognition/match',
    method: 'get',
    params: { postId, limit }
  })
}
