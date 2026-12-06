const app = getApp()

Page({
  data: {
    domain: app.globalData.domain,
    mealTabs: ['全部', '早餐', '午餐', '晚餐', '加餐'],
    currentTab: 0,
    dishList: [],
    loading: false,
    pageNum: 1,
    pageSize: 20,
    total: 0,
    finished: false,
    mealPlan: null,
    forYouDishes: [],
    forYouBatch: [],
    forYouIndex: 0,
    forYouBatchCount: 0,
    forYouVisible: false
  },

  onLoad() {
    this.getDishList(true)
    this.loadForYou()
  },

  onShow() {
    // 从菜品详情返回时刷新个性化推荐，首次 onShow 不重复请求
    if (this.shownOnce && this.data.forYouVisible) this.loadForYou()
    this.shownOnce = true
    const nickName = wx.getStorageSync('nickName')
    const date = formatLocalDate(new Date())
    const cache = app.globalData.mealPlanCache
    if (app.globalData.mealPlanDirty && nickName && cache && cache.userNk === nickName && cache.date === date && cache.plan) {
      app.globalData.mealPlanDirty = false
      this.setData({ mealPlan: this.applySummary(cache.plan) })
      return
    }
    this.loadMealPlan()
  },

  switchMeal(event) {
    const index = Number(event.currentTarget.dataset.index)
    if (index === this.data.currentTab) return
    this.setData({
      currentTab: index,
      dishList: [],
      pageNum: 1,
      finished: false,
      forYouVisible: false
    })
    this.getDishList(true)
  },

  loadForYou() {
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) return
    wx.request({
      url: app.globalData.domain + '/wxapi/recommend/dishes/for-you',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        userNk: nickName,
        pageNum: 1,
        pageSize: 9
      },
      success: res => {
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200 || !res.data.personalized) {
          this.setData({ forYouDishes: [], forYouBatch: [], forYouBatchCount: 0 })
          return
        }
        const rows = (res.data.rows || []).map(dish => Object.assign({}, dish, {
          picUrl: resolvePic(dish.dishPic)
        }))
        if (!rows.length) {
          this.setData({ forYouDishes: [], forYouBatch: [], forYouBatchCount: 0 })
          return
        }
        this.setData({
          forYouDishes: rows,
          forYouIndex: 0,
          forYouBatchCount: Math.ceil(rows.length / 3),
          forYouBatch: rows.slice(0, 3)
        })
      },
      fail: () => this.setData({ forYouDishes: [], forYouBatch: [], forYouBatchCount: 0 })
    })
  },

  nextForYou() {
    if (!this.data.forYouDishes.length || this.data.forYouBatchCount <= 1) return
    const next = (this.data.forYouIndex + 1) % this.data.forYouBatchCount
    this.setData({
      forYouIndex: next,
      forYouBatch: this.data.forYouDishes.slice(next * 3, next * 3 + 3)
    })
  },

  getDishList(reset) {
    if (this.data.loading) return
    const mealType = this.data.mealTabs[this.data.currentTab]
    const pageNum = reset ? 1 : this.data.pageNum + 1
    this.setData({ loading: true })
    wx.request({
      url: app.globalData.domain + '/wxapi/dish/list',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        pageNum,
        pageSize: this.data.pageSize,
        mealType: mealType === '全部' ? '' : mealType
      },
      success: res => {
        if (res.statusCode === 200 && res.data.code === 200) {
          const rows = res.data.rows || []
          const dishList = reset ? rows : this.data.dishList.concat(rows)
          const total = res.data.total || 0
          this.setData({
            dishList,
            pageNum,
            total,
            finished: dishList.length >= total
          })
        } else if (reset) {
          this.setData({ dishList: [], total: 0, finished: true })
        }
      },
      fail: () => {
        if (reset) this.setData({ dishList: [], total: 0, finished: true })
      },
      complete: () => this.setData({ loading: false })
    })
  },

  loadMealPlan() {
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) {
      this.setData({ mealPlan: null })
      return
    }
    const date = formatLocalDate(new Date())
    const nonce = this.mealNonce || ''
    wx.request({
      url: app.globalData.domain + '/wxapi/meal/daily',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        userNk: nickName,
        date,
        nonce
      },
      success: res => {
        const data = res.statusCode === 200 && res.data && res.data.code === 200
          ? res.data.data
          : null
        if (data && data.profileComplete && data.meals && data.meals.length === 3) {
          const plan = this.decoratePlan(data)
          this.setData({ mealPlan: plan })
          this.cachePlan(plan, date, nickName, false)
        } else {
          this.setData({ mealPlan: null })
        }
      },
      fail: () => this.setData({ mealPlan: null })
    })
  },

  decoratePlan(data) {
    const profile = data.profile || {}
    const targets = data.targets || {}
    const profileLine = [
      profile.height ? profile.height + 'cm' : '',
      profile.weight ? profile.weight + 'kg' : '',
      profile.age ? profile.age + '岁' : '',
      profile.activityLabel || '',
      profile.goalLabel || ''
    ].filter(Boolean).join(' · ')
    const targetChips = [
      { key: 'kcal', label: '热量', value: (targets.kcal || 0) + 'kcal' },
      { key: 'protein', label: '蛋白', value: (targets.protein || 0) + 'g' },
      { key: 'fat', label: '脂肪', value: (targets.fat || 0) + 'g' },
      { key: 'carb', label: '碳水', value: (targets.carb || 0) + 'g' },
      { key: 'fiber', label: '纤维', value: (targets.fiber || 0) + 'g' }
    ].map((chip, index) => Object.assign(chip, { sizeClass: index < 3 ? 'third' : 'half' }))
    data.profileComplete = true
    data.profileLine = profileLine
    data.targetChips = targetChips
    data.meals = (data.meals || []).map(meal => this.decorateMeal(meal))
    return this.applySummary(data)
  },

  decorateMeal(meal) {
    const target = meal.target || {}
    const actual = meal.actual || {}
    const metrics = [
      { key: 'kcal', label: '热量', unit: 'kcal', actual: actual.kcal || 0, target: target.kcal || meal.targetKcal || 0 },
      { key: 'protein', label: '蛋白', unit: 'g', actual: actual.protein || 0, target: target.protein || 0 },
      { key: 'fat', label: '脂肪', unit: 'g', actual: actual.fat || 0, target: target.fat || 0 },
      { key: 'carb', label: '碳水', unit: 'g', actual: actual.carb || 0, target: target.carb || 0 },
      { key: 'fiber', label: '纤维', unit: 'g', actual: actual.fiber || 0, target: target.fiber || 0 }
    ].map(metric => {
      const percent = metric.target > 0
        ? Math.max(0, Math.min(100, Math.round(metric.actual / metric.target * 100)))
        : 0
      return Object.assign(metric, { percent })
    })
    meal.targetKcal = meal.targetKcal || target.kcal || 0
    meal.metrics = metrics
    meal.dishes = (meal.dishes || []).map(dish => Object.assign({}, dish, {
      picUrl: resolvePic(dish.pic)
    }))
    return meal
  },

  applySummary(plan) {
    const targets = plan.targets || {}
    const total = { kcal: 0, protein: 0, fat: 0, carb: 0, fiber: 0 }
    plan.meals.forEach(meal => {
      const actual = meal.actual || {}
      total.kcal += Number(actual.kcal || 0)
      total.protein += Number(actual.protein || 0)
      total.fat += Number(actual.fat || 0)
      total.carb += Number(actual.carb || 0)
      total.fiber += Number(actual.fiber || 0)
    })
    const summary = [
      { key: 'kcal', label: '热量', unit: 'kcal', kind: 'kcal', actual: total.kcal, target: Number(targets.kcal || 0) },
      { key: 'protein', label: '蛋白', unit: 'g', kind: 'macro', actual: total.protein, target: Number(targets.protein || 0) },
      { key: 'fat', label: '脂肪', unit: 'g', kind: 'macro', actual: total.fat, target: Number(targets.fat || 0) },
      { key: 'carb', label: '碳水', unit: 'g', kind: 'macro', actual: total.carb, target: Number(targets.carb || 0) },
      { key: 'fiber', label: '纤维', unit: 'g', kind: 'fiber', actual: total.fiber, target: Number(targets.fiber || 0) }
    ].map(item => {
      const deviation = item.target > 0 ? (item.actual - item.target) / item.target : 0
      let status = 'ok'
      if (item.kind === 'fiber') {
        if (item.target > 0 && item.actual < item.target * 0.6) status = 'bad'
        else if (item.target > 0 && item.actual < item.target * 0.8) status = 'warn'
      } else if (item.kind === 'kcal') {
        const abs = Math.abs(deviation)
        if (abs > 0.15) status = 'bad'
        else if (abs > 0.10) status = 'warn'
      } else {
        const abs = Math.abs(deviation)
        if (abs > 0.25) status = 'bad'
        else if (abs > 0.15) status = 'warn'
      }
      const sign = deviation >= 0 ? '+' : ''
      return Object.assign(item, {
        status,
        deviationText: item.target > 0 ? sign + Math.round(deviation * 100) + '%' : '—'
      })
    })
    const warnings = summary
      .filter(item => item.status !== 'ok')
      .map(item => item.label + ' ' + item.deviationText)
    const fiberLow = summary.some(item => item.key === 'fiber' && item.status !== 'ok')
    plan.summary = summary
    plan.summaryWarning = warnings.length
      ? '受餐品库限制，实际与目标存在偏差：' + warnings.join('、') + (fiberLow ? '；纤维不足' : '')
      : ''
    plan.compactMeals = plan.meals.map(meal => {
      const names = (meal.dishes || []).map(dish => dish.name).filter(Boolean)
      const shown = names.slice(0, 3).join(' · ')
      const dishText = names.length > 3 ? shown + ' 等' + names.length + '道' : shown
      return {
        mealType: meal.mealType,
        label: meal.label,
        targetKcal: meal.targetKcal || 0,
        dishText
      }
    })
    const profile = plan.profile || {}
    plan.compactProfileLine = [
      profile.height ? profile.height + 'cm' : '',
      profile.weight ? profile.weight + 'kg' : '',
      profile.age ? profile.age + '岁' : '',
      String(profile.activityLabel || '').split('（')[0],
      profile.goalLabel || ''
    ].filter(Boolean).join(' · ')
    plan.summaryKcalActual = Math.round(summary[0].actual)
    plan.summaryKcalTarget = summary[0].target
    return plan
  },

  refreshAllMeals() {
    if (!this.data.mealPlan) return
    this.mealNonce = 'refresh-' + Date.now()
    this.loadMealPlan()
  },

  swapMeal(event) {
    const mealType = event.currentTarget.dataset.mealType
    const nickName = wx.getStorageSync('nickName')
    const plan = this.data.mealPlan
    if (!nickName || !plan || !mealType) return
    const current = plan.meals.find(meal => meal.mealType === mealType)
    const excludeDishIds = current
      ? current.dishes.map(dish => dish.dishId).join(',')
      : ''
    const otherDishes = plan.meals
      .filter(meal => meal.mealType !== mealType)
      .reduce((all, meal) => all.concat(meal.dishes), [])
    const keepDishIds = otherDishes.map(dish => dish.dishId).join(',')
    const keepPortions = otherDishes.map(dish => dish.portion || 1).join(',')
    const nonce = 'swap-' + Date.now()
    const date = formatLocalDate(new Date())
    wx.request({
      url: app.globalData.domain + '/wxapi/meal/swap',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        userNk: nickName,
        date,
        mealType,
        nonce,
        excludeDishIds,
        keepDishIds,
        keepPortions
      },
      success: res => {
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200 || !res.data.data) {
          return
        }
        const swapped = this.decorateMeal(res.data.data)
        if (!swapped.dishes || !swapped.dishes.length) return
        const meals = plan.meals.map(meal => meal.mealType === swapped.mealType ? swapped : meal)
        const next = this.applySummary(Object.assign({}, plan, { meals }))
        this.setData({ mealPlan: next })
        this.cachePlan(next, date, nickName, false)
      },
      fail: () => {}
    })
  },

  cachePlan(plan, date, nickName, dirty) {
    if (!plan || !nickName) return
    app.globalData.mealPlanCache = {
      userNk: nickName,
      date,
      updatedAt: Date.now(),
      plan
    }
    app.globalData.mealPlanDirty = !!dirty
  },

  openDish(event) {
    const dishId = event.currentTarget.dataset.dishId
    if (dishId) {
      wx.navigateTo({ url: '/pages/dish/dish-details/dish-details?id=' + dishId })
    }
  },

  openMealDetail() {
    const plan = this.data.mealPlan
    if (!plan) return
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) return
    const date = plan.date || formatLocalDate(new Date())
    const nonce = this.mealNonce || ''
    const url = '/pages/dish/meal-detail/meal-detail?date=' + date + '&nonce=' + encodeURIComponent(nonce)
    wx.navigateTo({
      url,
      fail: () => wx.showToast({ title: '页面打开失败，请稍后重试', icon: 'none' })
    })
  },

  retry() {
    this.setData({ finished: false })
    this.getDishList(true)
  },

  onReachBottom() {
    if (!this.data.forYouVisible) {
      this.setData({ forYouVisible: true })
      this.loadForYou()
    }
    if (!this.data.loading && !this.data.finished) {
      this.getDishList(false)
    }
  }
})

function resolvePic(pic) {
  const value = String(pic || '').trim()
  if (!value) return '/static/brand/qinghe.png'
  if (value.indexOf('/static/') === 0) return value
  if (/^https?:\/\//.test(value)) return value
  return value.charAt(0) === '/' ? app.globalData.domain + value : app.globalData.domain + '/' + value
}

function formatLocalDate(date) {
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${date.getFullYear()}-${month < 10 ? '0' + month : month}-${day < 10 ? '0' + day : day}`
}
