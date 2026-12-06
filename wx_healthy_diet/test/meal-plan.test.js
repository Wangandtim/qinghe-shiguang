const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

function loadPage(nickName) {
  let page
  const requests = []
  const navs = []
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      getStorageSync: key => key === 'nickName' ? (nickName || '') : '',
      request: options => requests.push(options),
      navigateTo: options => navs.push(options),
      showToast: () => {}
    },
    Date,
    encodeURIComponent
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', 'pages', 'dish', 'dish-list', 'dish-list.js'), 'utf8'), context)
  page.setData = function (value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests, navs }
}

function mealPlan() {
  return {
    profileComplete: true,
    profile: {
      nickName: '青禾餐单测试',
      sex: '男',
      age: 30,
      height: 172,
      weight: 60,
      activityLabel: '中度（每周3-5次）',
      goalLabel: '维持'
    },
    targets: { kcal: 2370, protein: 72, fat: 71, carb: 361, fiber: 30 },
    meals: [
      {
        mealType: '早餐', label: '早餐', time: '07:00-09:00', targetKcal: 660,
        target: { kcal: 660, protein: 20, fat: 20, carb: 101, fiber: 8 },
        dishes: [{ dishId: 1, name: '牛奶燕麦粥', pic: '/profile/upload/a.jpg', grams: 230, kcal: 231, protein: 9.7, fat: 7.4, carb: 33.1, fiber: 1.8, roleLabel: '' }],
        actual: { kcal: 660, protein: 23.0, fat: 14.9, carb: 111.0, fiber: 2.4 },
        note: ''
      },
      {
        mealType: '午餐', label: '午餐', time: '11:30-13:30', targetKcal: 950,
        target: { kcal: 950, protein: 29, fat: 28, carb: 144, fiber: 12 },
        dishes: [
          { dishId: 11, name: '番茄炒蛋', pic: '/profile/upload/b.jpg', grams: 310, kcal: 259, protein: 14.9, fat: 18.9, carb: 9.0, fiber: 0, roleLabel: '' },
          { dishId: 35, name: '杂粮饭', pic: '/profile/upload/c.jpg', grams: 380, kcal: 449, protein: 10.6, fat: 2.7, carb: 97.7, fiber: 3.0, roleLabel: '' }
        ],
        actual: { kcal: 916, protein: 29.3, fat: 31.4, carb: 132.4, fiber: 8.5 },
        note: ''
      },
      {
        mealType: '晚餐', label: '晚餐', time: '17:30-19:30', targetKcal: 760,
        target: { kcal: 760, protein: 23, fat: 23, carb: 116, fiber: 10 },
        dishes: [
          { dishId: 45, name: '清蒸鸡胸肉', pic: '/profile/upload/d.jpg', grams: 155, kcal: 179, protein: 36.9, fat: 2.9, carb: 1.4, fiber: 0.2, roleLabel: '主菜' },
          { dishId: 49, name: '水煮玉米', pic: '/profile/upload/e.jpg', grams: 200, kcal: 224, protein: 8.0, fat: 2.4, carb: 45.6, fiber: 5.8, roleLabel: '配菜' }
        ],
        actual: { kcal: 759, protein: 21.2, fat: 25.0, carb: 117.8, fiber: 14.1 },
        note: ''
      }
    ],
    note: '估算值，不构成医疗建议'
  }
}

function respondDaily(request, plan) {
  request.success({ statusCode: 200, data: { code: 200, data: plan } })
}

test('signed-out dish page does not request daily and keeps meal plan empty', () => {
  const { page, requests } = loadPage('')
  page.onShow()
  assert.equal(requests.length, 0)
  assert.equal(page.data.mealPlan, null)
})

test('incomplete profile keeps meal plan empty without guide card state', () => {
  const { page, requests } = loadPage('青禾体验同学')
  page.onShow()
  assert.equal(requests.length, 1)
  assert.equal(requests[0].url, 'http://127.0.0.1:8090/wxapi/meal/daily')
  respondDaily(requests[0], { profileComplete: false, missingFields: ['activityLevel', 'fitnessGoal'], meals: [] })
  assert.equal(page.data.mealPlan, null)
  assert.equal(page.data.mealGuide, undefined)
})

test('daily failure silently keeps meal plan empty', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  page.onShow()
  requests[0].fail({ errMsg: 'request:fail' })
  assert.equal(page.data.mealPlan, null)
})

