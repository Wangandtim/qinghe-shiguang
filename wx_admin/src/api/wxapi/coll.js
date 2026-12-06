import request from '@/utils/request'

// 查询用户收藏列表
export function listColl(query) {
  return request({
    url: '/wxapi/coll/list',
    method: 'get',
    params: query
  })
}

// 查询用户收藏详细
export function getColl(collId) {
  return request({
    url: '/wxapi/coll/' + collId,
    method: 'get'
  })
}

// 新增用户收藏
export function addColl(data) {
  return request({
    url: '/wxapi/coll',
    method: 'post',
    data: data
  })
}

// 修改用户收藏
export function updateColl(data) {
  return request({
    url: '/wxapi/coll',
    method: 'put',
    data: data
  })
}

// 删除用户收藏
export function delColl(collId) {
  return request({
    url: '/wxapi/coll/' + collId,
    method: 'delete'
  })
}
