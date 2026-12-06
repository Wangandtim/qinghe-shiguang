const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const root = path.join(__dirname, '..')

function loadPage(relativePath, nickName) {
  let page
  const requests = []
  const toasts = []
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      getStorageSync: key => key === 'nickName' ? (nickName || '') : '',
      request: options => requests.push(options),
      showToast: options => toasts.push(options),
      showModal: options => options.success && options.success({ confirm: true }),
      stopPullDownRefresh: () => {}
    },
    Date,
    Number,
    String,
    Set,
    Math
  }
  vm.runInNewContext(fs.readFileSync(path.join(root, relativePath), 'utf8'), context)
  page.setData = function (value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests, toasts }
}

function foods(start, count) {
  return Array.from({ length: count }, (_, index) => ({
    foodId: start + index,
    foodName: '食物' + (start + index),
    foodNl: 50 + index,
    foodPic: '/profile/food' + (start + index) + '.jpg'
  }))
}

function dishes(start, count) {
  return Array.from({ length: count }, (_, index) => ({
    dishId: start + index,
    dishName: '菜品' + (start + index),
    dishNl: 80 + index
  }))
}

test('food details loads similar foods and falls back to the brand image', () => {
  const { page, requests } = loadPage('pages/food/food-details/food-details.js')
  page.onLoad({ id: '10' })
  assert.equal(requests[0].url.indexOf('/wxapi/food/list') !== -1, true)
  requests[0].success({
    statusCode: 200,
    data: { code: 200, rows: [{ foodId: 10, foodName: '鸡蛋', foodPic: '' }] }
  })
  const similarCall = requests.find(item => item.url.indexOf('/wxapi/recommend/similar/10') !== -1)
  assert.ok(similarCall)
  assert.equal(similarCall.data.limit, 6)
  similarCall.success({
    statusCode: 200,
    data: { code: 200, data: [{ foodId: 11, foodName: '食物11', foodPic: '' }, { foodId: 12, foodName: '食物12', foodPic: '/profile/f12.jpg' }] }
  })
  assert.equal(page.data.similarFoods.length, 2)
  assert.equal(page.data.similarFoods[0].picUrl, '/static/brand/qinghe.png')
  assert.equal(page.data.similarFoods[1].picUrl, 'http://127.0.0.1:8090/profile/f12.jpg')
})

test('food details hides similar foods when the api returns nothing', () => {
  const { page, requests } = loadPage('pages/food/food-details/food-details.js')
  page.onLoad({ id: '10' })
  requests[0].success({
    statusCode: 200,
    data: { code: 200, rows: [{ foodId: 10, foodName: '鸡蛋' }] }
  })
  const similarCall = requests.find(item => item.url.indexOf('/wxapi/recommend/similar/') !== -1)
  similarCall.success({ statusCode: 200, data: { code: 200, data: [] } })
  assert.equal(page.data.similarFoods.length, 0)
})

test('collection dish tab queries like list and appends page 2', () => {
  const { page, requests } = loadPage('pages/mine/collection/collection.js', '青禾体验同学')
  page.onLoad()
  assert.equal(requests[0].url.indexOf('/wxapi/coll/list') !== -1, true)
  page.switchTab({ currentTarget: { dataset: { tab: 'dish' } } })
  assert.equal(page.data.activeTab, 'dish')
  assert.equal(page.data.foodList.length, 0)
  assert.equal(page.data.dishList.length, 0)
  const dishCall = requests[requests.length - 1]
  assert.equal(dishCall.url.indexOf('/wxapi/like/list') !== -1, true)
  assert.equal(dishCall.data.type, 'dish')
  assert.equal(dishCall.data.userNk, '青禾体验同学')
  assert.equal(dishCall.data.pageNum, 1)

  dishCall.success({ statusCode: 200, data: { code: 200, total: 12, rows: dishes(1, 10) } })
  dishCall.complete()
  assert.equal(page.data.dishList.length, 10)
  page.onReachBottom()
  const page2 = requests[requests.length - 1]
  assert.equal(page2.data.pageNum, 2)
  page2.success({ statusCode: 200, data: { code: 200, total: 12, rows: dishes(11, 2) } })
  page2.complete()
  assert.equal(page.data.dishList.length, 12)
  assert.equal(page.data.finished, true)
  page.onReachBottom()
  assert.equal(page.data.dishList.length, 12)
})

test('collection dish tab unlike calls toggle and reloads the first page', () => {
  const { page, requests } = loadPage('pages/mine/collection/collection.js', '青禾体验同学')
  page.onLoad()
  page.switchTab({ currentTarget: { dataset: { tab: 'dish' } } })
  const dishCall = requests[requests.length - 1]
  dishCall.success({ statusCode: 200, data: { code: 200, total: 1, rows: dishes(1, 1) } })
  dishCall.complete()

  page.deleteDish({ currentTarget: { dataset: { dishId: 1 } } })
  const toggleCall = requests.find(item => item.url.indexOf('/wxapi/like/toggle') !== -1)
  assert.ok(toggleCall)
  assert.equal(toggleCall.method, 'POST')
  assert.equal(toggleCall.data.id, 1)
  toggleCall.success({ statusCode: 200, data: { code: 200, liked: false } })
  const reload = requests[requests.length - 1]
  assert.equal(reload.url.indexOf('/wxapi/like/list') !== -1, true)
  assert.equal(reload.data.pageNum, 1)
})

test('recommend hides the for-you rail when the api is not personalized', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js', '青禾体验同学')
  page.onLoad()
  assert.equal(requests[0].url.indexOf('/wxapi/food/list') !== -1, true)
  const forYouCall = requests.find(item => item.url.indexOf('/wxapi/recommend/foods/for-you') !== -1)
  assert.ok(forYouCall)
  forYouCall.success({ statusCode: 200, data: { code: 200, personalized: false, rows: foods(1, 9) } })
  assert.equal(page.data.forYouBatch.length, 0)
  assert.equal(page.data.forYouBatchCount, 0)
})

test('recommend does not request for-you when signed out', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js')
  page.onLoad()
  assert.equal(requests.length, 1)
  assert.equal(requests[0].url.indexOf('/wxapi/recommend/foods/for-you'), -1)
})

test('recommend cycles for-you batches without resetting list paging', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js', '青禾体验同学')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, total: 20, rows: foods(1, 10) } })
  requests[0].complete()
  const forYouCall = requests.find(item => item.url.indexOf('/wxapi/recommend/foods/for-you') !== -1)
  forYouCall.success({ statusCode: 200, data: { code: 200, personalized: true, rows: foods(101, 6) } })
  assert.equal(page.data.forYouVisible, false)
  assert.deepEqual(page.data.forYouBatch.map(item => item.foodId), [101, 102, 103])
  assert.equal(page.data.forYouBatchCount, 2)

  page.onReachBottom()
  assert.equal(page.data.forYouVisible, true)
  const requestCount = requests.length
  page.nextForYou()
  assert.deepEqual(page.data.forYouBatch.map(item => item.foodId), [104, 105, 106])
  assert.equal(page.data.foodList.length, 10)
  assert.equal(page.data.pageNum, 1)
  assert.equal(requests.length, requestCount)
})