test('complete profile renders three compact meal cards with targets and pictures', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  page.onShow()
  respondDaily(requests[0], mealPlan())
  const plan = page.data.mealPlan
  assert.equal(plan.profileComplete, true)
  assert.equal(plan.meals.length, 3)
  assert.equal(plan.targetChips.length, 5)
  assert.equal(plan.targetChips[0].sizeClass, 'third')
  assert.equal(plan.targetChips[3].sizeClass, 'half')
  assert.match(plan.profileLine, /172cm/)
  assert.match(plan.profileLine, /中度/)
  assert.equal(plan.meals[0].metrics.length, 5)
  assert.equal(plan.meals[0].dishes[0].picUrl, 'http://127.0.0.1:8090/profile/upload/a.jpg')
  assert.equal(plan.meals[2].dishes[0].roleLabel, '主菜')
  assert.equal(plan.meals[2].dishes[1].roleLabel, '配菜')
  assert.equal(plan.summary.length, 5)
  assert.equal(plan.summary.every(item => item.status === 'ok'), true)
  assert.equal(plan.summaryWarning, '')
})

test('daily summary totals match meal actuals and fiber is classified', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  page.onShow()
  respondDaily(requests[0], mealPlan())
  const summary = page.data.mealPlan.summary
  assert.equal(summary.find(item => item.key === 'kcal').actual, 2335)
  assert.equal(summary.find(item => item.key === 'protein').actual, 73.5)
  assert.equal(summary.find(item => item.key === 'fat').actual, 71.3)
  assert.equal(summary.find(item => item.key === 'carb').actual, 361.2)
  assert.equal(summary.find(item => item.key === 'fiber').actual, 25)
  assert.equal(summary.find(item => item.key === 'fiber').status, 'ok')
})

test('daily summary marks low fiber and exposes an explicit warning', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  const lowFiber = mealPlan()
  lowFiber.meals.forEach(meal => { meal.actual.fiber = 2 })
  page.onShow()
  respondDaily(requests[0], lowFiber)
  const fiber = page.data.mealPlan.summary.find(item => item.key === 'fiber')
  assert.equal(fiber.status, 'bad')
  assert.match(page.data.mealPlan.summaryWarning, /纤维不足/)
})

test('meal metrics include fiber and bar percent is clamped to 100', () => {
  const { page } = loadPage('青禾餐单测试')
  const meal = page.decorateMeal({
    targetKcal: 660,
    target: { kcal: 660, protein: 20, fat: 20, carb: 101, fiber: 8 },
    actual: { kcal: 700, protein: 25, fat: 18, carb: 90, fiber: 9 },
    dishes: []
  })
  assert.equal(meal.metrics.length, 5)
  assert.equal(meal.metrics.find(item => item.key === 'fiber').percent, 100)
  meal.metrics.forEach(item => assert.equal(item.percent <= 100, true))
})

test('refresh all meals sends a new nonce and keeps the plan until response', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  page.onShow()
  respondDaily(requests[0], mealPlan())
  page.refreshAllMeals()
  assert.equal(requests.length, 2)
  assert.equal(requests[1].url, 'http://127.0.0.1:8090/wxapi/meal/daily')
  assert.match(requests[1].data.nonce, /^refresh-/)
  assert.equal(page.data.mealPlan.meals.length, 3)
})

