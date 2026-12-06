const app = getApp()

const ACTIVITY_OPTIONS = [
  { code: '', label: '请选择活动量' },
  { code: 'sedentary', label: '久坐（几乎不运动）' },
  { code: 'light', label: '轻度（每周1-3次）' },
  { code: 'moderate', label: '中度（每周3-5次）' },
  { code: 'active', label: '高强度（每周6-7次）' },
  { code: 'very_active', label: '极高强度（每天2次训练/重体力劳动）' }
]

const GOAL_OPTIONS = [
  { code: '', label: '请选择目标' },
  { code: 'lose', label: '减脂' },
  { code: 'maintain', label: '维持' },
  { code: 'gain', label: '增肌' }
]

const PREFERENCE_OPTIONS = [
  { id: 'none', value: '', label: '无' },
  { id: 'vegetarian', value: 'vegetarian', label: '素食' },
  { id: 'no_seafood', value: 'no_seafood', label: '不吃海鲜' },
  { id: 'no_beef', value: 'no_beef', label: '不吃牛肉' },
  { id: 'no_pork', value: 'no_pork', label: '不吃猪肉' },
  { id: 'no_egg_dairy', value: 'no_egg_dairy', label: '不吃蛋奶' },
  { id: 'no_peanut_nut', value: 'no_peanut_nut', label: '不吃花生坚果' }
]

function labels(options) {
  return options.map(option => option.label)
}

function findIndex(options, code) {
  const index = options.findIndex(option => option.code === (code || ''))
  return index === -1 ? 0 : index
}

function preferenceOptions(selectedCodes) {
  const codes = String(selectedCodes || '').split(',').map(value => value.trim()).filter(Boolean)
  const hasCode = codes.length > 0
  return PREFERENCE_OPTIONS.map(option => ({
    ...option,
    selected: option.value === '' ? !hasCode : codes.indexOf(option.value) >= 0
  }))
}

