const app = getApp()

Page({
  data: {
    domain: app.globalData.domain,
    dishId: '',
    dish: {},
    dishImage: '/static/brand/qinghe.png',
    loading: false,
    error: '',
    liked: false,
    likeBusy: false,
    recommendations: [],
    recommendBatch: [],
    batchIndex: 0,
    batchCount: 0
  },

  onLoad(options) {
    const dishId = options.id || ''
    this.setData({ dishId })
    if (!dishId) {
      this.setData({ loading: false, error: '缺少餐品参数' })
      return
    }
    this.loadDish(dishId)
  },

  loadDish(dishId) {
    if (this.data.loading) return
    this.setData({ dishId, loading: true, error: '' })
    wx.request({
      url: app.globalData.domain + '/wxapi/dish/' + dishId,
      method: 'GET',
      success: res => {
        if (res.statusCode === 200 && res.data.code === 200 && res.data.data) {
          const dish = res.data.data
          this.setData({
            dish,
            dishImage: dish.dishPic ? app.globalData.domain + dish.dishPic : '/static/brand/qinghe.png'
          })
          this.loadLikeStatus()
          this.loadRecommendations()
        } else {
          this.setData({ error: '餐品不存在或暂时不可用', dishImage: '/static/brand/qinghe.png' })
        }
      },
      fail: () => this.setData({ error: '无法连接餐品服务，请检查后端是否启动', dishImage: '/static/brand/qinghe.png' }),
      complete: () => this.setData({ loading: false })
    })
  },

  loadLikeStatus() {
    const nickName = wx.getStorageSync('nickName')
    if (!nickName || !this.data.dishId) return
    wx.request({
      url: app.globalData.domain + '/wxapi/like/status',
      method: 'GET',
      data: { userNk: nickName, type: 'dish', id: this.data.dishId },
      success: res => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          this.setData({ liked: !!res.data.liked })
        }
      }
    })
  },

  toggleLike() {
    const nickName = wx.getStorageSync('nickName')
    if (!nickName) {
      wx.showToast({ title: '登录后可喜欢这道菜', icon: 'none' })
      return
    }
    if (this.data.likeBusy || !this.data.dishId) return
    this.setData({ likeBusy: true })
    wx.request({
      url: app.globalData.domain + '/wxapi/like/toggle',
      method: 'POST',
      data: { userNk: nickName, type: 'dish', id: this.data.dishId },
      success: res => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          this.setData({ liked: !!res.data.liked })
          wx.showToast({ title: res.data.liked ? '已加入喜欢' : '已取消喜欢', icon: 'none' })
        } else {
          wx.showToast({ title: '操作失败，请重试', icon: 'none' })
        }
      },
      fail: () => wx.showToast({ title: '操作失败，请重试', icon: 'none' }),
      complete: () => this.setData({ likeBusy: false })
    })
  },

  loadRecommendations() {
    if (!this.data.dishId) return
    const nickName = wx.getStorageSync('nickName')
    const params = { limit: 9 }
    if (nickName) params.userNk = nickName
    wx.request({
      url: app.globalData.domain + '/wxapi/recommend/dishes/' + this.data.dishId,
      method: 'GET',
      data: params,
      success: res => {
        if (res.statusCode !== 200 || !res.data || res.data.code !== 200) return
        const items = res.data.data || []
        const list = items.map(item => Object.assign({}, item, {
          picUrl: item.dishPic ? app.globalData.domain + item.dishPic : '/static/brand/qinghe.png'
        }))
        const count = Math.ceil(list.length / 3)
        this.setData({
          recommendations: list,
          batchIndex: 0,
          batchCount: count,
          recommendBatch: list.slice(0, 3)
        })
      }
    })
  },

  nextBatch() {
    if (!this.data.recommendations.length || this.data.batchCount <= 1) return
    const next = (this.data.batchIndex + 1) % this.data.batchCount
    this.setData({
      batchIndex: next,
      recommendBatch: this.data.recommendations.slice(next * 3, next * 3 + 3)
    })
  },

  retry() {
    if (this.data.loading) return
    if (!this.data.dishId) {
      this.setData({ error: '缺少餐品参数' })
      return
    }
    this.loadDish(this.data.dishId)
  },

  backToList() {
    wx.navigateBack({
      delta: 1,
      fail: () => wx.redirectTo({ url: '/pages/dish/dish-list/dish-list' })
    })
  }
})
