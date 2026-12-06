const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

function loadPage(file, nickName) {
  let page
  const requests = []
  const toasts = []
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      request: options => requests.push(options),
      getStorageSync: key => key === 'nickName' ? (nickName || '') : '',
      showToast: options => toasts.push(options),
      navigateBack: () => {},
      redirectTo: () => {}
    },
    console
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', 'pages', file + '.js'), 'utf8'), context)
  page.setData = function(value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests, toasts }
}

test('dish list first request uses page 1, size 20 and empty mealType', () => {
  const { page, requests } = loadPage('dish/dish-list/dish-list')
  page.onLoad()
  assert.equal(requests.length, 1)
  assert.equal(requests[0].data.pageNum, 1)
  assert.equal(requests[0].data.pageSize, 20)
  assert.equal(requests[0].data.mealType, '')
})

test('dish list meal switch resets paging and passes mealType', () => {
  const { page, requests } = loadPage('dish/dish-list/dish-list')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, rows: [{ dishId: 1 }], total: 1 } })
  requests[0].complete()
  page.switchMeal({ currentTarget: { dataset: { index: 1 } } })
  assert.equal(requests.length, 2)
  assert.equal(page.data.currentTab, 1)
  assert.equal(page.data.pageNum, 1)
  assert.equal(requests[1].data.pageNum, 1)
  assert.equal(requests[1].data.mealType, '早餐')
})

test('dish list appends pages and stops at total', () => {
  const { page, requests } = loadPage('dish/dish-list/dish-list')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, rows: [{ dishId: 1 }, { dishId: 2 }], total: 3 } })
  requests[0].complete()
  assert.equal(page.data.finished, false)
  page.onReachBottom()
  assert.equal(requests.length, 2)
  assert.equal(requests[1].data.pageNum, 2)
  requests[1].success({ statusCode: 200, data: { code: 200, rows: [{ dishId: 3 }], total: 3 } })
  requests[1].complete()
  assert.equal(page.data.dishList.length, 3)
  assert.equal(page.data.finished, true)
  page.onReachBottom()
  assert.equal(requests.length, 2)
})

test('dish list failure clears data and shows empty state', () => {
  const { page, requests } = loadPage('dish/dish-list/dish-list')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 500 } })
  requests[0].complete()
  assert.equal(page.data.dishList.length, 0)
  assert.equal(page.data.total, 0)
  assert.equal(page.data.finished, true)
  assert.equal(page.data.loading, false)
})

test('dish list for-you only renders personalized data and cycles batches', () => {
  const hidden = loadPage('dish/dish-list/dish-list', '青禾体验同学')
  hidden.page.onLoad()
  const hiddenCall = hidden.requests.find(item => item.url.indexOf('/wxapi/recommend/dishes/for-you') !== -1)
  assert.ok(hiddenCall)
  assert.equal(hiddenCall.data.userNk, '青禾体验同学')
  assert.equal(hiddenCall.data.pageSize, 9)
  hiddenCall.success({ statusCode: 200, data: { code: 200, personalized: false, rows: [{ dishId: 1 }] } })
  assert.equal(hidden.page.data.forYouBatch.length, 0)

  const { page, requests } = loadPage('dish/dish-list/dish-list', '青禾体验同学')
  page.onLoad()
  const forYouCall = requests.find(item => item.url.indexOf('/wxapi/recommend/dishes/for-you') !== -1)
  const rows = Array.from({ length: 6 }, (_, index) => ({
    dishId: index + 1,
    dishName: '推荐菜' + (index + 1),
    dishPic: '/profile/d' + (index + 1) + '.jpg',
    mealType: '早餐',
    dishNl: 80
  }))
  forYouCall.success({ statusCode: 200, data: { code: 200, personalized: true, rows } })
  assert.deepEqual(page.data.forYouBatch.map(item => item.dishId), [1, 2, 3])
  assert.equal(page.data.forYouBatchCount, 2)
  assert.equal(page.data.forYouVisible, false)
  assert.equal(page.data.forYouBatch[0].picUrl, 'http://127.0.0.1:8090/profile/d1.jpg')

  requests[0].complete()
  page.onReachBottom()
  assert.equal(page.data.forYouVisible, true)
  const requestCount = requests.length
  page.nextForYou()
  assert.deepEqual(page.data.forYouBatch.map(item => item.dishId), [4, 5, 6])
  assert.equal(requests.length, requestCount)
  assert.equal(page.data.pageNum, 1)
})

test('dish details handles missing id without requesting', () => {
  const { page, requests } = loadPage('dish/dish-details/dish-details')
  page.onLoad({})
  assert.equal(requests.length, 0)
  assert.equal(page.data.loading, false)
  assert.equal(page.data.error, '缺少餐品参数')
  assert.equal(page.data.dishImage, '/static/brand/qinghe.png')
})

