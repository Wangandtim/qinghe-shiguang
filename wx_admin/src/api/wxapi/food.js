import request from '@/utils/request'

// 查询食物信息列表
export function listFood(query) {
  return request({
    url: '/wxapi/food/list',
    method: 'get',
    params: query
  })
}

// 查询食物信息详细
export function getFood(foodId) {
  return request({
    url: '/wxapi/food/' + foodId,
    method: 'get'
  })
}

// 新增食物信息
export function addFood(data) {
  return request({
    url: '/wxapi/food',
    method: 'post',
    data: data
  })
}

// 修改食物信息
export function updateFood(data) {
  return request({
    url: '/wxapi/food',
    method: 'put',
    data: data
  })
}

// 删除食物信息
export function delFood(foodId) {
  return request({
    url: '/wxapi/food/' + foodId,
    method: 'delete'
  })
}
