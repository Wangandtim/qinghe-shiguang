import request from '@/utils/request'

// 查询菜品信息列表
export function listDish(query) {
  return request({
    url: '/wxapi/dish/list',
    method: 'get',
    params: query
  })
}

// 查询菜品信息详细
export function getDish(dishId) {
  return request({
    url: '/wxapi/dish/' + dishId,
    method: 'get'
  })
}

// 新增菜品信息
export function addDish(data) {
  return request({
    url: '/wxapi/dish',
    method: 'post',
    data: data
  })
}

// 修改菜品信息
export function updateDish(data) {
  return request({
    url: '/wxapi/dish',
    method: 'put',
    data: data
  })
}

// 删除菜品信息
export function delDish(dishId) {
  return request({
    url: '/wxapi/dish/' + dishId,
    method: 'delete'
  })
}
