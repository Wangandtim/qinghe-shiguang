import request from '@/utils/request'

// 查询健康文章管理列表
export function listArticle(query) {
  return request({
    url: '/wxapi/article/admin/list',
    method: 'get',
    params: query
  })
}

// 查询健康文章详细
export function getArticle(articleId) {
  return request({
    url: '/wxapi/article/admin/' + articleId,
    method: 'get'
  })
}

// 新增健康文章
export function addArticle(data) {
  return request({
    url: '/wxapi/article/admin',
    method: 'post',
    data: data
  })
}

// 修改健康文章
export function updateArticle(data) {
  return request({
    url: '/wxapi/article/admin',
    method: 'put',
    data: data
  })
}

// 删除健康文章
export function delArticle(articleIds) {
  return request({
    url: '/wxapi/article/admin/' + articleIds,
    method: 'delete'
  })
}
