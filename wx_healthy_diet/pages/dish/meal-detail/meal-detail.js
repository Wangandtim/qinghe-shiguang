const app = getApp()

Page({
  data: {
    domain: app.globalData.domain,
    date: '',
    nonce: '',
    loading: false,
    errorTitle: '',
    errorDesc: '',
    canRetry: false,
    needProfile: false,
    plan: null
  },

  onLoad(options) {
    const date = options.date || formatLocalDate(new Date())
    const nonce = options.nonce ? decodeURIComponent(options.nonce) : ''
    this.planDirty = false
    this.setData({ date, nonce })
    this.loadPlan()
  },

  loadPlan() {
    if (this.data.loading) return
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) {
      this.setData({
        plan: null,
        loading: false,
        errorTitle: '请先登录',
        errorDesc: '登录后才能在菜品页生成专属三餐。',
        canRetry: false,
        needProfile: false
      })
      return
    }
    this.setData({ loading: true, plan: null, errorTitle: '', errorDesc: '', canRetry: false, needProfile: false })
    wx.request({
      url: app.globalData.domain + '/wxapi/meal/daily',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        userNk: nickName,
        date: this.data.date,
        nonce: this.data.nonce
      },
      success: res => {
        const data = res.statusCode === 200 && res.data && res.data.code === 200
          ? res.data.data
          : null
        if (!data) {
          this.setData({
            plan: null,
            errorTitle: '三餐服务返回异常',
            errorDesc: '请稍后重试，或返回菜品列表重新选择。',
            canRetry: true
          })
          return
        }
        if (!data.profileComplete) {
          const missing = data.missingFields && data.missingFields.length
            ? '缺少：' + data.missingFields.join('、')
            : '请补齐身高、体重、年龄、活动量和目标。'
          this.setData({
            plan: null,
            errorTitle: '请先完善个人资料',
            errorDesc: missing,
            canRetry: false,
            needProfile: true
          })
          return
        }
        if (!data.meals || data.meals.length !== 3) {
          this.setData({
            plan: null,
            errorTitle: '三餐搭配暂不可用',
            errorDesc: '换一套搭配试试，或返回菜品列表重新选择。',
            canRetry: true
          })
          return
        }
        const plan = this.decoratePlan(data)
        this.setData({ plan })
        this.cachePlan(plan, this.planDirty === true)
        this.planDirty = false
      },
      fail: () => this.setData({
        plan: null,
        errorTitle: '无法连接三餐服务',
        errorDesc: '请检查后端是否启动，然后重试。',
        canRetry: true
      }),
      complete: () => this.setData({ loading: false })
    })
  },

  decoratePlan(data) {
    const profile = data.profile || {}
    const profileLine = [
      profile.height ? profile.height + 'cm' : '',
      profile.weight ? profile.weight + 'kg' : '',
      profile.age ? profile.age + '岁' : '',
      profile.activityLabel || '',
      profile.goalLabel || ''
    ].filter(Boolean).join(' · ')
    data.profileLine = profileLine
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
      return Object.assign(metric, {
        percent,
        actualText: formatNumber(metric.actual),
        targetText: formatNumber(metric.target)
      })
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
        // JS 浮点累加会产生 88.69999999999999 这类长小数，展示前统一格式化为最多 1 位小数
        actualText: formatNumber(item.actual),
        targetText: formatNumber(item.target),
        deviationText: item.target > 0 ? sign + Math.round(deviation * 100) + '%' : '—'
      })
    })
    const warnings = summary
      .filter(item => item.status !== 'ok')
      .map(item => item.label + ' ' + item.deviationText)
    const fiberLow = summary.some(item => item.key === 'fiber' && item.status !== 'ok')
    plan.summary = summary
    plan.summaryKcalActual = Math.round(summary[0].actual)
    plan.summaryKcalTarget = summary[0].target
    plan.summaryWarning = warnings.length
      ? '受餐品库限制，实际与目标存在偏差：' + warnings.join('、') + (fiberLow ? '；纤维不足' : '')
      : ''
    return plan
  },

  swapMeal(event) {
    const mealType = event.currentTarget.dataset.mealType
    const plan = this.data.plan
    const nickName = wx.getStorageSync('nickName')
    if (!mealType || !plan || !nickName || this.data.loading) return
    const current = plan.meals.find(meal => meal.mealType === mealType)
    const excludeDishIds = current
      ? current.dishes.map(dish => dish.dishId).join(',')
      : ''
    const otherDishes = plan.meals
      .filter(meal => meal.mealType !== mealType)
      .reduce((all, meal) => all.concat(meal.dishes), [])
    const keepDishIds = otherDishes.map(dish => dish.dishId).join(',')
    const keepPortions = otherDishes.map(dish => dish.portion || 1).join(',')
    this.setData({ loading: true })
    wx.request({
      url: app.globalData.domain + '/wxapi/meal/swap',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        userNk: nickName,
        date: this.data.date,
        mealType,
        nonce: 'swap-' + Date.now(),
        excludeDishIds,
        keepDishIds,
        keepPortions
      },
      success: res => {
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200 || !res.data.data) {
          wx.showToast({ title: '换一换失败，请重试', icon: 'none' })
          return
        }
        const swapped = this.decorateMeal(res.data.data)
        if (!swapped.dishes || !swapped.dishes.length) {
          wx.showToast({ title: '换一换失败，请重试', icon: 'none' })
          return
        }
        const meals = plan.meals.map(meal => meal.mealType === swapped.mealType ? swapped : meal)
        const next = this.applySummary(Object.assign({}, plan, { meals }))
        this.setData({ plan: next })
        this.cachePlan(next, true)
      },
      fail: () => wx.showToast({ title: '换一换失败，请重试', icon: 'none' }),
      complete: () => this.setData({ loading: false })
    })
  },

  refreshAll() {
    if (this.data.loading) return
    this.planDirty = true
    this.setData({ nonce: 'refresh-' + Date.now() }, () => this.loadPlan())
  },

  openDish(event) {
    const dishId = event.currentTarget.dataset.dishId
    if (!dishId) return
    wx.navigateTo({
      url: '/pages/dish/dish-details/dish-details?id=' + dishId,
      fail: () => wx.showToast({ title: '餐品页打开失败', icon: 'none' })
    })
  },

  retry() {
    this.loadPlan()
  },

  goProfile() {
    wx.navigateTo({
      url: '/pages/mine/personal-information/personal-information',
      fail: () => wx.showToast({ title: '资料页打开失败', icon: 'none' })
    })
  },

  backToList() {
    wx.navigateBack({
      delta: 1,
      fail: () => wx.redirectTo({ url: '/pages/dish/dish-list/dish-list' })
    })
  },

  cachePlan(plan, dirty) {
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) return
    app.globalData.mealPlanCache = {
      userNk: nickName,
      date: this.data.date,
      updatedAt: Date.now(),
      plan
    }
    app.globalData.mealPlanDirty = !!dirty
  }
})

// 格式化展示数字：最多保留 1 位小数，去掉末尾的 .0，避免浮点精度长尾
function formatNumber(value) {
  const n = Number(value) || 0
  const rounded = Math.round(n * 10) / 10
  return String(rounded)
}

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
