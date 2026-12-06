const assert = require('node:assert/strict')
const { test } = require('node:test')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')

function load(file = 'mine/mine/mine') {
  let page, loginCalls = 0
  const storage = new Map(), requests = [], toasts = []
  const wx = {
    getStorageSync: key => storage.get(key),
    setStorageSync: (key, value) => storage.set(key, value),
    removeStorageSync: key => storage.delete(key),
    request: options => requests.push(options),
    showToast: options => toasts.push(options),
    showModal: options => options.success({ confirm: true }),
    getAccountInfoSync: () => ({ miniProgram: { appId: 'wx-test' } }),
    login: options => options.success({ code: 'fresh-code-' + (++loginCalls) })
  }
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../pages', file + '.js'), 'utf8'), {
    Page: value => { page = value }, getApp: () => ({ globalData: { domain: 'http://127.0.0.1:8090' } }), wx, console
  })
  page.setData = value => Object.assign(page.data, value)
  return { page, wx, storage, requests, toasts, loginCalls: () => loginCalls }
}

function respond(request, data, code = 200) {
  request.success({ statusCode: 200, data: { code, data, msg: code === 200 ? '操作成功' : '登录凭证已失效' } })
  if (request.complete) request.complete()
}

test('login options come from the backend and do not invoke wx.login on page load', async () => {
  const { page, requests, loginCalls } = load()
  page.onLoad()
  assert.equal(loginCalls(), 0)
  const pending = page.loadLoginConfig()
  assert.equal(requests[0].url, 'http://127.0.0.1:8090/wxapi/login/config')
  respond(requests[0], { wechatConfigured: false, localExperienceEnabled: true })
  await pending
  assert.equal(page.data.localExperienceEnabled, true)
  assert.equal(page.data.configLoading, false)
})

test('local login persists the backend account, survives page restore, and logout clears it', async () => {
  const { page, requests, storage, loginCalls } = load()
  page.setData({ configLoading: false, localExperienceEnabled: true })
  const pending = page.handleLocalLogin()
  page.handleLocalLogin()
  assert.equal(requests.length, 1, 'double taps must not create duplicate requests')
  assert.equal(requests[0].url, 'http://127.0.0.1:8090/wxapi/login/local')
  respond(requests[0], { userId: 42, nickName: '青禾体验同学', avatarUrl: '', loginMode: 'local' })
  await pending
  assert.equal(page.data.isLogin, true)
  assert.equal(page.data.loginMode, 'local')
  assert.equal(storage.get('nickName'), '青禾体验同学')
  assert.equal(loginCalls(), 0, 'local experience must not impersonate a WeChat login')
  page.setData({ isLogin: false })
  page.restoreLogin()
  assert.equal(page.data.isLogin, true)
  page.handleLogout()
  assert.equal(storage.size, 0)
  assert.equal(page.data.isLogin, false)
})

test('failed login cannot persist an account and releases the busy state', async () => {
  for (const failure of ['server', 'network', 'malformed']) {
    const { page, requests, storage } = load()
    page.setData({ configLoading: false, localExperienceEnabled: true })
    const pending = page.handleLocalLogin()
    if (failure === 'network') requests[0].fail()
    else respond(requests[0], {}, failure === 'server' ? 400 : 200)
    await pending
    assert.equal(page.data.isLogin, false)
    assert.equal(page.data.loginLoading, false)
    assert.equal(storage.size, 0)
    assert.ok(page.data.loginError)
  }
})

test('WeChat login uses a new code per click without encrypted profile fields', async () => {
  const { page, requests, loginCalls } = load()
  page.setData({ configLoading: false, wechatConfigured: true, configuredAppId: 'wx-test' })
  for (let i = 0; i < 2; i++) {
    const pending = page.handleWechatLogin()
    await Promise.resolve()
    assert.equal(requests[i].data.code, 'fresh-code-' + (i + 1))
    assert.equal(requests[i].data.appId, 'wx-test')
    assert.equal(requests[i].data.encryptedData, undefined)
    respond(requests[i], { userId: 7, nickName: '禾友', loginMode: 'wechat' })
    await pending
  }
  assert.equal(loginCalls(), 2)
})

test('unconfigured or mismatched WeChat accounts cannot silently fall back to local login', async () => {
  const { page, requests, storage, loginCalls } = load()
  page.setData({ configLoading: false, localExperienceEnabled: false })
  await page.handleLocalLogin()
  await page.handleWechatLogin()
  page.setData({ wechatConfigured: true, configuredAppId: 'another-app' })
  await page.handleWechatLogin()
  assert.equal(requests.length, 0)
  assert.equal(loginCalls(), 0)
  assert.equal(storage.size, 0)
  assert.match(page.data.loginError, /AppID/)
})

test('first-time personal profile is scoped to the current nickname and handles empty data', () => {
  const { page, requests, storage } = load('mine/personal-information/personal-information')
  page.getUserInfo()
  assert.equal(requests.length, 0)
  storage.set('nickName', '青禾体验同学')
  page.getUserInfo()
  assert.equal(requests[0].data.userNk, '青禾体验同学')
  requests[0].success({ statusCode: 200, data: { code: 200, rows: [] } })
  assert.equal(page.data.userName, null)
})
