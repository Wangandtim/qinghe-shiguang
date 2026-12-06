import request from '@/utils/request'

// 查询饮食计划列表
export function listPlan(query) {
  return request({
    url: '/wxapi/plan/list',
    method: 'get',
    params: query
  })
}

// 查询饮食计划详细
export function getPlan(id) {
  return request({
    url: '/wxapi/plan/' + id,
    method: 'get'
  })
}

// 新增饮食计划
export function addPlan(data) {
  return request({
    url: '/wxapi/plan',
    method: 'post',
    data: data
  })
}

// 修改饮食计划
export function updatePlan(data) {
  return request({
    url: '/wxapi/plan',
    method: 'put',
    data: data
  })
}

// 删除饮食计划
export function delPlan(id) {
  return request({
    url: '/wxapi/plan/' + id,
    method: 'delete'
  })
}