test('swap replaces only the requested meal and sends current dish ids', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  page.onShow()
  respondDaily(requests[0], mealPlan())
  const before = page.data.mealPlan.meals.map(meal => meal.dishes.map(dish => dish.dishId))

  page.swapMeal({ currentTarget: { dataset: { mealType: '午餐' } } })
  assert.equal(requests.length, 2)
  assert.equal(requests[1].url, 'http://127.0.0.1:8090/wxapi/meal/swap')
  assert.equal(requests[1].data.mealType, '午餐')
  assert.equal(requests[1].data.excludeDishIds, '11,35')
  assert.equal(requests[1].data.keepDishIds, '1,45,49')
  assert.equal(requests[1].data.keepPortions, '1,1,1')

  requests[1].success({
    statusCode: 200,
    data: {
      code: 200,
      data: {
        mealType: '午餐', label: '午餐', time: '11:30-13:30', targetKcal: 950,
        target: { kcal: 950, protein: 29, fat: 28, carb: 144, fiber: 12 },
        dishes: [
          { dishId: 15, name: '麻婆豆腐', pic: '/profile/upload/f.jpg', grams: 238, kcal: 274, protein: 19.5, fat: 19.3, carb: 7.1, fiber: 0, roleLabel: '' },
          { dishId: 35, name: '杂粮饭', pic: '/profile/upload/c.jpg', grams: 380, kcal: 449, protein: 10.6, fat: 2.7, carb: 97.7, fiber: 3.0, roleLabel: '' }
        ],
        actual: { kcal: 723, protein: 30.1, fat: 22.0, carb: 104.8, fiber: 3.0 },
        note: ''
      }
    }
  })
  const after = page.data.mealPlan.meals.map(meal => meal.dishes.map(dish => dish.dishId))
  assert.deepEqual(after[0], before[0])
  assert.deepEqual(after[1], [15, 35])
  assert.deepEqual(after[2], before[2])
  assert.equal(page.data.mealPlan.meals[1].mealType, '午餐')
  assert.equal(page.data.mealPlan.summary.length, 5)
  assert.match(page.data.mealPlan.summaryWarning, /纤维/)
})

test('compact meal rows render three meals with names, targets and kcal summary', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  const plan = mealPlan()
  plan.date = '2026-11-04'
  plan.meals[0].dishes.push(
    { dishId: 5, name: '酸奶水果杯', grams: 300, kcal: 230 },
    { dishId: 6, name: '水煮蛋', grams: 50, kcal: 72 },
    { dishId: 7, name: '凉拌黄瓜', grams: 150, kcal: 45 }
  )
  page.onShow()
  respondDaily(requests[0], plan)
  const compact = page.data.mealPlan.compactMeals
  assert.equal(compact.length, 3)
  assert.equal(compact[0].label, '早餐')
  assert.equal(compact[0].targetKcal, 660)
  assert.match(compact[0].dishText, /等4道/)
  assert.equal(compact[0].dishText.indexOf('酸奶水果杯') >= 0, true)
  assert.equal(page.data.mealPlan.summaryKcalActual, 2335)
  assert.equal(page.data.mealPlan.summaryKcalTarget, 2370)
  assert.match(page.data.mealPlan.compactProfileLine, /172cm · 60kg · 30岁 · 中度 · 维持/)
})

test('compact meal row tap navigates to meal-detail with date and nonce', () => {
  const { page, requests, navs } = loadPage('青禾餐单测试')
  const plan = mealPlan()
  plan.date = '2026-11-04'
  page.onShow()
  respondDaily(requests[0], plan)
  page.mealNonce = 'daily-abc'
  page.openMealDetail()
  assert.equal(navs.length, 1)
  assert.equal(navs[0].url, '/pages/dish/meal-detail/meal-detail?date=2026-11-04&nonce=daily-abc')
})

test('swapping one meal only replaces that compact row', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  page.onShow()
  respondDaily(requests[0], mealPlan())
  const before = page.data.mealPlan.compactMeals.map(item => item.dishText)
  page.swapMeal({ currentTarget: { dataset: { mealType: '晚餐' } } })
  requests[1].success({
    statusCode: 200,
    data: {
      code: 200,
      data: {
        mealType: '晚餐', label: '晚餐', time: '17:30-19:30', targetKcal: 760,
        target: { kcal: 760, protein: 23, fat: 23, carb: 116, fiber: 10 },
        dishes: [
          { dishId: 52, name: '黑椒香煎鸡胸', pic: '/profile/upload/g.jpg', grams: 92, kcal: 184 },
          { dishId: 55, name: '黑米杂粮饭', pic: '/profile/upload/h.jpg', grams: 165, kcal: 290 }
        ],
        actual: { kcal: 474, protein: 31, fat: 8, carb: 70, fiber: 5 },
        note: ''
      }
    }
  })
  const after = page.data.mealPlan.compactMeals.map(item => item.dishText)
  assert.equal(after[0], before[0])
  assert.equal(after[1], before[1])
  assert.match(after[2], /黑椒香煎鸡胸/)
  assert.equal(after[2].indexOf('清蒸鸡胸肉'), -1)
})

test('empty meal plan keeps compact rows unrendered', () => {
  const { page, requests } = loadPage('青禾餐单测试')
  page.onShow()
  requests[0].fail({ errMsg: 'request:fail' })
  assert.equal(page.data.mealPlan, null)
})
