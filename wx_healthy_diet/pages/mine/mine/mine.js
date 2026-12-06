const app = getApp()

Page({
  data: {
    avatarUrl: '', nickName: '', isLogin: false, loginMode: '',
    configLoading: true, wechatConfigured: false, localExperienceEnabled: false,
    configuredAppId: '', loginLoading: false, activeLoginMode: '', loginError: ''
  },

  onLoad() { this.restoreLogin() },

  onShow() {
    if (wx.hideTabBar) wx.hideTabBar({ animation: false })
    const bar = (this.getTabBar && this.getTabBar()) || (this.selectComponent && this.selectComponent('qinghe-tab-bar'))
    if (bar) bar.setData({ selected: 4 })
    this.restoreLogin()
    this.loadLoginConfig()
  },

  restoreLogin() {
    const nickName = wx.getStorageSync('nickName')
    this.setData({
      nickName: nickName || '', avatarUrl: wx.getStorageSync('avatarUrl') || '',
      loginMode: wx.getStorageSync('loginMode') || '', isLogin: Boolean(nickName)
    })
  },

  loadLoginConfig() {
    this.setData({ configLoading: true })
    return new Promise(resolve => {
      wx.request({
        url: app.globalData.domain + '/wxapi/login/config', timeout: 10000,
        success: res => {
          if (res.statusCode === 200 && res.data && res.data.code === 200) {
            const config = res.data.data || {}
            this.setData({
              wechatConfigured: Boolean(config.wechatConfigured),
              localExperienceEnabled: Boolean(config.localExperienceEnabled),
              configuredAppId: config.appId || '', loginError: ''
            })
          } else {
            this.setData({ localExperienceEnabled: false, wechatConfigured: false, loginError: '登录服务暂不可用，请稍后重试' })
          }
        },
        fail: () => this.setData({ localExperienceEnabled: false, wechatConfigured: false, loginError: '无法连接登录服务，请检查后端是否启动' }),
        complete: () => { this.setData({ configLoading: false }); resolve() }
      })
    })
  },

  async handleWechatLogin() {
    if (this.data.loginLoading || this.data.configLoading) return
    if (!this.data.wechatConfigured) {
      this.setData({ loginError: '微信登录尚未配置；本地测试请使用“本地体验登录”' })
      return
    }
    let appId = ''
    try { appId = wx.getAccountInfoSync().miniProgram.appId } catch (error) { /* Show a configuration error below. */ }
    if (appId !== this.data.configuredAppId) {
      this.setData({ loginError: '当前小程序与微信登录配置不一致，请检查 AppID' })
      return
    }
    this.setData({ loginLoading: true, activeLoginMode: 'wechat', loginError: '' })
    try {
      // Obtain a fresh, single-use code on every click. Profile consent is independent of login.
      const code = await new Promise((resolve, reject) => wx.login({
        timeout: 10000,
        success: result => result.code ? resolve(result.code) : reject(new Error('未取得微信登录凭证，请重试')),
        fail: () => reject(new Error('微信登录未完成，请重新点击登录'))
      }))
      await this.requestLogin('/wxapi/login', { code, appId })
    } catch (error) {
      this.setData({ loginError: error.message || '登录失败，请稍后重试' })
    } finally {
      this.setData({ loginLoading: false, activeLoginMode: '' })
    }
  },

  async handleLocalLogin() {
    if (this.data.loginLoading || this.data.configLoading) return
    if (!this.data.localExperienceEnabled) return
    this.setData({ loginLoading: true, activeLoginMode: 'local', loginError: '' })
    try {
      await this.requestLogin('/wxapi/login/local', {})
    } catch (error) {
      this.setData({ loginError: error.message || '体验登录失败，请稍后重试' })
    } finally {
      this.setData({ loginLoading: false, activeLoginMode: '' })
    }
  },

  requestLogin(path, data) {
    return new Promise((resolve, reject) => wx.request({
      url: app.globalData.domain + path, method: 'POST', timeout: 15000,
      header: { 'content-type': 'application/x-www-form-urlencoded' }, data,
      success: res => {
        const body = res.data || {}
        const user = body.data
        if (res.statusCode !== 200 || body.code !== 200 || !user || !user.userId || !user.nickName) {
          reject(new Error(body.msg || '登录失败，请稍后重试'))
          return
        }
        wx.setStorageSync('userId', user.userId)
        wx.setStorageSync('nickName', user.nickName)
        wx.setStorageSync('avatarUrl', user.avatarUrl || '')
        wx.setStorageSync('loginMode', user.loginMode)
        if (user.token) wx.setStorageSync('token', user.token)
        this.restoreLogin()
        wx.showToast({ title: user.loginMode === 'local' ? '体验登录成功' : '登录成功', icon: 'success' })
        resolve(user)
      },
      fail: () => reject(new Error('无法连接登录服务，请检查后端是否启动'))
    }))
  },

  openAccountPage(event) {
    if (!this.data.isLogin) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    wx.navigateTo({ url: event.currentTarget.dataset.url })
  },

  handleLogout() {
    wx.showModal({
      title: '退出登录', content: '确定退出当前账号吗？',
      success: res => {
        if (!res.confirm) return
        ;['userId', 'nickName', 'avatarUrl', 'loginMode', 'userName', 'token'].forEach(key => wx.removeStorageSync(key))
        this.restoreLogin()
        this.setData({ loginError: '' })
        wx.showToast({ title: '已退出登录', icon: 'success' })
      }
    })
  }
})
