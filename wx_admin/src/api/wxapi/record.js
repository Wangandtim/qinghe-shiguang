import request from '@/utils/request'

// 查询饮食记录列表
export function listRecord(query) {
  return request({
    url: '/wxapi/record/list',
    method: 'get',
    params: query
  })
}

// 查询饮食记录详细
export function getRecord(recordId) {
  return request({
    url: '/wxapi/record/' + recordId,
    method: 'get'
  })
}

// 新增饮食记录
export function addRecord(data) {
  return request({
    url: '/wxapi/record',
    method: 'post',
    data: data
  })
}

// 修改饮食记录
export function updateRecord(data) {
  return request({
    url: '/wxapi/record',
    method: 'put',
    data: data
  })
}

// 删除饮食记录
export function delRecord(recordId) {
  return request({
    url: '/wxapi/record/' + recordId,
    method: 'delete'
  })
}
