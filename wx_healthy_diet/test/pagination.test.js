const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const root = path.join(__dirname, '..')
const searchAlias = require('../utils/food-search-alias')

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
      showModal: () => {},
      pageScrollTo: () => {},
      stopPullDownRefresh: () => {}
    },
    Date,
    Number,
    String,
    Set,
    Math,
    isFinite,
    encodeURIComponent,
    require(request) {
      if (request === '../../../utils/food-search-alias') return searchAlias
      throw new Error('unexpected require ' + request)
    }
  }
  vm.runInNewContext(fs.readFileSync(path.join(root, relativePath), 'utf8'), context)
  page.setData = function (value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests, toasts }
}

function rows(start, count) {
  return Array.from({ length: count }, (_, index) => ({
    foodId: start + index,
    foodName: '食物' + (start + index),
    foodNl: 50 + index,
    foodDbz: 3,
    foodZf: 2,
    foodPic: ''
  }))
}

test('food-list appends page 2, de-duplicates ids and stops when finished', () => {
  const { page, requests } = loadPage('pages/food/food-list/food-list.js')
  page.onLoad({ type: '1' })
  assert.equal(requests[0].data.foodType, '1')
  assert.equal(requests[0].data.pageNum, 1)
  assert.equal(requests[0].data.pageSize, 10)
  requests[0].success({ statusCode: 200, data: { code: 200, total: 15, rows: rows(1, 10) } })
  requests[0].complete()
  assert.equal(page.data.foodList.length, 10)

  page.onReachBottom()
  assert.equal(requests[1].data.pageNum, 2)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 15, rows: rows(10, 6) } })
  requests[1].complete()
  assert.equal(page.data.foodList.length, 15)
  assert.equal(new Set(page.data.foodList.map(item => item.foodId)).size, 15)
  assert.equal(page.data.finished, true)

  page.onReachBottom()
  assert.equal(requests.length, 2)
})

test('food-list failure keeps the old list and retries the same page', () => {
  const { page, requests } = loadPage('pages/food/food-list/food-list.js')
  page.onLoad({ type: '2' })
  requests[0].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(1, 10) } })
  requests[0].complete()
  page.onReachBottom()
  requests[1].fail({ errMsg: 'request:fail' })
  requests[1].complete()
  assert.equal(page.data.foodList.length, 10)
  assert.equal(page.data.error, '加载失败，点击重试')
  page.retryLoad()
  assert.equal(requests[2].data.pageNum, 2)
  assert.equal(page.data.error, '')
})

test('recommend resets on tab switch and appends the next page', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js')
  page.onLoad()
  assert.equal(requests[0].data.healthTag, '低脂')
  assert.equal(requests[0].data.pageNum, 1)
  requests[0].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(1, 10) } })
  requests[0].complete()
  assert.equal(page.data.foodList.length, 10)

  page.data.pageMode = 'scroll'
  page.swichNav({ currentTarget: { dataset: { current: 1 } } })
  assert.equal(requests[1].data.healthTag, '高蛋白')
  assert.equal(requests[1].data.pageNum, 1)
  assert.equal(page.data.foodList.length, 0)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(101, 10) } })
  requests[1].complete()

  page.onReachBottom()
  assert.equal(requests[2].data.healthTag, '高蛋白')
  assert.equal(requests[2].data.pageNum, 2)
  requests[2].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(111, 10) } })
  requests[2].complete()
  assert.equal(page.data.foodList.length, 20)
  assert.equal(page.data.finished, true)
  page.onReachBottom()
  assert.equal(requests.length, 3)
})

