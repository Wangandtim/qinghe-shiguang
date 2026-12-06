import request from '@/utils/request'

// 查询帖子信息列表
export function listPost(query) {
  return request({
    url: '/wxapi/post/list',
    method: 'get',
    params: query
  })
}

// 查询帖子信息详细
export function getPost(infoId) {
  return request({
    url: '/wxapi/post/' + infoId,
    method: 'get'
  })
}

// 新增帖子信息
export function addPost(data) {
  return request({
    url: '/wxapi/post',
    method: 'post',
    data: data
  })
}

// 修改帖子信息
export function updatePost(data) {
  return request({
    url: '/wxapi/post',
    method: 'put',
    data: data
  })
}

// 删除帖子信息
export function delPost(infoId) {
  return request({
    url: '/wxapi/post/' + infoId,
    method: 'delete'
  })
}
