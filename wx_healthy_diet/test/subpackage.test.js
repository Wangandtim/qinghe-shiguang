const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

const root = path.join(__dirname, '..')
const config = JSON.parse(fs.readFileSync(path.join(root, 'app.json'), 'utf8'))

test('analysis page and ec-canvas live in the normal subpackage', () => {
  const sub = (config.subPackages || []).find(item => item.root === 'package-analysis')
  assert.ok(sub, 'package-analysis subpackage is configured')
  assert.deepEqual(sub.pages, ['pages/diet-analysis/diet-analysis'])
  assert.equal(config.pages.includes('pages/diet-record/diet-analysis/diet-analysis'), false)
  assert.ok(fs.existsSync(path.join(root, 'package-analysis/pages/diet-analysis/diet-analysis.js')))
  assert.ok(fs.existsSync(path.join(root, 'package-analysis/pages/diet-analysis/diet-analysis.wxml')))
  assert.ok(fs.existsSync(path.join(root, 'package-analysis/components/ec-canvas/echarts.js')))
  assert.ok(fs.existsSync(path.join(root, 'package-analysis/components/ec-canvas/ec-canvas.js')))
  assert.equal(fs.existsSync(path.join(root, 'pages/diet-record/diet-analysis')), false)
  assert.equal(fs.existsSync(path.join(root, 'components/ec-canvas')), false)
})

test('subpackage imports and the only analysis entry use the new paths', () => {
  const analysisJs = fs.readFileSync(path.join(root, 'package-analysis/pages/diet-analysis/diet-analysis.js'), 'utf8')
  const analysisJson = fs.readFileSync(path.join(root, 'package-analysis/pages/diet-analysis/diet-analysis.json'), 'utf8')
  const entry = fs.readFileSync(path.join(root, 'pages/diet-record/diet-record/diet-record.js'), 'utf8')
  assert.match(analysisJs, /import \* as echarts from '\.\.\/\.\.\/components\/ec-canvas\/echarts'/)
  assert.match(analysisJson, /"ec-canvas": "\.\.\/\.\.\/components\/ec-canvas\/ec-canvas"/)
  assert.match(entry, /\/package-analysis\/pages\/diet-analysis\/diet-analysis/)
  assert.equal(entry.includes('/pages/diet-record/diet-analysis/diet-analysis'), false)
  assert.equal(entry.includes('/pages/ai-chat/ai-chat'), false)
})

function loadDishList(nickName) {
  let page
  const requests = []
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      getStorageSync: key => key === 'nickName' ? nickName : '',
      request: options => requests.push(options),
      navigateTo: () => {},
      showToast: () => {}
    },
    Date,
    encodeURIComponent
  }
  vm.runInNewContext(fs.readFileSync(path.join(root, 'pages/dish/dish-list/dish-list.js'), 'utf8'), context)
  page.setData = function (value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests }
}

function mealPlan() {
  const target = { kcal: 760, protein: 23, fat: 23, carb: 116, fiber: 10 }
  const actual = { kcal: 759, protein: 23, fat: 20.7, carb: 103.9, fiber: 13.5 }
  return {
    date: '2026-11-04',
    profileComplete: true,
    profile: { height: 172, weight: 60, age: 30, activityLabel: '中度（每周3-5次）', goalLabel: '维持' },
    targets: { kcal: 2370, protein: 72, fat: 71, carb: 361, fiber: 30 },
    meals: [
      { mealType: '早餐', label: '早餐', time: '07:00-09:00', targetKcal: 660, target, actual, dishes: [{ dishId: 1, name: '番茄鸡蛋面', pic: '', grams: 300, kcal: 430 }], note: '' },
      { mealType: '午餐', label: '午餐', time: '11:30-13:30', targetKcal: 950, target, actual, dishes: [{ dishId: 2, name: '回锅肉', pic: '', grams: 200, kcal: 500 }], note: '' },
      { mealType: '晚餐', label: '晚餐', time: '17:30-19:30', targetKcal: 760, target, actual, dishes: [{ dishId: 3, name: '黑米杂粮饭', pic: '', grams: 165, kcal: 290 }], note: '' }
    ]
  }
}

test('new account without activity and goal renders no meal block until profile is complete', () => {
  const { page, requests } = loadDishList('新账号验收')
  page.onShow()
  requests[0].success({
    statusCode: 200,
    data: { code: 200, data: { profileComplete: false, missingFields: ['activityLevel', 'fitnessGoal'], meals: [] } }
  })
  assert.equal(page.data.mealPlan, null)

  page.onShow()
  requests[1].success({ statusCode: 200, data: { code: 200, data: mealPlan() } })
  assert.equal(page.data.mealPlan.profileComplete, true)
  assert.equal(page.data.mealPlan.compactMeals.length, 3)
})
