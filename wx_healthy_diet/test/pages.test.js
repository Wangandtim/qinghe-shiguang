const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')
const { spawnSync } = require('node:child_process')
process.env.TZ = 'Asia/Shanghai'

function loadPage(file, nickname = '') {
  let page
  const requests = []
  class FixedDate extends Date {
    constructor(...args) { super(...(args.length ? args : ['2026-10-28T16:30:00Z'])) }
  }
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: { getStorageSync: () => nickname, request: options => requests.push(options) },
    Date: FixedDate, console
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', 'pages', file + '.js'), 'utf8'), context)
  page.setData = function(value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests }
}

test('home connects real food data to the shared API and handles completion', () => {
  const { page, requests } = loadPage('index/index')
  page.getFeaturedFoods()
  assert.equal(page.data.loadingFoods, true)
  assert.equal(requests[0].url, 'http://127.0.0.1:8090/wxapi/food/list')
  requests[0].success({ statusCode: 200, data: { code: 200, rows: [{ foodId: 1 }] } })
  requests[0].complete()
  assert.equal(page.data.featuredFoods[0].foodId, 1)
  assert.equal(page.data.loadingFoods, false)
})

test('fruit and meat routes select the food category used by the database', () => {
  const { page, requests } = loadPage('food/food-list/food-list')
  page.setPageContent('3')
  assert.equal(page.data.type, '水果')
  assert.equal(requests[0].data.foodType, '5')
  page.setPageContent('5')
  assert.equal(page.data.type, '肉类')
  assert.equal(requests[1].data.foodType, '3')
})

test('signed-out records clear stale data and do not request another user history', () => {
  const { page, requests } = loadPage('diet-record/diet-record/diet-record')
  page.data.foodList = [{ foodId: 1 }]
  page.data.totalCalories = 500
  page.checkLogin()
  assert.equal(page.data.isLogin, false)
  assert.equal(page.data.foodList.length, 0)
  assert.equal(page.data.totalCalories, 0)
  assert.equal(requests.length, 0)
})

test('nutrition uses the local day at midnight and preserves decimal food weights', () => {
  const { page } = loadPage('diet-record/diet-record/diet-record')
  page.calculateLatestNutrition([
    { createTime: '2026-10-29 00:15:00', foodZl: '50.5', foodNl: '200', foodTs: 10 },
    { createTime: '2026-10-28 23:00:00', foodZl: '100', foodNl: '800' }
  ])
  assert.equal(page.data.hasToday, true)
  assert.equal(page.data.totalCalories, 101)
  assert.equal(page.data.totalCarbs, 5)
  assert.equal(page.data.totalProtein, 0)
})

test('records with missing dates do not crash grouping or nutrition', () => {
  const { page } = loadPage('diet-record/diet-record/diet-record')
  page.groupFoodListByDate([{ createTime: null }])
  page.calculateLatestNutrition([{ createTime: null }])
  assert.equal(page.data.groupedFoodList.length, 0)
  assert.equal(page.data.totalCalories, 0)
})

test('all configured pages exist and JavaScript parses', () => {
  const root = path.join(__dirname, '..')
  const config = JSON.parse(fs.readFileSync(path.join(root, 'app.json'), 'utf8'))
  const routes = config.pages.slice()
  for (const sub of config.subPackages || []) {
    for (const page of sub.pages) routes.push(sub.root + '/' + page)
  }
  for (const route of routes) {
    assert.ok(fs.existsSync(path.join(root, route + '.wxml')), route)
    const source = fs.readFileSync(path.join(root, route + '.js'), 'utf8')
    const result = spawnSync(process.execPath, ['--check', '--input-type=module'], { input: source, encoding: 'utf8' })
    assert.equal(result.status, 0, route + ': ' + result.stderr)
  }
})

test('all static navigation routes are registered in main package or subpackages', () => {
  const root = path.join(__dirname, '..')
  const config = JSON.parse(fs.readFileSync(path.join(root, 'app.json'), 'utf8'))
  const registered = new Set(config.pages)
  for (const sub of config.subPackages || []) {
    for (const page of sub.pages) registered.add(sub.root + '/' + page)
  }
  const missing = []
  function walk(dir) {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      if (['node_modules', 'test', '.git', 'unpackage'].includes(entry.name)) continue
      const full = path.join(dir, entry.name)
      if (entry.isDirectory()) walk(full)
      else if (/\.(js|wxml)$/.test(entry.name)) checkFile(full)
    }
  }
  function checkFile(file) {
    const lines = fs.readFileSync(file, 'utf8').split(/\r?\n/)
    lines.forEach((text, index) => {
      for (const match of text.matchAll(/url\s*:\s*['"`](\/[^'"`]+)['"`]/g)) check(match[1], file, index + 1)
      for (const match of text.matchAll(/<navigator[^>]*\burl=["']([^"']+)["']/g)) check(match[1], file, index + 1)
    })
  }
  function check(route, file, line) {
    const clean = route.split('?')[0]
    if (!clean.startsWith('/') || clean.includes('{{')) return
    if (!registered.has(clean.slice(1))) missing.push(clean + ' <- ' + path.relative(root, file) + ':' + line)
  }
  walk(root)
  assert.deepEqual(missing, [])
})

test('custom navigation switches pages and restores the correct active item', () => {
  let component
  let navigated
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../custom-tab-bar/index.js'), 'utf8'), {
    Component(value) { component = value },
    getCurrentPages: () => [{ route: 'pages/recommend/recommend' }],
    wx: { switchTab(options) { navigated = options.url; options.success() } }
  })
  const bar = { data: component.data, ...component.methods, setData(value) { Object.assign(this.data, value) } }
  bar.syncSelected()
  assert.equal(bar.data.selected, 2)
  bar.switchTab({ currentTarget: { dataset: { index: 1 } } })
  assert.equal(navigated, '/pages/diet-record/diet-record/diet-record')
  assert.equal(bar.data.selected, 1)
  const config = JSON.parse(fs.readFileSync(path.join(__dirname, '../project.config.json'), 'utf8'))
  assert.equal(config.setting.ignoreDevUnusedFiles, false)
  for (const item of bar.data.list) {
    assert.ok(fs.existsSync(path.join(__dirname, '../static/navigation', item.icon + '-on.png')))
    assert.ok(fs.existsSync(path.join(__dirname, '../static/navigation', item.icon + '-off.png')))
  }
})
