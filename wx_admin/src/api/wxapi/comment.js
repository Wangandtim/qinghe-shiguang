import request from '@/utils/request'

// 查询评论信息列表
export function listComment(query) {
  return request({
    url: '/wxapi/comment/list',
    method: 'get',
    params: query
  })
}

// 查询评论信息详细
export function getComment(pjId) {
  return request({
    url: '/wxapi/comment/' + pjId,
    method: 'get'
  })
}

// 新增评论信息
export function addComment(data) {
  return request({
    url: '/wxapi/comment',
    method: 'post',
    data: data
  })
}

// 修改评论信息
export function updateComment(data) {
  return request({
    url: '/wxapi/comment',
    method: 'put',
    data: data
  })
}

// 删除评论信息
export function delComment(pjId) {
  return request({
    url: '/wxapi/comment/' + pjId,
    method: 'delete'
  })
}
