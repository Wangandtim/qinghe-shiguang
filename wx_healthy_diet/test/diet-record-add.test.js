const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const alias = require('../utils/food-search-alias')

function loadPage(nickName) {
  let page
  const requests = []
  const toasts = []
  const storage = new Map()
  if (nickName) storage.set('nickName', nickName)
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      request(options) { requests.push(options) },
      getStorageSync(key) { return storage.get(key) },
      setStorageSync(key, value) { storage.set(key, value) },
      showToast(options) { toasts.push(options.title) }
    },
    require(request) {
      if (request === '../../../utils/food-search-alias') return alias
      throw new Error('unexpected require ' + request)
    },
    setTimeout(callback) { callback(); return 1 },
    clearTimeout() {},
    Date,
    Number,
    String,
    Set
  }
  vm.runInNewContext(
    fs.readFileSync(path.join(__dirname, '..', 'pages', 'diet-record', 'diet-record-add', 'diet-record-add.js'), 'utf8'),
    context
  )
  page.setData = function (value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests, toasts }
}

function food(id, name) {
  return {
    foodId: id,
    foodName: name,
    foodNl: 60,
    foodDbz: 3,
    foodZf: 2,
    foodTs: 10,
    foodQw: 1,
    foodPic: '',
    foodType: '1'
  }
}

test('record add page shows recent, frequent and recommended foods before searching', () => {
  const { page, requests } = loadPage('青禾体验同学')
  page.onLoad()
  const recordCall = requests.find(item => item.url.indexOf('/wxapi/record/wxAllList') !== -1)
  const foodCall = requests.find(item => item.url.indexOf('/wxapi/food/list') !== -1)
  assert.ok(recordCall)
  assert.ok(foodCall)
  assert.equal(recordCall.data.pr, '青禾体验同学')

  // 接口按 create_time desc 返回，第一条即最近记录
  const rows = [
    food(9, '米饭'),
    food(1, '鸡蛋'),
    food(2, '苹果'),
    food(3, '香蕉'),
    food(4, '牛奶（全脂）'),
    food(4, '牛奶（全脂）'),
    food(4, '牛奶（全脂）')
  ]
  recordCall.success({ statusCode: 200, data: { code: 200, rows } })
  foodCall.success({
    statusCode: 200,
    data: { code: 200, rows: [food(4, '牛奶（全脂）'), food(9, '米饭'), food(2, '苹果'), food(10, '红薯')] }
  })

  assert.equal(page.data.suggestLoading, false)
  assert.equal(page.data.recentFoods.map(item => item.foodName).join(','), '米饭,鸡蛋,苹果,香蕉')
  assert.equal(page.data.frequentFoods.map(item => item.foodName).join(','), '牛奶（全脂）')
  assert.equal(page.data.recommendFoods.map(item => item.foodName).join(','), '红薯')
})

test('record add page auto-searches with the canonical milk alias', () => {
  const { page, requests } = loadPage('青禾体验同学')
  page.onLoad()
  page.getSearchBoxValue({ detail: { value: '纯牛奶' } })
  const searchCall = requests.filter(item => item.url.indexOf('/wxapi/food/wxAllList') !== -1).pop()
  assert.ok(searchCall)
  assert.equal(searchCall.data.foodName, '牛奶')
  assert.equal(page.data.searched, true)
})

test('record add page opens portion sheet and records with a quick weight', () => {
  const { page, requests } = loadPage('青禾体验同学')
  page.onLoad()
  page.data.swList = [food(4, '牛奶（全脂）')]
  page.data.searched = true
  page.openPortion({ currentTarget: { dataset: { foodId: 4 } } })
  assert.equal(page.data.showInput, true)
  assert.equal(page.data.foodWeight, '100')
  assert.equal(page.data.selectedFood.foodName, '牛奶（全脂）')

  page.selectWeight({ currentTarget: { dataset: { weight: 250 } } })
  assert.equal(page.data.foodWeight, '250')
  page.onSubmit()
  const post = requests.filter(item => item.method === 'POST').pop()
  assert.ok(post)
  assert.equal(post.url.indexOf('/wxapi/record') !== -1, true)
  assert.equal(post.data.foodZl, '250克')
  post.success({ statusCode: 200, data: { code: 200 } })
  assert.equal(page.data.showInput, false)
  assert.equal(page.data.recentFoods[0].foodName, '牛奶（全脂）')
})
