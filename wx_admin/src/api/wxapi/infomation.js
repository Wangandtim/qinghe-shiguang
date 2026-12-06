import request from '@/utils/request'

// 查询资讯记录列表
export function listInfomation(query) {
  return request({
    url: '/wxapi/infomation/list',
    method: 'get',
    params: query
  })
}

// 查询资讯记录详细
export function getInfomation(recordId) {
  return request({
    url: '/wxapi/infomation/' + recordId,
    method: 'get'
  })
}

// 新增资讯记录
export function addInfomation(data) {
  return request({
    url: '/wxapi/infomation',
    method: 'post',
    data: data
  })
}

// 修改资讯记录
export function updateInfomation(data) {
  return request({
    url: '/wxapi/infomation',
    method: 'put',
    data: data
  })
}

// 删除资讯记录
export function delInfomation(recordId) {
  return request({
    url: '/wxapi/infomation/' + recordId,
    method: 'delete'
  })
}