test('food-search resets on a new keyword and appends page 2', () => {
  const { page, requests } = loadPage('pages/search/food-search/food-search.js')
  page.data.searchValue = '鸡蛋'
  page.onSearch()
  assert.equal(requests[0].data.foodName, '鸡蛋')
  assert.equal(requests[0].data.pageNum, 1)
  requests[0].success({ statusCode: 200, data: { code: 200, total: 15, rows: rows(1, 10) } })
  requests[0].complete()
  page.onReachBottom()
  assert.equal(requests[1].data.pageNum, 2)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 15, rows: rows(11, 5) } })
  requests[1].complete()
  assert.equal(page.data.swList.length, 15)
  assert.equal(page.data.finished, true)

  page.data.searchValue = '牛奶'
  page.onSearch()
  assert.equal(requests[2].data.foodName, '牛奶')
  assert.equal(requests[2].data.pageNum, 1)
  assert.equal(page.data.swList.length, 0)
})

test('food-search maps the old pure-milk alias to the canonical milk name', () => {
  const { page, requests } = loadPage('pages/search/food-search/food-search.js')
  page.data.searchValue = '纯牛奶'
  page.onSearch()
  assert.equal(requests[0].data.foodName, '牛奶')
})

test('recommend-search paginates food list by calorie range', () => {
  const { page, requests } = loadPage('pages/search/recommend-search/recommend-search.js')
  page.data.searchValue = '500'
  page.onSearch()
  assert.equal(requests[0].url.indexOf('/wxapi/food/list') !== -1, true)
  assert.equal(requests[0].data.minNl, 450)
  assert.equal(requests[0].data.maxNl, 550)
  assert.equal(requests[0].data.pageNum, 1)
  requests[0].success({ statusCode: 200, data: { code: 200, total: 12, rows: rows(1, 10) } })
  requests[0].complete()
  page.onReachBottom()
  assert.equal(requests[1].data.pageNum, 2)
  assert.equal(requests[1].data.minNl, 450)
  assert.equal(requests[1].data.maxNl, 550)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 12, rows: rows(11, 2) } })
  requests[1].complete()
  assert.equal(page.data.swList.length, 12)
  assert.equal(page.data.finished, true)
  page.onReachBottom()
  assert.equal(requests.length, 2)
})

test('recommend-search rejects invalid calorie input', () => {
  const { page, requests } = loadPage('pages/search/recommend-search/recommend-search.js')
  page.data.searchValue = 'abc'
  page.onSearch()
  assert.equal(requests.length, 0)
  assert.equal(page.data.searched, false)
})

test('collection appends page 2 for the signed-in user', () => {
  const { page, requests } = loadPage('pages/mine/collection/collection.js', '青禾体验同学')
  page.onLoad()
  assert.equal(requests[0].data.pr, '青禾体验同学')
  assert.equal(requests[0].data.pageNum, 1)
  requests[0].success({ statusCode: 200, data: { code: 200, total: 12, rows: rows(1, 10) } })
  requests[0].complete()
  page.onReachBottom()
  assert.equal(requests[1].data.pageNum, 2)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 12, rows: rows(11, 2) } })
  requests[1].complete()
  assert.equal(page.data.foodList.length, 12)
  assert.equal(page.data.finished, true)
  page.onReachBottom()
  assert.equal(requests.length, 2)
})

test('recommend pager replaces pages and respects first/last boundaries', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(1, 10) } })
  requests[0].complete()
  assert.equal(page.data.pageMode, 'page')
  assert.equal(page.data.pageCount, 3)
  assert.equal(page.data.pageNum, 1)
  assert.equal(page.data.foodList.length, 10)
  assert.equal(page.data.finished, false)

  page.goPrev()
  assert.equal(requests.length, 1)
  assert.equal(page.data.pageNum, 1)

  page.goNext()
  assert.equal(requests[1].data.pageNum, 2)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(11, 10) } })
  requests[1].complete()
  assert.equal(page.data.pageNum, 2)
  assert.equal(page.data.foodList.length, 10)
  assert.equal(page.data.foodList[0].foodId, 11)
  assert.equal(page.data.finished, false)

  page.goNext()
  assert.equal(requests[2].data.pageNum, 3)
  requests[2].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(21, 5) } })
  requests[2].complete()
  assert.equal(page.data.pageNum, 3)
  assert.equal(page.data.foodList.length, 5)
  assert.equal(page.data.finished, true)
  const requestCount = requests.length
  page.goNext()
  assert.equal(requests.length, requestCount)

  page.goPrev()
  assert.equal(requests[requestCount].data.pageNum, 2)
  requests[requestCount].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(11, 10) } })
  requests[requestCount].complete()
  assert.equal(page.data.pageNum, 2)
})

