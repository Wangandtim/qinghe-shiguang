import request from '@/utils/request'

// 查询轮播图片列表
export function listBanner(query) {
  return request({
    url: '/wxapi/banner/list',
    method: 'get',
    params: query
  })
}

// 查询轮播图片详细
export function getBanner(bannerId) {
  return request({
    url: '/wxapi/banner/' + bannerId,
    method: 'get'
  })
}

// 新增轮播图片
export function addBanner(data) {
  return request({
    url: '/wxapi/banner',
    method: 'post',
    data: data
  })
}

// 修改轮播图片
export function updateBanner(data) {
  return request({
    url: '/wxapi/banner',
    method: 'put',
    data: data
  })
}

// 删除轮播图片
export function delBanner(bannerId) {
  return request({
    url: '/wxapi/banner/' + bannerId,
    method: 'delete'
  })
}
