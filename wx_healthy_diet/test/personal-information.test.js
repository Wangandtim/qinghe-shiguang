const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')
process.env.TZ = 'Asia/Shanghai'

function loadPage(storageNick) {
  let page
  const requests = []
  const toasts = []
  let backCount = 0
  class FixedDate extends Date {
    constructor(...args) { super(...(args.length ? args : ['2026-11-04T10:00:00+08:00'])) }
  }
  const context = {
    Page(value) { page = value },
    getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }),
    wx: {
      getStorageSync: key => key === 'nickName' ? (storageNick || '') : '',
      request: options => requests.push(options),
      showToast: options => toasts.push(options.title),
      navigateBack: () => { backCount += 1 }
    },
    setTimeout: fn => fn(),
    Date: FixedDate
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', 'pages', 'mine', 'personal-information', 'personal-information.js'), 'utf8'), context)
  page.setData = function (value, callback) { Object.assign(this.data, value); if (callback) callback() }
  return { page, requests, toasts, backCount: () => backCount }
}

function completePage(page) {
  page.setData({
    infoNameIndex: 1,
    userSex: '男',
    userBr: '1996-01-01',
    userSg: '172',
    userTz: '60',
    activityIndex: 3,
    activityLevel: 'moderate',
    goalIndex: 2,
    fitnessGoal: 'maintain'
  })
}

test('loads and backfills activity, goal and preferences', () => {
  const { page, requests } = loadPage('青禾体验同学')
  page.getUserInfo()
  assert.equal(requests.length, 1)
  assert.equal(requests[0].data.userNk, '青禾体验同学')
  requests[0].success({
    statusCode: 200,
    data: {
      code: 200,
      rows: [{
        userName: '青禾体验',
        userSex: '男',
        userBr: '1996-01-01',
        userSg: '172',
        userTz: '60',
        activityLevel: 'moderate',
        fitnessGoal: 'maintain',
        dietPreferences: 'no_seafood,no_pork'
      }]
    }
  })
  assert.equal(page.data.activityIndex, 3)
  assert.equal(page.data.activityLevel, 'moderate')
  assert.equal(page.data.goalIndex, 2)
  assert.equal(page.data.fitnessGoal, 'maintain')
  assert.equal(page.data.preferenceOptions.find(item => item.value === '').selected, false)
  assert.equal(page.data.preferenceOptions.find(item => item.value === 'no_seafood').selected, true)
  assert.equal(page.data.preferenceOptions.find(item => item.value === 'no_pork').selected, true)
  assert.match(page.data.profileHint, /资料已完整/)
})

test('validation rejects missing fields and out-of-range values', () => {
  const { page } = loadPage('青禾体验同学')
  assert.equal(page.validate(), '请选择性别')

  page.setData({ infoNameIndex: 1, userSex: '男', userBr: '请选择出生日期' })
  assert.equal(page.validate(), '请选择出生日期')

  page.setData({ userBr: '1996-01-01', userSg: '119', userTz: '60' })
  assert.equal(page.validate(), '身高需在 120–220cm')

  page.setData({ userSg: '172', userTz: '201' })
  assert.equal(page.validate(), '体重需在 30–200kg')

  page.setData({ userTz: '60', activityIndex: 0, activityLevel: null })
  assert.equal(page.validate(), '请选择活动量')

  page.setData({ activityIndex: 3, activityLevel: 'moderate', goalIndex: 0, fitnessGoal: null })
  assert.equal(page.validate(), '请选择目标')
})

test('validation accepts a complete 18-70 profile', () => {
  const { page } = loadPage('青禾体验同学')
  completePage(page)
  assert.equal(page.validate(), '')
  page.setData({ userBr: '1955-01-01' })
  assert.equal(page.validate(), '年龄需在 18–70 岁')
  page.setData({ userBr: '2009-01-01' })
  assert.equal(page.validate(), '年龄需在 18–70 岁')
})

test('save sends activity, goal and comma-separated preferences', () => {
  const { page, requests, toasts, backCount } = loadPage('青禾餐单测试')
  page.setData({ userName: '测试用户' })
  completePage(page)
  page.togglePreference({ currentTarget: { dataset: { value: 'no_seafood' } } })
  page.togglePreference({ currentTarget: { dataset: { value: 'no_pork' } } })
  page.onAppointment()
  assert.equal(requests.length, 1)
  assert.equal(requests[0].url, 'http://127.0.0.1:8090/wxapi/userinfo/wxAdd')
  assert.equal(requests[0].data.activityLevel, 'moderate')
  assert.equal(requests[0].data.fitnessGoal, 'maintain')
  assert.equal(requests[0].data.dietPreferences, 'no_seafood,no_pork')
  assert.equal(requests[0].data.targetWeight, undefined)
  requests[0].success({ statusCode: 200, data: { code: 200 } })
  assert.equal(toasts[0], '保存成功')
  assert.equal(backCount(), 1)
})

test('none preference is exclusive with other chips', () => {
  const { page } = loadPage('青禾体验同学')
  page.togglePreference({ currentTarget: { dataset: { value: 'no_pork' } } })
  assert.equal(page.data.preferenceOptions.find(item => item.value === '').selected, false)
  assert.equal(page.data.preferenceOptions.find(item => item.value === 'no_pork').selected, true)

  page.togglePreference({ currentTarget: { dataset: { value: 'no_seafood' } } })
  assert.equal(page.data.preferenceOptions.find(item => item.value === 'no_seafood').selected, true)
  assert.equal(page.data.preferenceOptions.find(item => item.value === 'no_pork').selected, true)

  page.togglePreference({ currentTarget: { dataset: { value: '' } } })
  assert.equal(page.data.preferenceOptions.find(item => item.value === '').selected, true)
  assert.equal(page.data.preferenceOptions.find(item => item.value === 'no_pork').selected, false)
  assert.equal(page.data.preferenceOptions.find(item => item.value === 'no_seafood').selected, false)
})