function formatDate(date) {
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${date.getFullYear()}-${month < 10 ? '0' + month : month}-${day < 10 ? '0' + day : day}`
}

Page({
  data: {
    nameArray: ['请选择性别', '男', '女'],
    infoNameIndex: 0,
    activityLabels: labels(ACTIVITY_OPTIONS),
    activityIndex: 0,
    activityLevel: null,
    goalLabels: labels(GOAL_OPTIONS),
    goalIndex: 0,
    fitnessGoal: null,
    preferenceOptions: preferenceOptions(''),
    profileHint: '补齐活动量和目标后，菜品页会生成专属三餐',
    saving: false,
    birthStart: '',
    birthEnd: '',

    userName: null,
    userSex: null,
    userBr: '请选择出生日期',
    userSg: null,
    userTz: null
  },

  onLoad() {
    this.setBirthRange()
    this.getUserInfo()
  },

  setBirthRange() {
    const today = new Date()
    const start = new Date(today.getFullYear() - 70, today.getMonth(), today.getDate())
    const end = new Date(today.getFullYear() - 18, today.getMonth(), today.getDate())
    this.setData({ birthStart: formatDate(start), birthEnd: formatDate(end) })
  },

  binduserNameInput(event) {
    this.setData({ userName: event.detail.value })
  },

  bindsexChange(event) {
    const index = Number(event.detail.value)
    this.setData({
      infoNameIndex: index,
      userSex: this.data.nameArray[index]
    })
  },

  bindinforqChange(event) {
    this.setData({ userBr: event.detail.value })
  },

  bindinfoTelInput(event) {
    this.setData({ userSg: event.detail.value })
  },

  bindinfoFixedLineTelInput(event) {
    this.setData({ userTz: event.detail.value })
  },

  bindActivityChange(event) {
    const index = Number(event.detail.value)
    this.setData({
      activityIndex: index,
      activityLevel: ACTIVITY_OPTIONS[index].code || null
    })
    this.updateProfileHint()
  },

  bindGoalChange(event) {
    const index = Number(event.detail.value)
    this.setData({
      goalIndex: index,
      fitnessGoal: GOAL_OPTIONS[index].code || null
    })
    this.updateProfileHint()
  },

  togglePreference(event) {
    const value = event.currentTarget.dataset.value || ''
    let options = this.data.preferenceOptions.map(option => ({ ...option }))
    if (value === '') {
      options = options.map(option => ({ ...option, selected: option.value === '' }))
    } else {
      const target = options.find(option => option.value === value)
      if (target) target.selected = !target.selected
      const none = options.find(option => option.value === '')
      if (none) none.selected = false
      const anySelected = options.some(option => option.value !== '' && option.selected)
      if (!anySelected && none) none.selected = true
    }
    this.setData({ preferenceOptions: options })
  },

  updateProfileHint() {
    const hint = this.data.activityLevel && this.data.fitnessGoal
      ? '资料已完整，可在菜品页查看专属三餐'
      : '补齐活动量和目标后，菜品页会生成专属三餐'
    this.setData({ profileHint: hint })
  },

  selectedPreferences() {
    return this.data.preferenceOptions
      .filter(option => option.selected && option.value)
      .map(option => option.value)
      .join(',')
  },

  validate() {
    if (this.data.infoNameIndex !== 1 && this.data.infoNameIndex !== 2) {
      return '请选择性别'
    }
    if (!this.data.userBr || this.data.userBr === '请选择出生日期') {
      return '请选择出生日期'
    }
    const age = calculateAge(this.data.userBr)
    if (age === null || age < 18 || age > 70) {
      return '年龄需在 18–70 岁'
    }
    const height = Number(this.data.userSg)
    if (!isFinite(height) || height < 120 || height > 220) {
      return '身高需在 120–220cm'
    }
    const weight = Number(this.data.userTz)
    if (!isFinite(weight) || weight < 30 || weight > 200) {
      return '体重需在 30–200kg'
    }
    if (this.data.activityIndex <= 0 || !this.data.activityLevel) {
      return '请选择活动量'
    }
    if (this.data.goalIndex <= 0 || !this.data.fitnessGoal) {
      return '请选择目标'
    }
    return ''
  },

  onAppointment() {
    if (this.data.saving) return
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    const error = this.validate()
    if (error) {
      wx.showToast({ title: error, icon: 'none' })
      return
    }
    this.setData({ saving: true })
    wx.request({
      url: app.globalData.domain + '/wxapi/userinfo/wxAdd',
      method: 'POST',
      header: {
        'content-type': 'application/json'
      },
      data: {
        userNk: nickName,
        userName: this.data.userName,
        userSex: this.data.userSex,
        userBr: this.data.userBr,
        userSg: this.data.userSg,
        userTz: this.data.userTz,
        activityLevel: this.data.activityLevel,
        fitnessGoal: this.data.fitnessGoal,
        dietPreferences: this.selectedPreferences()
      },
      success: res => {
        if (res.statusCode === 200 && res.data.code === 200) {
          wx.showToast({ title: '保存成功', icon: 'success' })
          setTimeout(() => {
            if (wx.navigateBack) wx.navigateBack({ delta: 1 })
          }, 350)
        } else {
          wx.showToast({ title: '保存失败，请稍后重试', icon: 'none' })
        }
      },
      fail: () => {
        wx.showToast({ title: '保存失败，请稍后重试', icon: 'none' })
      },
      complete: () => {
        this.setData({ saving: false })
      }
    })
  },

  getUserInfo() {
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) {
      this.setData({
        profileHint: '登录并完善活动量和目标后，菜品页会生成专属三餐'
      })
      return
    }
    wx.request({
      url: app.globalData.domain + '/wxapi/userinfo/list',
      method: 'GET',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: {
        userNk: nickName
      },
      success: res => {
        if (res.statusCode !== 200 || res.data.code !== 200) {
          return
        }
        if (!res.data.rows || !res.data.rows.length) {
          this.updateProfileHint()
          return
        }
        const row = res.data.rows[0]
        const activityIndex = findIndex(ACTIVITY_OPTIONS, row.activityLevel)
        const goalIndex = findIndex(GOAL_OPTIONS, row.fitnessGoal)
        let sexIndex = this.data.nameArray.indexOf(row.userSex)
        if (sexIndex === -1) sexIndex = 0
        this.setData({
          userName: row.userName,
          userSex: row.userSex,
          infoNameIndex: sexIndex,
          userBr: row.userBr || '请选择出生日期',
          userSg: row.userSg,
          userTz: row.userTz,
          activityIndex,
          activityLevel: ACTIVITY_OPTIONS[activityIndex].code || null,
          goalIndex,
          fitnessGoal: GOAL_OPTIONS[goalIndex].code || null,
          preferenceOptions: preferenceOptions(row.dietPreferences)
        })
        this.updateProfileHint()
      },
      fail: () => {}
    })
  },

  onReady() {
  },

  onShow() {
  },

  onHide() {
  },

  onUnload() {
  },

  onPullDownRefresh() {
  },

  onReachBottom() {
  },

  onShareAppMessage() {
  }
})

function calculateAge(birthday) {
  const birth = new Date(birthday + 'T00:00:00')
  if (isNaN(birth.getTime())) return null
  const today = new Date()
  let age = today.getFullYear() - birth.getFullYear()
  const monthDiff = today.getMonth() - birth.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age -= 1
  }
  return age
}
