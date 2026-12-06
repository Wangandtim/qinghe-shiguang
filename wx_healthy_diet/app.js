//app.js
const env = require('./config/env')

// 个人数据接口需要携带登录令牌；在入口统一下发，避免每个页面重复写请求头。
const rawRequest = wx.request.bind(wx)
wx.request = function (options) {
  const token = wx.getStorageSync('token')
  if (token) {
    options.header = Object.assign({}, options.header, { Authorization: 'Bearer ' + token })
  }
  const success = options.success
  options.success = function (res) {
    if (res && res.statusCode === 401) {
      ;['token', 'nickName', 'userId', 'avatarUrl', 'loginMode', 'userName'].forEach(function (key) {
        wx.removeStorageSync(key)
      })
    }
    if (success) success(res)
  }
  return rawRequest(options)
}

App({
  onLaunch: function () {
    // 展示本地存储能力
    var logs = wx.getStorageSync('logs') || []
    logs.unshift(Date.now())
    wx.setStorageSync('logs', logs)

    //获取系统状态栏信息
    const windowInfo = typeof wx.getWindowInfo === 'function'
      ? wx.getWindowInfo()
      : wx.getSystemInfoSync();
    const statusBarHeight = windowInfo.statusBarHeight;
    this.globalData.StatusBar = statusBarHeight;
    let capsule = wx.getMenuButtonBoundingClientRect();
    if (capsule) {
      this.globalData.Custom = capsule;
      this.globalData.CustomBar = capsule.bottom + capsule.top - statusBarHeight;
    } else {
      this.globalData.CustomBar = statusBarHeight + 50;
    }
  },

  globalData: {
    domain: env.domain
  }
})
