import request from '@/utils/request'

// 查询饮食推荐列表
export function listTj(query) {
  return request({
    url: '/wxapi/tj/list',
    method: 'get',
    params: query
  })
}

// 查询饮食推荐详细
export function getTj(foodId) {
  return request({
    url: '/wxapi/tj/' + foodId,
    method: 'get'
  })
}

// 新增饮食推荐
export function addTj(data) {
  return request({
    url: '/wxapi/tj',
    method: 'post',
    data: data
  })
}

// 修改饮食推荐
export function updateTj(data) {
  return request({
    url: '/wxapi/tj',
    method: 'put',
    data: data
  })
}

// 删除饮食推荐
export function delTj(foodId) {
  return request({
    url: '/wxapi/tj/' + foodId,
    method: 'delete'
  })
}