test('dish details success, fallback image and retry', () => {
  const { page, requests } = loadPage('dish/dish-details/dish-details')
  page.onLoad({ id: '1' })
  assert.equal(requests.length, 1)
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { dishId: 1, dishName: '牛奶燕麦粥', dishPic: '/profile/a.jpg' } }
  })
  requests[0].complete()
  assert.equal(page.data.dish.dishName, '牛奶燕麦粥')
  assert.equal(page.data.dishImage, 'http://127.0.0.1:8090/profile/a.jpg')
  assert.equal(page.data.loading, false)
  const recommendCall = requests.find(item => item.url.indexOf('/wxapi/recommend/dishes/') !== -1)
  assert.ok(recommendCall)
  assert.equal(recommendCall.data.limit, 9)

  const noPic = loadPage('dish/dish-details/dish-details')
  noPic.page.onLoad({ id: '2' })
  noPic.requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { dishId: 2, dishName: '小米粥', dishPic: null } }
  })
  noPic.requests[0].complete()
  assert.equal(noPic.page.data.dishImage, '/static/brand/qinghe.png')

  page.retry()
  const detailCalls = requests.filter(item => item.url.indexOf('/wxapi/dish/') !== -1)
  assert.equal(detailCalls.length, 2)
  assert.equal(page.data.loading, true)
})

test('dish details request failure shows error and can retry', () => {
  const { page, requests } = loadPage('dish/dish-details/dish-details')
  page.onLoad({ id: '3' })
  requests[0].success({ statusCode: 200, data: { code: 500 } })
  requests[0].complete()
  assert.equal(page.data.error, '餐品不存在或暂时不可用')
  assert.equal(page.data.dishImage, '/static/brand/qinghe.png')
  page.retry()
  assert.equal(requests.length, 2)
})

test('dish details loads like status and toggles the liked state', () => {
  const { page, requests, toasts } = loadPage('dish/dish-details/dish-details', '青禾体验同学')
  page.onLoad({ id: '1' })
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { dishId: 1, dishName: '牛奶燕麦粥' } }
  })
  const statusCall = requests.find(item => item.url.indexOf('/wxapi/like/status') !== -1)
  assert.ok(statusCall)
  assert.equal(statusCall.data.userNk, '青禾体验同学')
  assert.equal(statusCall.data.type, 'dish')
  statusCall.success({ statusCode: 200, data: { code: 200, liked: true } })
  assert.equal(page.data.liked, true)

  page.toggleLike()
  const toggleCall = requests.find(item => item.url.indexOf('/wxapi/like/toggle') !== -1)
  assert.ok(toggleCall)
  assert.equal(toggleCall.method, 'POST')
  assert.equal(toggleCall.data.id, '1')
  toggleCall.success({ statusCode: 200, data: { code: 200, liked: false } })
  toggleCall.complete()
  assert.equal(page.data.liked, false)
  assert.equal(page.data.likeBusy, false)
  assert.equal(toasts[toasts.length - 1].title, '已取消喜欢')
})

test('dish details asks for login instead of requesting when signed out', () => {
  const { page, requests, toasts } = loadPage('dish/dish-details/dish-details')
  page.onLoad({ id: '1' })
  page.toggleLike()
  assert.equal(requests.length, 1)
  assert.equal(toasts[0].title, '登录后可喜欢这道菜')
})

test('dish details renders guess cards and cycles batches locally', () => {
  const { page, requests } = loadPage('dish/dish-details/dish-details')
  page.onLoad({ id: '1' })
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { dishId: 1, dishName: '牛奶燕麦粥' } }
  })
  const guessCall = requests.find(item => item.url.indexOf('/wxapi/recommend/dishes/') !== -1)
  assert.ok(guessCall)
  const data = Array.from({ length: 9 }, (_, index) => ({ dishId: index + 11, dishName: '推荐菜' + (index + 11) }))
  guessCall.success({ statusCode: 200, data: { code: 200, data } })
  const requestCount = requests.length
  assert.deepEqual(page.data.recommendBatch.map(item => item.dishId), [11, 12, 13])
  assert.equal(page.data.batchCount, 3)

  page.nextBatch()
  assert.deepEqual(page.data.recommendBatch.map(item => item.dishId), [14, 15, 16])
  page.nextBatch()
  page.nextBatch()
  assert.deepEqual(page.data.recommendBatch.map(item => item.dishId), [11, 12, 13])
  assert.equal(requests.length, requestCount)
})

test('dish details hides guess cards when recommendations are empty', () => {
  const { page, requests } = loadPage('dish/dish-details/dish-details')
  page.onLoad({ id: '1' })
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { dishId: 1, dishName: '牛奶燕麦粥' } }
  })
  const guessCall = requests.find(item => item.url.indexOf('/wxapi/recommend/dishes/') !== -1)
  guessCall.success({ statusCode: 200, data: { code: 200, data: [] } })
  assert.equal(page.data.recommendBatch.length, 0)
  assert.equal(page.data.batchCount, 0)
})