test('recommend pager keeps mode and resets page on tab switch', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(1, 10) } })
  requests[0].complete()
  page.goNext()
  requests[1].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(11, 10) } })
  requests[1].complete()
  assert.equal(page.data.pageNum, 2)

  page.swichNav({ currentTarget: { dataset: { current: 1 } } })
  assert.equal(page.data.pageMode, 'page')
  assert.equal(requests[2].data.pageNum, 1)
  assert.equal(requests[2].data.healthTag, '高蛋白')
  requests[2].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(101, 10) } })
  requests[2].complete()
  assert.equal(page.data.pageNum, 1)
  assert.equal(page.data.pageMode, 'page')
})

test('recommend pager failure keeps the old page and retries the pending page', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, total: 25, rows: rows(1, 10) } })
  requests[0].complete()
  page.goNext()
  requests[1].fail({ errMsg: 'request:fail' })
  requests[1].complete()
  assert.equal(page.data.pageNum, 1)
  assert.equal(page.data.foodList.length, 10)
  assert.equal(page.data.error, '加载失败，点击重试')
  page.retryLoad()
  assert.equal(requests[2].data.pageNum, 2)
})

test('recommend pager jump validates and loads the target page', () => {
  const { page, requests, toasts } = loadPage('pages/recommend/recommend.js')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, total: 30, rows: rows(1, 10) } })
  requests[0].complete()
  assert.equal(page.data.pageCount, 3)

  page.onPageInput({ detail: { value: '2' } })
  page.jumpPage()
  assert.equal(requests[1].data.pageNum, 2)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 30, rows: rows(11, 10) } })
  requests[1].complete()
  assert.equal(page.data.pageNum, 2)

  page.onPageInput({ detail: { value: '9' } })
  page.jumpPage()
  assert.equal(requests.length, 2)
  assert.equal(toasts[toasts.length - 1].title.indexOf('1-3') !== -1, true)
  assert.equal(page.data.pageNum, 2)

  page.onPageInput({ detail: { value: '0' } })
  page.jumpPage()
  assert.equal(requests.length, 2)

  page.onPageInput({ detail: { value: '2' } })
  page.jumpPage()
  assert.equal(requests.length, 2)
})

test('recommend scroll mode appends pages and switching back resets to page 1', () => {
  const { page, requests } = loadPage('pages/recommend/recommend.js')
  page.onLoad()
  requests[0].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(1, 10) } })
  requests[0].complete()

  page.toggleMode()
  assert.equal(page.data.pageMode, 'scroll')
  assert.equal(requests[1].data.pageNum, 1)
  requests[1].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(1, 10) } })
  requests[1].complete()
  assert.equal(page.data.pageCount, 2)

  page.onReachBottom()
  assert.equal(requests[2].data.pageNum, 2)
  requests[2].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(11, 10) } })
  requests[2].complete()
  assert.equal(page.data.foodList.length, 20)
  assert.equal(page.data.finished, true)

  page.toggleMode()
  assert.equal(page.data.pageMode, 'page')
  assert.equal(requests[3].data.pageNum, 1)
  requests[3].success({ statusCode: 200, data: { code: 200, total: 20, rows: rows(1, 10) } })
  requests[3].complete()
  assert.equal(page.data.pageNum, 1)
  assert.equal(page.data.foodList.length, 10)
  assert.equal(page.data.pageCount, 2)
})
