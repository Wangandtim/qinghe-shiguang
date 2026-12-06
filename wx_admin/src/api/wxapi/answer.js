import request from '@/utils/request'

// 查询题库信息列表
export function listAnswer(query) {
  return request({
    url: '/wxapi/answer/list',
    method: 'get',
    params: query
  })
}

// 查询题库信息详细
export function getAnswer(answerId) {
  return request({
    url: '/wxapi/answer/' + answerId,
    method: 'get'
  })
}

// 新增题库信息
export function addAnswer(data) {
  return request({
    url: '/wxapi/answer',
    method: 'post',
    data: data
  })
}

// 修改题库信息
export function updateAnswer(data) {
  return request({
    url: '/wxapi/answer',
    method: 'put',
    data: data
  })
}

// 删除题库信息
export function delAnswer(answerId) {
  return request({
    url: '/wxapi/answer/' + answerId,
    method: 'delete'
  })
}
